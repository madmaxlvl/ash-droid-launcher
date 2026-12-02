package io.github.afsenovilla.ashdroid.launcher;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class NativeCrashTraceTest {
    static byte[] join(byte[]...data)throws IOException { ByteArrayOutputStream out=new ByteArrayOutputStream();for(byte[] d:data)out.write(d);return out.toByteArray(); }
    static byte[] v(long x){ByteArrayOutputStream o=new ByteArrayOutputStream();while((x&~127L)!=0){o.write((int)x&127|128);x>>>=7;}o.write((int)x);return o.toByteArray();}
    static byte[] number(int f,long x)throws IOException{return join(v(f<<3),v(x));}
    static byte[] field(int f,byte[] value)throws IOException{return join(v(f<<3|2),v(value.length),value);}
    static byte[] str(int f,String s)throws IOException{return field(f,s.getBytes(StandardCharsets.UTF_8));}
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args)throws Exception {
        byte[] frame=join(number(1,0xabc123),str(4,"rb_gc_mark"),number(5,42),str(6,"/data/app/lib/arm64/libruby.so"),str(8,"build123"));
        byte[] thread=join(number(1,42),str(2,"rgss"),field(4,frame),str(5,"SECRET MEMORY BYTES"),str(7,"UNRELATED NOTE"));
        byte[] entry=join(number(1,42),field(2,thread));
        byte[] data=join(number(6,42),field(10,join(str(2,"SIGSEGV"),str(4,"SEGV_MAPERR"),number(9,1234))),field(16,entry),str(18,"SECRET LOGS"));
        String text=NativeCrashTrace.read(new ByteArrayInputStream(data));
        check(text.contains("SIGSEGV / SEGV_MAPERR fault 0x4d2"));check(text.contains("Thread rgss"));check(text.contains("0000000000abc123"));check(text.contains("rb_gc_mark+42"));check(text.contains("build123"));check(!text.contains("SECRET")&&!text.contains("UNRELATED"));
        try{NativeCrashTrace.read(new ByteArrayInputStream(new byte[]{(byte)0x82,1,(byte)0xff,1}));throw new AssertionError();}catch(IOException expected){}
        try{NativeCrashTrace.read(new ByteArrayInputStream(new byte[]{(byte)0x80,(byte)0x80,(byte)0x80}));throw new AssertionError();}catch(IOException expected){}
        System.out.println("Native crash trace: 8 checks passed");
    }
}
