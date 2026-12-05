package io.github.afsenovilla.ashdroid.launcher;

import static org.junit.Assert.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=33)
public class GameFontRepairTest {
    private int offset(byte[] data,String name) {
        ByteBuffer b=ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN);
        for(int i=0;i<(b.getShort(4)&65535);i++){int row=12+i*16;if(new String(data,row,4,java.nio.charset.StandardCharsets.US_ASCII).equals(name))return b.getInt(row+8);}
        throw new AssertionError(name);
    }
    private Path references(){String path=System.getenv("PFD_REFERENCE_ROOT");Assume.assumeTrue(path!=null);Path dir=Paths.get(path,"kanto","Fonts");Assume.assumeTrue(Files.isDirectory(dir));return dir;}
    @Test public void realGameFontsKeepTheirGlyphsAndGetValidVerticalMetricsAndChecksums()throws Exception {
        for(String file:new String[]{"power green.ttf","power clear.ttf","power green small.ttf","power green narrow.ttf"}) {
            byte[] original=Files.readAllBytes(references().resolve(file)),untouched=original.clone();
            ByteBuffer old=ByteBuffer.wrap(original).order(ByteOrder.BIG_ENDIAN);assertTrue(old.getShort(offset(original,"hhea")+6)>0);
            byte[] repaired=GameFontRepair.repair(original,"PFD "+GameFontRepair.family(original));assertNotNull(repaired);assertArrayEquals(untouched,original);
            ByteBuffer fixed=ByteBuffer.wrap(repaired).order(ByteOrder.BIG_ENDIAN);assertTrue(fixed.getShort(offset(repaired,"hhea")+6)<0);assertTrue(fixed.getShort(offset(repaired,"OS/2")+70)<0);
            assertTrue(GameFontRepair.family(repaired).startsWith("PFD "));assertNull(GameFontRepair.repair(repaired,"Unused"));
            for(String tag:new String[]{"glyf","cmap","hmtx"}) {
                int a=offset(original,tag),b=offset(repaired,tag);assertEquals(a,b);
                int length=0;for(int i=0;i<(old.getShort(4)&65535);i++){int rec=12+i*16;if(new String(original,rec,4,"US-ASCII").equals(tag))length=old.getInt(rec+12);}
                assertArrayEquals(Arrays.copyOfRange(original,a,a+length),Arrays.copyOfRange(repaired,b,b+length));
            }
            long sum=0;for(int i=0;i<repaired.length;i+=4)sum=(sum+(fixed.getInt(i)&0xffffffffL))&0xffffffffL;assertEquals(0xb1b0afbaL,sum);
        }
    }
    @Test public void preparationIsIdempotentPreservesOriginalsAndHonorsCustomFontChoices()throws Exception {
        Path root=Files.createTempDirectory("pfd-fonts"),fonts=Files.createDirectories(root.resolve("Fonts"));
        byte[] data=Files.readAllBytes(references().resolve("power green.ttf"));Files.write(fonts.resolve("Power Green.ttf"),data);
        JSONObject config=new JSONObject();GameFontRepair.apply(root.toFile(),config);assertEquals(1,config.getJSONArray("fontSub").length());
        assertEquals("Power Green>PFD Power Green",config.getJSONArray("fontSub").getString(0));
        long count;try(java.util.stream.Stream<Path> stream=Files.list(fonts)){count=stream.count();}assertEquals(2,count);
        GameFontRepair.apply(root.toFile(),config);assertEquals(1,config.getJSONArray("fontSub").length());assertArrayEquals(data,Files.readAllBytes(fonts.resolve("Power Green.ttf")));
        JSONObject custom=new JSONObject().put("fontSub",new JSONArray().put("power green>My Accessible Font"));GameFontRepair.apply(root.toFile(),custom);
        assertEquals("power green>My Accessible Font",custom.getJSONArray("fontSub").getString(0));
    }
    @Test public void corruptFontBoundsAreRejectedBeforeAnyModification()throws Exception {
        byte[] data=Files.readAllBytes(references().resolve("power green.ttf"));ByteBuffer.wrap(data).putInt(20,Integer.MAX_VALUE);
        try{GameFontRepair.repair(data,"PFD Broken");fail("Corrupt table accepted");}catch(java.io.IOException expected){}
    }
}
