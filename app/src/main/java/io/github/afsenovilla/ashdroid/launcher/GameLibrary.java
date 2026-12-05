package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.util.AtomicFile;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;

/** Separate installation slots; no game payload is bundled. */
public final class GameLibrary {
    public enum Game {
        KANTO("kanto", "Pokémon Infinite Fusion — Kanto", "infinitefusion-e18", "infinitefusion"),
        HOENN("hoenn", "Pokémon Infinite Fusion — Hoenn", "infinitefusion-hoenn-public", "infinitefusion-hoenn");
        public final String id, title, repo, iniTitle;
        Game(String id,String title,String repo,String iniTitle){this.id=id;this.title=title;this.repo=repo;this.iniTitle=iniTitle;}
    }
    public interface Progress { void report(String message); }
    private static final long MAX_DOWNLOAD=12L<<30, MAX_EXPANDED=20L<<30;
    private static final int MAX_FILES=350000;
    private static RandomAccessFile runtimeFile;
    private static FileLock runtimeLock;
    private GameLibrary() {}
    static File selection(Context c){return new File(c.getFilesDir(),"fusion-active");}
    public static String active(Context c){
        try { String s=new String(new AtomicFile(selection(c)).readFully(),StandardCharsets.UTF_8).trim();
            if(s.equals("kanto")||s.equals("hoenn"))return s;
        } catch(IOException ignored){} return "legacy";
    }
    public static File slot(Context c,String id){
        if(!id.equals("legacy")&&!id.equals("kanto")&&!id.equals("hoenn"))throw new IllegalArgumentException("Invalid profile");
        String custom=c.getSharedPreferences("pfd-storage",Context.MODE_PRIVATE).getString(id,null);
        return custom==null?defaultSlot(c,id):new File(custom);
    }
    static File defaultSlot(Context c,String id){return id.equals("legacy")?c.getFilesDir():new File(new File(c.getFilesDir(),"fusion-library"),id);}
    public static void setInstallDestination(Context c,String profile,File selected)throws IOException {
        try(Lease lease=new Lease(c)) {
            File target=InstallFolders.review(c,profile,selected);
            String linked=linkedPath(c,profile);
            if(linked!=null)throw new IOException("This edition uses a linked game folder. Keep that link, or remove it before installing a copy.");
            if(!c.getSharedPreferences("pfd-storage",0).edit().putString(profile,target.getPath()).commit())
                throw new IOException("Cannot remember the installation folder.");
        }
    }
    public static void setDestination(Context c,Game g,File parent)throws IOException{
        try(Lease lease=new Lease(c)){
            if (linkedPath(c,g.id) != null) throw new IOException("Detach the linked folder first.");
            File current=slot(c,g.id);
            if(current.exists()) {String[] children=current.list();if(children==null||children.length>0)throw new IOException("Current slot contains files or is unavailable; location was not changed.");}
            File target=new File(new File(parent,"PokéFusionDS"),g.id).getCanonicalFile();
            if(target.exists()) {String[] children=target.list();if(children==null||children.length>0)throw new IOException("Destination slot is not empty; choose a different folder.");}
            if(!target.isDirectory()&&!target.mkdirs())throw new IOException("Cannot create destination");
            if(!target.canWrite())throw new IOException("Destination is not writable");
            if(!c.getSharedPreferences("pfd-storage",Context.MODE_PRIVATE).edit().putString(g.id,target.getPath()).commit())throw new IOException("Cannot save destination");
        }
    }
    static void validateGame(File root,Game g)throws IOException{
        File ini=GameInstaller.findIni(root);
        if(ini==null||!new File(root,"Data/Scripts.rxdata").isFile()||!new File(root,"Graphics").isDirectory()||!new File(root,"Audio").isDirectory())throw new IOException("Select the complete extracted game folder containing Game.ini, Data, Graphics and Audio.");
        if(!Arrays.stream(Util.readText(ini).split("\\r?\\n")).anyMatch(line->line.trim().equalsIgnoreCase("Title="+g.iniTitle)))throw new IOException("Game identity does not match the selected edition.");
    }
    private static String linkedPath(Context c, String id) {
        return c.getSharedPreferences("pfd-storage", Context.MODE_PRIVATE).getString("direct-"+id, null);
    }
    static boolean linked(Context c) { return linkedPath(c, active(c)) != null; }

