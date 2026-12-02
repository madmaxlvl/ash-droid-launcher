package io.github.afsenovilla.ashdroid.launcher;

import java.io.*;
import java.util.Locale;

/** Save copying only. No game scripts are loaded and no source save is removed. */
final class SaveFiles {
    private SaveFiles() {}

    static boolean isSave(String name) {
        return name.toLowerCase(Locale.ROOT).matches(".+\\.(rxdata|rvdata|rvdata2)(\\.bak)?");
    }

    static boolean hasSaves(File root) {
        File[] children = root.listFiles();
        if (children == null) return false;
        for (File child : children) if (child.isFile() && isSave(child.getName())) return true;
        return false;
    }

    static boolean canSeed(File source, File target) throws IOException {
        File[] children=source.listFiles();if(children==null)return !source.exists();
        for(File child:children) if(child.isFile() && isSave(child.getName())) {
            File existing=new File(target,child.getName());
            if(existing.exists() && (!existing.isFile() || !same(child,existing)))return false;
        }
        return true;
    }

    static boolean same(File a, File b) throws IOException {
        if(a.length()!=b.length())return false;
        try(InputStream x=new BufferedInputStream(new FileInputStream(a));InputStream y=new BufferedInputStream(new FileInputStream(b))) {
            int n;while((n=x.read())!=-1)if(n!=y.read())return false;
            return y.read()==-1;
        }
    }

    /** Adopt old game-folder saves without replacing an edition's current saves. */
    static void seed(File source, File target) throws IOException {
        if (source.getCanonicalFile().equals(target.getCanonicalFile())) return;
        File[] children = source.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (child.isFile() && isSave(child.getName())) {
                File dest = new File(target, child.getName());
                if (!dest.exists()) atomicCopy(child, dest);
            } else if (child.isDirectory() && (child.getName().equalsIgnoreCase("Save Files")
                    || child.getName().equalsIgnoreCase("saves"))) {
                seed(child, target);
            }
        }
    }

    /** Back up every collision before restoring any file. Keeps all source files. */
    static void restore(File staged, File target, File backup) throws IOException {
        backUpCollisions(staged, target, backup);
        copyTree(staged, target);
    }

    private static void backUpCollisions(File staged, File target, File backup) throws IOException {
        File[] children = staged.listFiles();
        if (children == null) throw new IOException("Cannot read staged saves");
        for (File child : children) {
            File dest = new File(target, child.getName());
            File copy = new File(backup, child.getName());
            if (child.isDirectory()) {
                if (dest.isFile()) throw new IOException("Save folder conflicts with an existing file");
                backUpCollisions(child, dest, copy);
            } else if (dest.exists()) {
                if (!dest.isFile()) throw new IOException("Save file conflicts with an existing folder");
                atomicCopy(dest, copy);
            }
        }
    }

    private static void copyTree(File source, File target) throws IOException {
        File[] children = source.listFiles();
        if (children == null) throw new IOException("Cannot read staged saves");
        for (File child : children) {
            File dest = new File(target, child.getName());
            if (child.isDirectory()) copyTree(child, dest);
            else atomicCopy(child, dest);
        }
    }

    static void atomicCopy(File source, File target) throws IOException {
        File parent = target.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) throw new IOException("Cannot create save directory");
        File temporary = File.createTempFile(".pfd-save-", ".tmp", parent);
        try {
            try (InputStream in = new FileInputStream(source); FileOutputStream out = new FileOutputStream(temporary)) {
                byte[] buffer = new byte[65536];
                int size;
                while ((size = in.read(buffer)) != -1) out.write(buffer, 0, size);
                out.getFD().sync();
            }
            if (!temporary.renameTo(target)) throw new IOException("Cannot activate restored save; backup was retained");
        } finally {
            if (temporary.exists()) temporary.delete();
        }
    }
}
