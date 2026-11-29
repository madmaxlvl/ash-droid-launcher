package io.github.afsenovilla.ashdroid.launcher;

import java.io.*;
import java.nio.file.Files;
import java.util.Arrays;

public final class SaveFilesTest {
    private static int checks;
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        checks++;
    }
    private static File save(File root, String name, int value) throws IOException {
        File out = new File(root, name);
        out.getParentFile().mkdirs();
        Files.write(out.toPath(), new byte[] {4, 8, (byte)value});
        return out;
    }
    private static byte[] read(File file) throws IOException { return Files.readAllBytes(file.toPath()); }
    private static void same(File first, File second, String message) throws IOException {
        check(Arrays.equals(read(first), read(second)), message);
    }
    public static void main(String[] args) throws Exception {
        File root = Files.createTempDirectory("PokéFusionDS-save-test-").toFile();
        File game = new File(root, "Kanto/game"), kanto = new File(root, "Kanto/saves");
        File old = save(game, "Game.rxdata", 1);
        File named = save(game, "Save Files/File A.rxdata", 2);
        save(game, "Scripts.txt", 3);
        SaveFiles.seed(game, kanto);
        same(old, new File(kanto, "Game.rxdata"), "Game-folder save was not adopted");
        same(named, new File(kanto, "File A.rxdata"), "Named Infinite Fusion slot was not adopted");
        check(!new File(kanto, "Scripts.txt").exists(), "Non-save content was adopted");
        save(game, "Game.rxdata", 4);
        SaveFiles.seed(game, kanto);
        check(read(new File(kanto, "Game.rxdata"))[2] == 1, "Existing edition save was overwritten while adopting");
        check(old.exists() && named.exists(), "Adoption removed original saves");
        File stage = new File(root, "staged"), backup = new File(root, "backup");
        File incoming = save(stage, "File A.rxdata", 5);
        SaveFiles.restore(stage, kanto, backup);
        check(read(new File(backup, "File A.rxdata"))[2] == 2, "Previous save was not backed up");
        same(incoming, new File(kanto, "File A.rxdata"), "Restore did not activate imported save");
        check(incoming.exists(), "Restore removed the staged original");
        File hoenn = new File(root, "Hoenn/saves");
        save(hoenn, "File A.rxdata", 9);
        check(read(new File(hoenn, "File A.rxdata"))[2] == 9, "Other edition was modified");
        File blockedBackup = save(root, "unwritable-backup", 0);
        boolean failed = false;
        try { SaveFiles.restore(stage, kanto, blockedBackup); } catch (IOException expected) { failed = true; }
        check(failed, "Restore proceeded without a writable collision backup");
        same(incoming, new File(kanto, "File A.rxdata"), "Failed backup changed the active save");
        File conflict = new File(root, "conflict");
        save(conflict, "File A.rxdata/nested.rxdata", 7);
        failed = false;
        try { SaveFiles.restore(stage, conflict, new File(root, "backup2")); } catch (IOException expected) { failed = true; }
        check(failed, "File/folder collision was not rejected");
        check(new File(conflict, "File A.rxdata/nested.rxdata").isFile(), "Collision removed an existing file");
        check(SaveFiles.hasSaves(kanto), "Save discovery missed named slots");
        System.out.println("Save safety: " + checks + " checks passed");
    }
}
