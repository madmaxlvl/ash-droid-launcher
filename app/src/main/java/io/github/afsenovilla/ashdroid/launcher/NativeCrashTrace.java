package io.github.afsenovilla.ashdroid.launcher;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Bounded reader for Android 12+ debuggerd tombstone.proto, not a memory dump exporter.
 * Schema: AOSP system/core, android13-release/debuggerd/proto/tombstone.proto.
 * Only the signal, human-readable cause and crashing thread's frames are retained. */
final class NativeCrashTrace {
    private NativeCrashTrace() { }
    static String read(InputStream in) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192]; int n;
        while ((n = in.read(chunk)) != -1) {
            if (bytes.size() + n > 4*1024*1024) throw new IOException("Native trace exceeds 4 MiB");
            bytes.write(chunk,0,n);
        }
        Wire root = new Wire(bytes.toByteArray());
        int tid = 0; String signal = "", cause = "";
        Map<Integer,String> threads = new LinkedHashMap<>();
        while (root.next()) {
            if (root.field == 6) tid = (int)root.number();
            else if (root.field == 10) {
                Wire s = root.message(); String name="", code="", address="";
                while (s.next()) {
                    if (s.field==2) name=s.string();
                    else if (s.field==4) code=s.string();
                    else if (s.field==9) address="0x"+Long.toHexString(s.number());
                }
                signal="Signal "+name+" / "+code+" fault "+address;
            } else if (root.field==15) {
                Wire c=root.message(); while(c.next()) if(c.field==1) cause=c.string();
            } else if (root.field==16 && threads.size()<128) {
                Wire entry=root.message(); int id=0; String detail="";
                while(entry.next()) {
                    if(entry.field==1) id=(int)entry.number();
                    else if(entry.field==2) detail=thread(entry.message());
                }
                threads.put(id,detail);
            }
        }
        return "Android native crash trace\n"+signal+(cause.isEmpty()?"":"\nCause "+cause)
            +"\nCrashing TID "+tid+"\n"+threads.getOrDefault(tid,"No frames supplied by Android.");
    }
    private static String thread(Wire t) throws IOException {
        String name=""; StringBuilder frames=new StringBuilder(); int count=0;
        while(t.next()) {
            if(t.field==2) name=t.string();
            else if(t.field==4 && count<64) {
                Wire f=t.message(); long pc=0,offset=0; String function="",file="",build="";
                while(f.next()) switch(f.field) {
                    case 1: pc=f.number();break;
                    case 4: function=f.string();break;
                    case 5: offset=f.number();break;
                    case 6: file=f.string();break;
                    case 8: build=f.string();break;
                }
                frames.append(String.format(Locale.ROOT,"#%02d pc %016x ",count++,pc)).append(file);
                if(!function.isEmpty()) frames.append(" (").append(function).append('+').append(offset).append(')');
                if(!build.isEmpty()) frames.append(" [build ").append(build).append(']');
                frames.append('\n');
            }
        }
        return "Thread "+name+"\n"+frames;
    }
    private static final class Wire {
        final byte[] data; int pos, end, field, type, start, stop; long value;
        Wire(byte[] data) { this(data,0,data.length); }
        Wire(byte[] data,int start,int end) { this.data=data;pos=start;this.end=end; }
        long varint() throws IOException {
            long v=0;
            for(int shift=0;shift<64;shift+=7) {
                if(pos>=end) throw new IOException("Truncated native trace");
                int b=data[pos++]&255;
                if(shift==63 && (b&254)!=0) throw new IOException("Invalid trace integer");
                v|=(long)(b&127)<<shift;
                if((b&128)==0) return v;
            }
            throw new IOException("Invalid native trace integer");
        }
        boolean next() throws IOException {
            if(pos==end)return false;
            long tag=varint();field=(int)(tag>>>3);type=(int)(tag&7);
            if(field<=0)throw new IOException("Invalid trace tag");
            if(type==0)value=varint();
            else if(type==1 || type==5) { advance(type==1?8:4); }
            else if(type==2) {
                long length=varint();if(length<0 || length>end-pos)throw new IOException("Invalid trace length");
                start=pos;advance((int)length);stop=pos;
            } else throw new IOException("Unsupported trace wire type");
            return true;
        }
        void advance(int n) throws IOException { if(n>end-pos)throw new IOException("Truncated native trace");pos+=n; }
        long number() throws IOException { if(type!=0)throw new IOException("Invalid trace number");return value; }
        Wire message() throws IOException { if(type!=2)throw new IOException("Invalid trace message");return new Wire(data,start,stop); }
        String string() throws IOException {
            if(type!=2)throw new IOException("Invalid trace string");
            return new String(data,start,Math.min(stop-start,2048),StandardCharsets.UTF_8).replaceAll("[\\p{Cntrl}&&[^\\n\\t]]", "?");
        }
    }
}
