package io.github.afsenovilla.ashdroid.launcher;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

final class GameRemoval {
    private GameRemoval() {
    }

    static void remove(File file, File file2, GameLibrary.Progress progress) throws IOException {
        File canonicalFile = file.getCanonicalFile();
        File file3 = new File(canonicalFile, "game");
        if (!file3.getCanonicalFile().equals(file2.getCanonicalFile())) {
            throw new IOException("The game location changed. Reopen Uninstall to review it.");
        }
        if (!file3.getAbsoluteFile().equals(file3.getCanonicalFile())) {
            throw new IOException("The managed game folder is a symbolic link. Use Remove Link instead.");
        }
        if (!file3.exists()) {
            throw new IOException("The game folder is unavailable. Restore storage access before uninstalling.");
        }
        if (!file3.isDirectory() || !new File(file3, ".ashdroid_installed").isFile()) {
            throw new IOException("This is not a marked PokéFusionDS installation. No files were deleted.");
        }
        File[] fileArrListFiles = file3.listFiles();
        if (fileArrListFiles == null) {
            throw new IOException("Cannot read the game folder. No files were deleted.");
        }
        File file4 = new File(canonicalFile, "saves");
        if (file4.getCanonicalPath().startsWith(file3.getCanonicalPath() + File.separator)) {
            throw new IOException("Save folder points inside game assets. Export saves before uninstalling.");
        }
        SaveFiles.seed(file3, file4);
        File file5 = new File(canonicalFile, ".pfd-retained-saves/uninstall-" + UUID.randomUUID());
        ArrayList<File> arrayList = new ArrayList();
        try {
            for (File file6 : fileArrListFiles) {
                if (playerData(file6)) {
                    if (!file5.isDirectory() && !file5.mkdirs()) {
                        throw new IOException("Cannot create the save recovery folder.");
                    }
                    if (!file6.renameTo(new File(file5, file6.getName()))) {
                        throw new IOException("Cannot preserve " + file6.getName() + ". Uninstall was stopped.");
                    }
                    arrayList.add(file6);
                }
            }
            progress.report("Uninstalling game files…\nYour saves and backups are kept.");
            long[] jArr = {0};
            for (File file7 : fileArrListFiles) {
                if (file7.exists() && !file7.getName().equals(".ashdroid_installed")) {
                    delete(file7, jArr, progress);
                }
            }
            File file8 = new File(file3, ".ashdroid_installed");
            if (!file8.delete()) {
                throw new IOException("Cannot finish uninstall. Saves are preserved; try again.");
            }
            if (file3.delete()) {
                return;
            }
            file8.createNewFile();
            throw new IOException("Some game files remain. Saves are preserved; try Uninstall again.");
        } catch (IOException e) {
            for (File file9 : arrayList) {
                File file10 = new File(file5, file9.getName());
                if (!file10.renameTo(file9)) {
                    e.addSuppressed(new IOException("Recovery copy retained at " + file10));
                }
            }
            throw e;
        }
    }

    private static boolean playerData(File file) {
        String lowerCase = file.getName().toLowerCase(Locale.ROOT);
        return SaveFiles.isSave(file.getName()) || lowerCase.endsWith(".rxdata") || lowerCase.endsWith(".rvdata") || lowerCase.endsWith(".sav") || lowerCase.endsWith(".rxdata.bak") || (lowerCase.startsWith("game") && lowerCase.endsWith(".bak")) || (file.isDirectory() && (lowerCase.equals("save files") || lowerCase.equals("saves") || lowerCase.equals("backups") || lowerCase.equals(".pokefusionds") || lowerCase.startsWith(".pfd-save-backups-")));
    }

    private static void delete(File file, long[] jArr, GameLibrary.Progress progress) throws IOException {
        if (!(!file.getAbsoluteFile().equals(file.getCanonicalFile())) && file.isDirectory()) {
            File[] fileArrListFiles = file.listFiles();
            if (fileArrListFiles == null) {
                throw new IOException("Cannot read " + file + ". Saves remain preserved.");
            }
            for (File file2 : fileArrListFiles) {
                delete(file2, jArr, progress);
            }
        }
        if (!file.delete()) {
            throw new IOException("Cannot remove " + file + ". Saves remain preserved.");
        }
        long j = jArr[0] + 1;
        jArr[0] = j;
        if (j % 1000 == 0) {
            progress.report("Uninstalling: " + jArr[0] + " files removed\nYour saves and backups are kept.");
        }
    }
}