    public static boolean linked(Context c,Game edition){return linkedPath(c,edition.id)!=null;}
    public static File gameFolder(Context c,Game edition){return game(c,edition);}
    public static void uninstall(Context c,Game edition,File reviewed,Progress progress)throws IOException {
        try(Lease lease=new Lease(c)){
            File target=game(c,edition);
            if(!target.getCanonicalFile().equals(reviewed.getCanonicalFile()))throw new IOException("The game location changed. Reopen Uninstall to review it.");
            if(linked(c,edition)){
                if(!c.getSharedPreferences("pfd-storage",0).edit().remove("direct-"+edition.id).remove("saves-"+edition.id).commit())throw new IOException("Cannot remove the game link.");
                return;
            }
            String save=c.getSharedPreferences("pfd-storage",0).getString("saves-"+edition.id,null);
            if(save!=null&&new File(save).getCanonicalPath().startsWith(target.getCanonicalPath()+File.separator))throw new IOException("The selected saves are inside the game folder. Export them before uninstalling.");
            GameRemoval.remove(slot(c,edition.id),reviewed,progress);
        }
    }

    /** Deterministic location lets a re-linked external installation rediscover its saves. */
    static File persistentSaves(Context c) {
        File game = activeGame(c);
        if (!linked(c)) return new File(root(c), "saves");
        File parent = game.getParentFile();
        if (game.getName().equalsIgnoreCase("game") && parent != null
                && parent.getName().equals(active(c))) return new File(parent, "saves");
        return new File(game, ".pokefusionds/" + active(c) + "/saves");
    }

    static File selectedSaves(Context c) {
        String chosen = c.getSharedPreferences("pfd-storage",0).getString("saves-"+active(c),null);
        if(chosen != null) return new File(chosen);
        File old = new File(root(c),"saves");
        return linked(c) && !SaveFiles.hasSaves(old) ? persistentSaves(c) : old;
    }

    static void rememberSaves(Context c, File folder) throws IOException {
        if (!c.getSharedPreferences("pfd-storage",0).edit().putString("saves-"+active(c),folder.getCanonicalPath()).commit())
            throw new IOException("Cannot remember the save location");
    }

    public static void link(Context c, Game edition, File source) throws IOException {
        try (Lease lease = new Lease(c)) {
            File selected = source.getCanonicalFile();
            validateGame(selected, edition);
            if (!selected.canRead() || !selected.canWrite())
                throw new IOException("This folder needs read and write access for saves and configuration.");
            File managed = new File(slot(c, edition.id), "game").getCanonicalFile();
            if (managed.exists() && !managed.equals(selected))
                throw new IOException("This slot already contains a managed game.");
            if (!c.getSharedPreferences("pfd-storage",Context.MODE_PRIVATE).edit().putString("direct-"+edition.id,selected.getPath()).remove("saves-"+edition.id).commit())
                throw new IOException("Cannot save the linked folder.");
        }
    }

    static File activeGame(Context c) {
        for (Game edition : Game.values()) if (edition.id.equals(active(c))) return game(c,edition);
        return new File(root(c), "game");
    }

    static void unlink(Context c) {
        if (!c.getSharedPreferences("pfd-storage",Context.MODE_PRIVATE).edit().remove("direct-"+active(c)).remove("saves-"+active(c)).commit())
            throw new IllegalStateException("Cannot detach the game folder.");
    }

    static void validateActive(Context c) throws IOException {
        for (Game edition : Game.values()) {
            if (edition.id.equals(active(c))) { validateGame(game(c,edition),edition); return; }
        }
        if (GameInstaller.findIni(GameInstaller.gameDir(c)) == null) throw new IOException("Game.ini is missing.");
    }

