package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

/** Reviewed installation paths and direct child creation for the native filesystem runtime. */
public final class InstallFolders {
    private InstallFolders() {}

    public static File createChild(File root,File parent,String rawName)throws IOException {
        String name=rawName==null?"":rawName.trim();
        if(name.isEmpty()||name.length()>100||name.equals(".")||name.equals("..")||name.startsWith(".")
                ||name.indexOf('/')>=0||name.indexOf('\\')>=0||name.chars().anyMatch(ch->Character.isISOControl(ch)))
            throw new IOException("Enter a folder name using letters, numbers or spaces, without slashes.");
        File base=root.getCanonicalFile(),current=parent.getCanonicalFile();
        if(!within(base,current)||!current.isDirectory())throw new IOException("This folder is outside the selected storage.");
        File child=new File(current,name).getCanonicalFile();
        if(!current.equals(child.getParentFile()))throw new IOException("Choose a direct child folder.");
        if(child.exists())throw new IOException("A folder or file with that name already exists.");
        if(!child.mkdir())throw new IOException("Cannot create that folder. Check storage access and free space.");
        return child;
    }

    static boolean within(File parent,File child) {
        return parent.equals(child)||child.getPath().startsWith(parent.getPath()+File.separator);
    }

    public static File review(Context c,String profile,File selected)throws IOException {
        if(!Arrays.asList("legacy","kanto","hoenn").contains(profile))throw new IOException("Choose a game edition first.");
        File target=selected.getCanonicalFile(),current=GameLibrary.slot(c,profile).getCanonicalFile();
        if(!target.isDirectory()||!target.canRead()||!target.canWrite())throw new IOException("Choose a readable, writable folder.");
        if(target.getParentFile()==null)throw new IOException("Create a game folder inside this storage first.");
        if(target.equals(current))return target;
        File currentGame=new File(current,"game");
        if(currentGame.exists())throw new IOException("This edition is already installed. Use its current folder, or uninstall it while keeping saves before choosing a new location.");
        // Keep retained progress and backup trees connected to their original slot.
        if(current.exists()) {
            String[] entries=current.list();
            if(entries==null)throw new IOException("The current installation location is unavailable.");
            boolean retained=entries.length>0;
            if(profile.equals("legacy")&&current.equals(c.getFilesDir().getCanonicalFile()))
                retained=SaveFiles.hasSaves(current)||new File(current,"userdata").exists()||new File(current,"saves").exists()||new File(current,"save-backups").exists();
            if(retained)throw new IOException("The current edition folder contains saved data. Use that folder to keep your saves and backups connected, or export them before changing locations.");
        }
        String[] entries=target.list();
        if(entries==null||entries.length>0)throw new IOException("Choose an empty folder, or create a new folder for this edition.");
        for(String other:Arrays.asList("legacy","kanto","hoenn")) {
            if(other.equals(profile))continue;
            File occupied=GameLibrary.slot(c,other).getCanonicalFile();
            // The original legacy root is the app files directory; edition defaults live below it.
            if(other.equals("legacy")&&occupied.equals(c.getFilesDir().getCanonicalFile()))continue;
            if(within(occupied,target)||within(target,occupied))throw new IOException("Keep each game's installation in a separate folder.");
        }
        for(GameLibrary.Game other:GameLibrary.Game.values())if(!other.id.equals(profile)&&GameLibrary.linked(c,other)) {
            File linked=GameLibrary.gameFolder(c,other).getCanonicalFile();
            if(within(linked,target)||within(target,linked))throw new IOException("Choose a folder outside the other edition's linked game.");
        }
        return target;
    }
}
