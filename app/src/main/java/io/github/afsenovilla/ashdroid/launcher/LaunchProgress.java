package io.github.afsenovilla.ashdroid.launcher;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LaunchProgress {
    public final boolean complete;
    public final long elapsed;
    public final boolean failed;
    public final String stage;

    private LaunchProgress(String str, boolean z, boolean z2, long j) {
        this.stage = str;
        this.complete = z;
        this.failed = z2;
        this.elapsed = j;
    }

    public static LaunchProgress parse(String str, long j) {
        if (str == null) {
            str = "";
        }
        Matcher matcher = Pattern.compile("(?m)^(\\d+) PFD024: (.+)$").matcher(str.substring(Math.max(0, str.length() - 16384)));
        long j2 = -1;
        boolean z = false;
        String str2 = "Starting game runtime";
        boolean z2 = false;
        while (matcher.find()) {
            if (j2 < 0) {
                try {
                    j2 = Long.parseLong(matcher.group(1));
                } catch (NumberFormatException unused) {
                }
            }
            String strGroup = matcher.group(2);
            if (strGroup.contains("LAUNCH FAILED") || strGroup.equals("Ruby exception")) {
                str2 = "Startup error · open diagnostics";
                z = true;
            } else if (strGroup.equals("first game frame presented")) {
                str2 = "Game is running on the top screen";
                z2 = true;
            } else if (!z2 && !z) {
                if (strGroup.contains("game validation")) {
                    str2 = "Checking game files";
                } else if (strGroup.contains("save preparation")) {
                    str2 = "Preparing saves and backup";
                } else if (strGroup.contains("configuration")) {
                    str2 = "Applying game settings";
                } else if (strGroup.contains("game adapters")) {
                    str2 = "Connecting game menus and features";
                } else if (strGroup.contains("filesystem cache") || strGroup.contains("path index")) {
                    str2 = "Indexing game resources";
                } else if (strGroup.contains("game script")) {
                    str2 = "Loading game scripts and data";
                } else if (strGroup.contains("Ruby") || strGroup.contains("ruby_")) {
                    str2 = "Starting the Ruby game engine";
                } else if (strGroup.contains("bindings")) {
                    str2 = "Connecting the game engine";
                } else if (strGroup.contains("OpenAL")) {
                    str2 = "Preparing game audio";
                } else if (strGroup.contains("OpenGL")) {
                    str2 = "Preparing game graphics";
                } else if (strGroup.contains("SDL") || strGroup.contains("dispatch game")) {
                    str2 = "Starting game display";
                }
            }
        }
        return new LaunchProgress(str2, z2 && !z, z, j2 >= 0 ? Math.max(0L, j - j2) : 0L);
    }
}