    public static void importFolder(Context c,Game g,File source,Progress progress)throws IOException{
        checkCancelled();
        try(Lease lease=new Lease(c)){
            if (linkedPath(c,g.id) != null) throw new IOException("Detach the linked folder before importing.");
            File src=source.getCanonicalFile(),dir=slot(c,g.id).getCanonicalFile(),dest=game(c,g);
            validateGame(src,g);
            if(dest.exists())throw new IOException("Slot already contains a game; existing files were not replaced.");
            if(dir.equals(src)||dir.getPath().startsWith(src.getPath()+File.separator)||src.getPath().startsWith(dir.getPath()+File.separator))throw new IOException("Source and destination must be separate folders.");
            if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create destination");
            File stage=new File(dir,"folder-import-"+UUID.randomUUID());if(!stage.mkdir())throw new IOException("Cannot create import staging folder");
            try{
                long[] stats={0,0};copyTree(src,stage,stats,progress,0);
                validateGame(stage,g);
                checkCancelled();
                if(!new File(stage,".ashdroid_installed").createNewFile())throw new IOException("Cannot mark import");
                if(dest.exists()||!stage.renameTo(dest))throw new IOException("Cannot activate imported game");
                progress.report("Imported "+stats[0]+" entries");
            }finally{if(stage.exists())Util.deleteRecursive(stage);}
        }
    }
    private static void copyTree(File src,File dst,long[] stats,Progress progress,int depth)throws IOException{
        checkCancelled();
        if(depth>64)throw new IOException("Folder nesting limit exceeded");
        File[] children=src.listFiles();if(children==null)throw new IOException("Cannot read "+src.getName());
        byte[] buf=new byte[65536];
        for(File child:children){
            String name=child.getName();if(depth==0&&(name.equals(".ashdroid_installed")||name.equals(".fusion-revision")||name.equals(".ashdroid_verified")||name.equals(".pfd-ui")))continue;
            if(!child.getCanonicalFile().equals(child.getAbsoluteFile()))throw new IOException("Symbolic links are not supported");
            if(++stats[0]>MAX_FILES)throw new IOException("Folder file limit exceeded");
            File out=new File(dst,name);
            if(child.isDirectory()){if(!out.mkdir())throw new IOException("Cannot create "+name);copyTree(child,out,stats,progress,depth+1);}
            else {try(InputStream in=new FileInputStream(child);OutputStream os=new FileOutputStream(out)){int n;while((n=in.read(buf))!=-1){checkCancelled();stats[1]+=n;if(stats[1]>MAX_EXPANDED)throw new IOException("Folder size limit exceeded");os.write(buf,0,n);}}}
            if(stats[0]%250==0)progress.report("Importing: "+stats[0]+" entries / "+(stats[1]>>20)+" MiB");
        }
    }
    public static File root(Context c){return slot(c,active(c));}
    static File game(Context c,Game g){
        String direct = linkedPath(c,g.id);
        return direct == null ? new File(slot(c,g.id),"game") : new File(direct);
    }
    public static boolean installed(Context c,Game g){
        if (linkedPath(c,g.id) != null) return new File(game(c,g),"Data/Scripts.rxdata").isFile();
        return new File(game(c,g),".ashdroid_installed").isFile();
    }
    public static String revision(Context c,Game g){
        File f=new File(game(c,g),".fusion-revision");
        try {String s=Util.readText(f).trim();return validSha(s)?s:"";} catch(IOException e){return "";}
    }
    private static boolean validSha(String s){return s!=null&&s.matches("[a-f0-9]{40}");}
    static class Lease implements Closeable {
        final RandomAccessFile file; final FileLock lock;
        Lease(Context c)throws IOException{
            file=new RandomAccessFile(new File(c.getFilesDir(),"fusion-runtime.lock"),"rw");
            FileLock got=null;
            try {got=file.getChannel().tryLock(); if(got==null)throw new IOException("Close the running game before managing installations.");}
            catch(OverlappingFileLockException e){file.close();throw new IOException("A game operation is already running.",e);}
            catch(IOException e){file.close();throw e;} lock=got;
        }
        public void close()throws IOException{try{lock.release();}finally{file.close();}}
    }
    public static synchronized void beginRuntime(Context c){
        if(runtimeLock!=null)return;
        try {Lease lease=new Lease(c);runtimeFile=lease.file;runtimeLock=lease.lock;}
        catch(IOException e){throw new IllegalStateException("Cannot launch while installation is being modified",e);}
    }
    public static synchronized void endRuntime(){
        try{if(runtimeLock!=null)runtimeLock.release();}catch(IOException ignored){}
        try{if(runtimeFile!=null)runtimeFile.close();}catch(IOException ignored){}
        runtimeFile=null;runtimeLock=null;
    }
    public static boolean busy(Context c){try(Lease lease=new Lease(c)){return false;}catch(IOException e){return true;}}
    public static void select(Context c,String id)throws IOException{
        try(Lease lease=new Lease(c)){
            File d=slot(c,id); if(!d.isDirectory()&&!d.mkdirs())throw new IOException("Cannot create game slot");
            AtomicFile f=new AtomicFile(selection(c));FileOutputStream out=f.startWrite();
            try{out.write(id.getBytes(StandardCharsets.UTF_8));f.finishWrite(out);}catch(IOException e){f.failWrite(out);throw e;}
        }
    }
    private static HttpURLConnection open(String raw)throws IOException{
        checkCancelled();
        URL url=new URL(raw);
        for(int i=0;i<6;i++){
            if(!url.getProtocol().equals("https")||!(url.getHost().equals("api.github.com")||url.getHost().equals("codeload.github.com")||url.getHost().equals("github.com")))throw new IOException("Unexpected download host");
            HttpURLConnection h=(HttpURLConnection)url.openConnection();h.setInstanceFollowRedirects(false);h.setConnectTimeout(20000);h.setReadTimeout(60000);h.setRequestProperty("User-Agent","PokeFusionDS/0.2.2");
            int code=h.getResponseCode();
            if(code>=300&&code<400){String location=h.getHeaderField("Location");h.disconnect();if(location==null)throw new IOException("Missing redirect");url=new URL(url,location);continue;}
            if(code!=200){h.disconnect();throw new IOException("GitHub HTTP "+code);}
            return h;
        }throw new IOException("Too many redirects");
    }
    public static String latest(Game g)throws IOException{
        HttpURLConnection h=open("https://api.github.com/repos/infinitefusion/"+g.repo+"/branches/releases");
        try(InputStream in=h.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>1024*1024)throw new IOException("Unexpected version response");out.write(b,0,n);}
            String sha=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8)).getJSONObject("commit").getString("sha");if(!validSha(sha))throw new IOException("Invalid version response");return sha;
        }catch(org.json.JSONException e){throw new IOException("Invalid GitHub response",e);}finally{h.disconnect();}
    }
    /** Downloads a pinned official commit; refuses to replace existing installations in this test release. */
    public static void install(Context c,Game g,Progress progress)throws IOException{
        checkCancelled();
        try(Lease lease=new Lease(c)){
            if (linkedPath(c,g.id) != null) throw new IOException("Detach the linked folder before downloading.");
            File dir=slot(c,g.id);if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create game folder");
            File dest=game(c,g);if(dest.exists())throw new IOException("This slot already contains files. Updating in place is disabled in this test to protect saves.");
            if(dir.getUsableSpace() < (512L<<20))throw new IOException("Not enough free space for the game archive and extraction");
            File stage=new File(dir,"fusion-stage-"+UUID.randomUUID());if(!stage.mkdirs())throw new IOException("Cannot create staging folder");
            try {
                progress.report("Checking official release…");String sha=latest(g);
                File archive=new File(stage,"download.zip"),tree=new File(stage,"tree");
                download(g,sha,archive,progress);if(!tree.mkdirs())throw new IOException("Cannot create extraction folder");
                unzip(archive,tree,progress);File root=GameInstaller.findGameRoot(tree,4);
                if(root==null||!new File(root,"Data/Scripts.rxdata").isFile()||!new File(root,"Graphics").isDirectory()||!new File(root,"Audio").isDirectory())throw new IOException("Downloaded archive is not a complete game");
                File ini=GameInstaller.findIni(root);if(ini==null||!Arrays.stream(Util.readText(ini).split("\\r?\\n")).anyMatch(line -> line.trim().equalsIgnoreCase("Title="+g.iniTitle)))throw new IOException("Unexpected game identity");
                Util.writeText(new File(root,".fusion-revision"),sha);if(!new File(root,".ashdroid_installed").createNewFile())throw new IOException("Cannot mark installation");
                checkCancelled();if(dest.exists()||!root.renameTo(dest))throw new IOException("Cannot activate installation");
                progress.report("Installed "+sha.substring(0,8));
            }finally{Util.deleteRecursive(stage);}
        }
    }
    // Codeload may use chunked transfer encoding, with no Content-Length. In that
    // case compare streamed uncompressed ZIP data with the pinned Git tree size.
    // This is an estimate (archive export rules can differ from Git tree entries).
    private static long estimateExpandedBytes(Game g,String sha){
        HttpURLConnection h=null;
        try{
            h=open("https://api.github.com/repos/infinitefusion/"+g.repo+"/git/trees/"+sha+"?recursive=1");
            try(InputStream in=h.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){if(out.size()+n>32*1024*1024)return -1;out.write(b,0,n);}
                JSONObject obj=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));
                if(obj.optBoolean("truncated",true))return -1;
                org.json.JSONArray tree=obj.getJSONArray("tree");long sum=0;
                for(int i=0;i<tree.length();i++){
                    JSONObject e=tree.getJSONObject(i);
                    if("blob".equals(e.optString("type"))){long size=e.optLong("size",-1);if(size<0||size>MAX_EXPANDED-sum)return -1;sum+=size;}
                }
                return sum>0?sum:-1;
            }
        }catch(Exception e){return -1;}finally{if(h!=null)h.disconnect();}
    }
    /** Copy every raw ZIP byte to disk while counting compressed transfer bytes. */
    private static final class ArchiveTap extends FilterInputStream {
        final OutputStream out;long count;
        ArchiveTap(InputStream in,OutputStream out){super(in);this.out=out;}
        private void record(byte[] b,int off,int n)throws IOException{checkCancelled();if(n>0){count+=n;if(count>MAX_DOWNLOAD)throw new IOException("Download exceeds size limit");out.write(b,off,n);}}
        @Override public int read(byte[] b,int off,int len)throws IOException{int n=in.read(b,off,len);record(b,off,n);return n;}
        @Override public int read()throws IOException{int n=in.read();if(n>=0){byte[] b={(byte)n};record(b,0,1);}return n;}
        @Override public void close(){} // ZipInputStream does not own the raw network stream.
    }
    private static void download(Game g,String sha,File dest,Progress progress)throws IOException{
        IOException last=null;
        for(int attempt=1;attempt<=3;attempt++){
            HttpURLConnection h=null;
            try{
                h=open("https://codeload.github.com/infinitefusion/"+g.repo+"/zip/"+sha);
                long total=h.getContentLengthLong();if(total>MAX_DOWNLOAD)throw new IOException("Download exceeds size limit");
                long workTotal=-1;
                if(total<=0){
                    h.disconnect();h=null;
                    progress.report("Preparing download: calculating archive size…");
                    workTotal=estimateExpandedBytes(g,sha);
                    h=open("https://codeload.github.com/infinitefusion/"+g.repo+"/zip/"+sha);
                    total=h.getContentLengthLong();if(total>MAX_DOWNLOAD)throw new IOException("Download exceeds size limit");
                }
                long count=0,tick=System.nanoTime()/1000000L,work=0;
                DownloadMeter meter=new DownloadMeter(tick);
                progress.report(meter.update(tick,0,total,0,workTotal));
                try(InputStream in=new BufferedInputStream(h.getInputStream());FileOutputStream out=new FileOutputStream(dest)){
                    byte[] b=new byte[65536];int n;
                    ArchiveTap tap=new ArchiveTap(in,out);
                    if(total<=0&&workTotal>0){
                        // Decode only for progress; the full downloaded archive is still validated and extracted later.
                        try(ZipInputStream zip=new ZipInputStream(tap)){
                            int entries=0;ZipEntry e;
                            while((e=zip.getNextEntry())!=null){
                                if(++entries>MAX_FILES)throw new IOException("Archive file limit exceeded");
                                while((n=zip.read(b))!=-1){work+=n;if(work>MAX_EXPANDED)throw new IOException("Expanded archive too large");long now=System.nanoTime()/1000000L;if(now-tick>=500){progress.report(meter.update(now,tap.count,total,work,workTotal));tick=now;}}
                                zip.closeEntry();
                            }
                        }
                    }
                    // Includes the central directory/trailing bytes not consumed by the progress scanner.
                    while((n=tap.read(b))!=-1){long now=System.nanoTime()/1000000L;if(now-tick>=500){progress.report(meter.update(now,tap.count,total,work,workTotal));tick=now;}}
                    count=tap.count;out.getFD().sync();
                }
                if(total>0&&count!=total)throw new IOException("Incomplete download");if(count==0)throw new IOException("Empty download");
                progress.report("Download: 100%\nChecking archive and preparing installation…");return;
            }catch(IOException e){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("Installation cancelled.");last=e;dest.delete();progress.report("Download attempt "+attempt+" failed: "+e.getMessage());}
            finally{if(h!=null)h.disconnect();}
        }throw new IOException("Download failed after 3 attempts",last);
    }
    private static void unzip(File archive,File tree,Progress progress)throws IOException{
        long bytes=0;int count=0;String prefix=tree.getCanonicalPath()+File.separator;Set<String> seen=new HashSet<>();
        // ZipFile checks the central directory; read entries completely to verify CRC.
        try(ZipFile zip=new ZipFile(archive)){
            Enumeration<? extends ZipEntry> en=zip.entries();byte[] b=new byte[65536];
            while(en.hasMoreElements()){
                checkCancelled();
                ZipEntry e=en.nextElement();if(++count>MAX_FILES)throw new IOException("Archive file limit exceeded");
                File out=new File(tree,e.getName());String canon=out.getCanonicalPath();
                if(!canon.startsWith(prefix)||!seen.add(canon))throw new IOException("Unsafe or duplicate archive entry");
                if(e.isDirectory()){if(!out.isDirectory()&&!out.mkdirs())throw new IOException("Cannot create directory");continue;}
                File parent=out.getParentFile();if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("Cannot create directory");
                CRC32 crc=new CRC32();long size=0;
                try(InputStream in=zip.getInputStream(e);OutputStream os=new BufferedOutputStream(new FileOutputStream(out))){int n;while((n=in.read(b))!=-1){checkCancelled();bytes+=n;size+=n;if(bytes>MAX_EXPANDED)throw new IOException("Expanded archive too large");os.write(b,0,n);crc.update(b,0,n);}}
                if((e.getSize()>=0&&size!=e.getSize())||(e.getCrc()>=0&&crc.getValue()!=e.getCrc()))throw new IOException("Damaged archive entry");
                if(count%250==0)progress.report("Installing: "+DownloadMeter.percent(count,zip.size())+"%\n"+count+" / "+zip.size()+" archive entries\n"+(bytes>>20)+" MiB extracted");
            }
        }
    }
    static void checkCancelled()throws InterruptedIOException {
        if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("Installation cancelled.");
    }
}
