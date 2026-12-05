package io.github.afsenovilla.ashdroid.launcher;

import android.util.AtomicFile;
import android.util.Log;
import org.json.*;
import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** Correct malformed Power-font vertical metrics in separate, renamed copies. */
public final class GameFontRepair {
    private GameFontRepair(){}
    private static ByteBuffer bytes(byte[] data){return ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN);}
    private static Map<String,int[]> tables(byte[] data)throws IOException {
        if(data.length<12||data.length>8*1024*1024||bytes(data).getInt(0)!=0x00010000)throw new IOException("Not a supported TrueType font");
        int count=bytes(data).getShort(4)&65535;if(count<1||count>128||12+count*16>data.length)throw new IOException("Invalid font table directory");
        Map<String,int[]> result=new HashMap<>();
        for(int i=0;i<count;i++){int rec=12+i*16,off=bytes(data).getInt(rec+8),length=bytes(data).getInt(rec+12);
            if(off<0||length<0||(long)off+length>data.length)throw new IOException("Invalid font table bounds");
            result.put(new String(data,rec,4,StandardCharsets.US_ASCII),new int[]{rec,off,length});}
        for(String tag:new String[]{"head","hhea","OS/2","name"})if(!result.containsKey(tag))throw new IOException("Missing "+tag);
        if(result.get("head")[2]<54||result.get("hhea")[2]<10||result.get("OS/2")[2]<78)throw new IOException("Truncated font metrics");
        return result;
    }
    private static long checksum(byte[] data,int start,int length){long sum=0;for(int i=0;i<length;i+=4){long word=0;for(int j=0;j<4;j++)word=(word<<8)|(i+j<length?data[start+i+j]&255:0);sum=(sum+word)&0xffffffffL;}return sum;}
    static String family(byte[] data)throws IOException {
        int[] table=tables(data).get("name");int off=table[1];if(table[2]<6)throw new IOException("Invalid name table");
        int count=bytes(data).getShort(off+2)&65535,strings=bytes(data).getShort(off+4)&65535;
        if(6L+count*12>table[2])throw new IOException("Invalid name records");
        String fallback=null;
        for(int i=0;i<count;i++){int rec=off+6+i*12,pid=bytes(data).getShort(rec)&65535,id=bytes(data).getShort(rec+6)&65535;
            int len=bytes(data).getShort(rec+8)&65535,pos=bytes(data).getShort(rec+10)&65535;
            if(id!=1||(long)strings+pos+len>table[2])continue;
            String text=new String(data,off+strings+pos,len,pid==3||pid==0?StandardCharsets.UTF_16BE:StandardCharsets.ISO_8859_1);
            if(pid==3)return text;fallback=text;
        }
        if(fallback==null||fallback.isEmpty())throw new IOException("Missing font family");return fallback;
    }
    public static byte[] repair(byte[] original,String family)throws IOException {
        Map<String,int[]> tables=tables(original);ByteBuffer input=bytes(original);int hhea=tables.get("hhea")[1],os=tables.get("OS/2")[1];
        if(input.getShort(hhea+6)<=0&&input.getShort(os+70)<=0)return null;
        int asc=input.getShort(os+74)&65535,desc=input.getShort(os+76)&65535;
        if(asc<1||asc>32767||desc>32767)throw new IOException("Invalid Windows font metrics");
        String[] names={family,"Regular",family,family.replace(' ','-')};int[] ids={1,2,4,6};
        ByteArrayOutputStream strings=new ByteArrayOutputStream(),entries=new ByteArrayOutputStream();DataOutputStream records=new DataOutputStream(entries);
        for(int platform:new int[]{1,3})for(int i=0;i<4;i++){
            byte[] text=names[i].getBytes(platform==3?StandardCharsets.UTF_16BE:StandardCharsets.ISO_8859_1);
            records.writeShort(platform);records.writeShort(platform==3?1:0);records.writeShort(platform==3?0x409:0);
            records.writeShort(ids[i]);records.writeShort(text.length);records.writeShort(strings.size());strings.write(text,0,text.length);
        }
        ByteArrayOutputStream nameData=new ByteArrayOutputStream();DataOutputStream name=new DataOutputStream(nameData);
        name.writeShort(0);name.writeShort(8);name.writeShort(102);entries.writeTo(nameData);strings.writeTo(nameData);byte[] replacement=nameData.toByteArray();
        int nameOff=(original.length+3)&~3;byte[] result=Arrays.copyOf(original,(nameOff+replacement.length+3)&~3);System.arraycopy(replacement,0,result,nameOff,replacement.length);
        ByteBuffer output=bytes(result);
        for(int off:new int[]{hhea+4,os+68}){output.putShort(off,(short)asc);output.putShort(off+2,(short)-desc);output.putShort(off+4,(short)0);}
        int[] oldName=tables.get("name");output.putInt(oldName[0]+8,nameOff);output.putInt(oldName[0]+12,replacement.length);
        output.putInt(tables.get("head")[1]+8,0);
        for(int[] table:tables(result).values())output.putInt(table[0]+4,(int)checksum(result,table[1],table[2]));
        output.putInt(tables.get("head")[1]+8,(int)((0xb1b0afbaL-checksum(result,0,result.length))&0xffffffffL));
        return result;
    }
    private static byte[] read(File file)throws IOException {
        try(InputStream in=new FileInputStream(file);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1){if(out.size()+n>8*1024*1024)throw new IOException("Font too large");out.write(buffer,0,n);}return out.toByteArray();
        }
    }
    public static void apply(File root,JSONObject config) {
        File fonts=Util.findChildIgnoreCase(root,"Fonts");File[] files=fonts==null?null:fonts.listFiles();if(files==null)return;
        JSONArray mappings=config.optJSONArray("fontSub");if(mappings==null)mappings=new JSONArray();
        for(File source:files){String lower=source.getName().toLowerCase(Locale.ROOT);
            if(!source.isFile()||!lower.startsWith("power ")||!lower.endsWith(".ttf"))continue;
            try {
                if(source.length()>8*1024*1024)continue;byte[] data=read(source);String original=family(data),fixed="PFD "+original;
                boolean custom=false;
                for(int i=0;i<mappings.length();i++){String[] pair=mappings.optString(i).split(">",2);if(pair.length==2&&pair[0].equalsIgnoreCase(original)&&!pair[1].toLowerCase(Locale.ROOT).startsWith("pfd ")&&!pair[1].toLowerCase(Locale.ROOT).startsWith("ashdroid "))custom=true;}
                if(custom)continue;byte[] corrected=repair(data,fixed);if(corrected==null)continue;
                byte[] digest=MessageDigest.getInstance("SHA-256").digest(data);StringBuilder key=new StringBuilder();for(int i=0;i<6;i++)key.append(String.format(Locale.ROOT,"%02x",digest[i]));
                File destination=new File(fonts,"pfd_metrics_"+key+"_"+lower.replace(' ','_'));
                if(!destination.isFile()||!Arrays.equals(read(destination),corrected)){
                    AtomicFile atomic=new AtomicFile(destination);FileOutputStream stream=atomic.startWrite();try{stream.write(corrected);atomic.finishWrite(stream);}catch(IOException e){atomic.failWrite(stream);throw e;}
                }
                JSONArray next=new JSONArray();for(int i=0;i<mappings.length();i++)if(!mappings.optString(i).split(">",2)[0].equalsIgnoreCase(original))next.put(mappings.optString(i));
                // mkxp-z indexes family names case-sensitively, including substitutions.
                next.put(original+">"+fixed);mappings=next;
                Log.i("PokeFusionDS","Repaired vertical font metrics: "+original);
            }catch(Exception e){Log.w("PokeFusionDS","Could not prepare font metrics for "+source.getName(),e);}
        }
        try{config.put("fontSub",mappings);}catch(JSONException ignored){}
    }
}
