package io.github.afsenovilla.ashdroid.launcher;
import static org.junit.Assert.*;
import android.content.Context;
import android.util.Base64;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
@RunWith(RobolectricTestRunner.class) @Config(sdk=33)
public class GameUpdatesTest {
  private Context context;private File game;private List<String> requests;private Map<String,String> remote;
  private static final String REV="1234567890abcdef1234567890abcdef12345678",BLOB="abcdef1234567890abcdef1234567890abcdef12";
  private void put(String path,String content)throws Exception{File f=new File(game,path);f.getParentFile().mkdirs();Files.write(f.toPath(),content.getBytes("UTF-8"));}
  private static String content(String text)throws Exception{return new JSONObject().put("encoding","base64").put("content",Base64.encodeToString(text.getBytes("UTF-8"),Base64.NO_WRAP)).toString();}
  private String branch(GameLibrary.Game g){return GameUpdates.API+"infinitefusion/"+g.repo+"/branches/releases";}
  private String settings(GameLibrary.Game g){return GameUpdates.API+"infinitefusion/"+g.repo+"/contents/Data/Scripts/001_Settings.rb?ref="+REV;}
  private String tree(){return GameUpdates.API+GameUpdates.SPRITE_REPO+"/git/trees/master";}
  @Before public void setup()throws Exception{
    context=RuntimeEnvironment.getApplication();game=Files.createTempDirectory("pfd-updates").toFile();requests=new ArrayList<>();remote=new HashMap<>();
    put("Data/Scripts/001_Settings.rb","GAME_VERSION_NUMBER = \"6.9.1\"\nHOENN_VERSION_NUMBER = \"1.2.3\"\n");
    put("Data/sprites/CUSTOM_SPRITES","hello\n");put("Data/sprites/BASE_SPRITES","base\n");
    for(GameLibrary.Game g:GameLibrary.Game.values()){
      remote.put(branch(g),"{\"commit\":{\"sha\":\""+REV+"\"}}");
      remote.put(settings(g),content("GAME_VERSION_NUMBER = \"6.9.1\"\nHOENN_VERSION_NUMBER = \"1.2.3\"\n"));
    }
    JSONArray entries=new JSONArray();for(String name:new String[]{"CUSTOM_SPRITES","BASE_SPRITES","Settings.rb"})entries.put(new JSONObject().put("path",name).put("type","blob").put("size",128).put("sha",name.equals("Settings.rb")?BLOB:GameUpdates.blobHash(new File(game,"Data/sprites/"+name))));
    remote.put(tree(),new JSONObject().put("tree",entries).put("truncated",false).toString());
    remote.put(GameUpdates.API+GameUpdates.SPRITE_REPO+"/git/blobs/"+BLOB,content("NEWEST_SPRITEPACK_MONTH = 11\nNEWEST_SPRITEPACK_YEAR = 2026\n"));
  }
  private GameUpdates.Report check(GameLibrary.Game g,String revision)throws Exception{return GameUpdates.check(g,game,revision,true,(url,limit)->{requests.add(url);String body=remote.get(url);if(body==null)throw new IOException("offline fixture");return body;},1000000,text->{});}
  @Test public void sameRevisionAndCatalogsMatchWithoutChangingFiles()throws Exception{
    Map<String,String> before=new TreeMap<>();try(java.util.stream.Stream<Path> paths=Files.walk(game.toPath())){paths.filter(Files::isRegularFile).forEach(p->{try{before.put(p.toString(),new String(Files.readAllBytes(p),"UTF-8"));}catch(IOException e){throw new RuntimeException(e);}});}
    GameUpdates.Report r=check(GameLibrary.Game.KANTO,REV);assertEquals("Game is up to date",r.gameStatus);assertEquals("Sprite catalogs are up to date",r.spriteStatus);assertTrue(r.text().contains("November 2026"));
    for(Map.Entry<String,String> f:before.entrySet())assertEquals(f.getValue(),new String(Files.readAllBytes(Paths.get(f.getKey())),"UTF-8"));
    try(java.util.stream.Stream<Path> paths=Files.walk(game.toPath())){assertEquals(before.size(),paths.filter(Files::isRegularFile).count());}
    assertTrue(requests.contains(GameUpdates.API+GameUpdates.SPRITE_REPO+"/git/blobs/"+BLOB));
  }
  @Test public void numericVersionsAndHoennIdentityUseCorrectRepository()throws Exception{
    assertTrue(GameUpdates.compareVersions("6.10.0","6.9.9")>0);assertEquals(0,GameUpdates.compareVersions("6.9","6.9.0"));
    remote.put(settings(GameLibrary.Game.HOENN),content("HOENN_VERSION_NUMBER = \"1.10.0\""));GameUpdates.Report r=check(GameLibrary.Game.HOENN,"");
    assertEquals("1.2.3",r.installedVersion);assertEquals("Game update available",r.gameStatus);assertTrue(requests.contains(branch(GameLibrary.Game.HOENN)));assertFalse(requests.contains(branch(GameLibrary.Game.KANTO)));
  }
  @Test public void importedAndDifferentRevisionsDoNotClaimExactMatch()throws Exception{
    assertEquals("Game version matches",check(GameLibrary.Game.KANTO,"").gameStatus);
    assertEquals("Different release build available",check(GameLibrary.Game.KANTO,BLOB).gameStatus);
  }
  @Test public void independentFailuresStillReturnTheOtherResult()throws Exception{
    String saved=remote.remove(branch(GameLibrary.Game.KANTO));GameUpdates.Report r=check(GameLibrary.Game.KANTO,REV);assertFalse(r.gameKnown);assertTrue(r.spritesKnown);
    remote.put(branch(GameLibrary.Game.KANTO),saved);remote.remove(tree());r=check(GameLibrary.Game.KANTO,REV);assertTrue(r.gameKnown);assertFalse(r.spritesKnown);
  }
  @Test public void missingAndCustomCatalogsHaveHonestResults()throws Exception{
    put("Data/sprites/CUSTOM_SPRITES","custom data\n");assertEquals("New or different sprite catalog available",check(GameLibrary.Game.KANTO,REV).spriteStatus);
    assertTrue(new File(game,"Data/sprites/CUSTOM_SPRITES").delete());assertTrue(new File(game,"Data/sprites/BASE_SPRITES").delete());assertEquals("Sprite catalog data is not installed",check(GameLibrary.Game.KANTO,REV).spriteStatus);
  }
  @Test public void invalidShortRevisionAndTruncatedTreeAreReportedWithoutCrashing()throws Exception{
    remote.put(branch(GameLibrary.Game.KANTO),"{\"commit\":{\"sha\":\"short\"}}");remote.put(tree(),"{\"truncated\":true,\"tree\":[]}");GameUpdates.Report r=check(GameLibrary.Game.KANTO,REV);
    assertFalse(r.gameKnown);assertFalse(r.spritesKnown);assertTrue(r.text().contains("unavailable"));
  }
  @Test public void cacheIsScopedToEditionAndCanonicalFolder()throws Exception{
    GameUpdates.Report r=check(GameLibrary.Game.KANTO,REV);context.getSharedPreferences("pfd-storage",0).edit().putString("direct-kanto",game.getPath()).commit();GameUpdates.remember(context,GameLibrary.Game.KANTO,r);
    assertEquals(r.checkedAt,GameUpdates.previous(context,GameLibrary.Game.KANTO).checkedAt);assertNull(GameUpdates.previous(context,GameLibrary.Game.HOENN));
    context.getSharedPreferences("pfd-storage",0).edit().putString("direct-kanto",game.getParent()).commit();assertNull(GameUpdates.previous(context,GameLibrary.Game.KANTO));
  }
  @Test public void gitBlobHashAndCancellationAreVerified()throws Exception{
    assertEquals("ce013625030ba8dba906f756967f9e9ca394464a",GameUpdates.blobHash(new File(game,"Data/sprites/CUSTOM_SPRITES")));
    Thread.currentThread().interrupt();try{check(GameLibrary.Game.KANTO,REV);fail();}catch(IOException expected){}finally{Thread.interrupted();}
  }
}
