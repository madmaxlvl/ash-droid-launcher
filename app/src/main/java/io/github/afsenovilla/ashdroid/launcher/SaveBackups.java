package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/** Closed-game snapshots of real save files, independent of game assets. */
final class SaveBackups {
    private SaveBackups() { }
    static File root(Context c) { return new File(GameLibrary.persistentSaves(c).getParentFile(),".pfd-save-backups-"+GameLibrary.active(c)); }
    static File[] list(Context c) { return list(root(c)); }
    private static File[] list(File root) {
        File[] result=root.listFiles(f->f.isDirectory() && f.getName().matches("backup-[0-9]{13}-[0-9a-f]{12}") && new File(f,".sha256").isFile());
        if(result==null)return new File[0];
        Arrays.sort(result,(a,b)->b.getName().compareTo(a.getName()));return result;
    }
    static void snapshot(Context c) throws IOException {
        if (!GameLibrary.active(c).equals("kanto") && !GameLibrary.active(c).equals("hoenn")) return;
        snapshot(GameInstaller.saveDir(c),root(c));
    }
    static void snapshot(File saves,File root) throws IOException {
        File[] files=saves.listFiles(f->f.isFile() && SaveFiles.isSave(f.getName()));
        if(files==null || files.length==0)return;
        if(files.length>256)throw new IOException("Too many save files to snapshot safely");
        Arrays.sort(files,Comparator.comparing(File::getName));
        String digest=digest(files);
        File[] previous=list(root);
        for(File p:previous)if(Util.readText(new File(p,".sha256")).trim().equals(digest))return;
        if(!root.isDirectory() && !root.mkdirs())throw new IOException("Cannot create save backup directory");
        File stage=new File(root,".stage-"+UUID.randomUUID());
        if(!stage.mkdir())throw new IOException("Cannot stage save backup");
        try {
            File[] copies=new File[files.length];
            for(int i=0;i<files.length;i++) { copies[i]=new File(stage,files[i].getName());SaveFiles.atomicCopy(files[i],copies[i]); }
            if(!digest.equals(digest(copies)))throw new IOException("Save changed during backup; snapshot was not activated");
            Util.writeText(new File(stage,".sha256"),digest+"\n");
            long stamp=System.currentTimeMillis();
            if(previous.length>0)stamp=Math.max(stamp,Long.parseLong(previous[0].getName().substring(7,20))+1);
            File dest=new File(root,"backup-"+stamp+"-"+UUID.randomUUID().toString().replace("-", "").substring(0,12));
            if(!stage.renameTo(dest))throw new IOException("Cannot activate save backup");
            File[] all=list(root);
            // Only this feature's validated snapshot folders are eligible for retention.
            for(int i=10;i<all.length;i++)Util.deleteRecursive(all[i]);
        } finally { if(stage.exists())Util.deleteRecursive(stage); }
    }
    private static String digest(File[] files) throws IOException {
        try {
            MessageDigest hash=MessageDigest.getInstance("SHA-256");long total=0;
            for(File f:files) {
                File canonical=f.getCanonicalFile();
                if(!canonical.getParentFile().equals(f.getParentFile().getCanonicalFile()) || !canonical.getName().equals(f.getName()))
                    throw new IOException("Save symbolic links are not supported");
                total+=f.length();if(total>256L*1024*1024)throw new IOException("Save backup exceeds 256 MiB");
                hash.update(f.getName().getBytes(StandardCharsets.UTF_8));hash.update((byte)0);
                hash.update(Long.toString(f.length()).getBytes(StandardCharsets.US_ASCII));hash.update((byte)0);
                try(InputStream in=new FileInputStream(f)) { byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)hash.update(b,0,n); }
            }
            StringBuilder result=new StringBuilder();for(byte b:hash.digest())result.append(String.format(Locale.ROOT,"%02x",b&255));return result.toString();
        } catch(NoSuchAlgorithmException e) { throw new IOException(e); }
    }
    static void restore(Context c, File chosen) throws IOException {
        File canonical=chosen.getCanonicalFile();
        if(!canonical.getParentFile().equals(root(c).getCanonicalFile()) || !Arrays.asList(list(c)).contains(chosen))throw new IOException("Unknown save backup");
        File[] files=chosen.listFiles(f->f.isFile() && SaveFiles.isSave(f.getName()));
        if(files==null || files.length==0)throw new IOException("Empty save backup");
        Arrays.sort(files,Comparator.comparing(File::getName));
        if(!Util.readText(new File(chosen,".sha256")).trim().equals(digest(files)))throw new IOException("Backup checksum mismatch; saves were not changed");
        File target=GameInstaller.saveDir(c);
        // This backup is retained outside the rotation, including all current files.
        File stage=new File(root(c),".restore-"+UUID.randomUUID());
        if(!stage.mkdirs())throw new IOException("Cannot stage restore");
        try {
            for(File f:files)SaveFiles.atomicCopy(f,new File(stage,f.getName()));
            SaveFiles.restore(stage,target,new File(root(c),"before-restore-"+System.currentTimeMillis()));
        } finally { Util.deleteRecursive(stage); }
    }
}
