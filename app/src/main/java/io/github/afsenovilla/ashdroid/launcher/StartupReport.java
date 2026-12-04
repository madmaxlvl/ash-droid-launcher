package io.github.afsenovilla.ashdroid.launcher;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Environment;
import android.os.SystemClock;
import android.system.Os;
import android.util.Log;
import android.view.Display;
import io.github.afsenovilla.ashdroid.BuildConfig;
import java.io.File;
import java.io.RandomAccessFile;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** App-private startup journals shared with the separate game process. */
public final class StartupReport {
    private StartupReport() {}

    private static File file(Context c, boolean previous) {
        return new File(c.getFilesDir(), previous ? "pfd-startup-previous.txt" : "pfd-startup-current.txt");
    }

    /** Begin before touching removable storage, so preparation failures have a report too. */
    public static String prepare(Context c, boolean safe) throws IOException {
        String token = java.util.UUID.randomUUID().toString();
        File current = file(c, false);
        if (current.exists() && !current.renameTo(file(c, true))) throw new IOException("Cannot rotate startup report");
        Util.writeText(current, "PokéFusionDS " + BuildConfig.VERSION_NAME + "  " + BuildConfig.BUILD_COMMIT
            + "\nStarted UTC millis " + System.currentTimeMillis() + "\nAttempt " + token
            + "\nSafe launch " + safe + "\n");
        mark(c, "launch preparation begin");
        return token;
    }

    public static void failure(Context c, String stage, Throwable error) {
        java.io.StringWriter trace = new java.io.StringWriter();
        error.printStackTrace(new java.io.PrintWriter(trace));
        String detail = trace.toString();
        mark(c, "LAUNCH FAILED " + stage + "\n" + detail.substring(0, Math.min(12000, detail.length())));
    }

    public static void captureJavaCrashes(Context c) {
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            failure(c, "Java thread " + thread.getName(), error);
            if (previous != null) previous.uncaughtException(thread, error);
            else { android.os.Process.killProcess(android.os.Process.myPid()); System.exit(10); }
        });
    }

    public static void begin(Context c, File game, String attempt) {
        try {
            File current = file(c, false);
            String preparation = current.isFile() ? Util.readText(current) : "";
            if (attempt == null || !preparation.contains("\nAttempt " + attempt + "\n")) {
                prepare(c, false);
                preparation = Util.readText(current);
            }
            Os.setenv("PFD_SESSION_LOG", current.getPath(), true);
            mark(c, "Android game process begin");
            try {
                File indexDir = new File(c.getCacheDir(), "game-path-index");
                if (!indexDir.isDirectory() && !indexDir.mkdirs()) throw new IOException("Cannot create resource index cache");
                Os.setenv("PFD_PATH_CACHE", new File(indexDir, GameLibrary.active(c) + ".index").getPath(), true);
            } catch (Exception cacheFailure) {
                Os.unsetenv("PFD_PATH_CACHE");
                Log.w("PokeFusionDS", "Resource index cache unavailable; using live scan", cacheFailure);
            }
            ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
            ((ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(memory);
            StringBuilder report = new StringBuilder();
            report.append(preparation).append("\nPID ").append(android.os.Process.myPid())
                .append("\nDevice ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append("\nAndroid ").append(Build.VERSION.RELEASE).append(" / ").append(Build.SUPPORTED_ABIS[0])
                .append("\nAvailable memory MiB ").append(memory.availMem >> 20)
                .append("\nGame ").append(GameLibrary.active(c)).append(" / ").append(GameInstaller.gameTitle(c))
                .append("\nPath ").append(game.getAbsolutePath())
                .append("\nSave path ").append(GameInstaller.saveDir(c).getAbsolutePath())
                .append("\nUnassigned legacy saves ").append(GameInstaller.hasUnassignedSaves(c))
                .append("\nAccess read=").append(game.canRead()).append(" write=").append(game.canWrite())
                .append(" all-files=").append(Build.VERSION.SDK_INT >= 30 && Environment.isExternalStorageManager())
                .append("\nDS mode ").append(FusionSceneBridge.enabled(c) ? "on" : "off")
                .append("\n").append(FusionSceneBridge.status(c));
            for (GameLibrary.Game profile : GameLibrary.Game.values()) {
                if (profile.id.equals(GameLibrary.active(c))) report.append("\nRevision ").append(GameLibrary.revision(c, profile));
            }
            for (Display display : ((DisplayManager)c.getSystemService(Context.DISPLAY_SERVICE)).getDisplays()) {
                Display.Mode mode = display.getMode();
                report.append("\nDisplay ").append(display.getDisplayId()).append(' ').append(mode.getPhysicalWidth())
                    .append('x').append(mode.getPhysicalHeight()).append(" @ ").append(mode.getRefreshRate());
            }
            report.append('\n').append(SystemClock.elapsedRealtime()).append(" PFD024: Android game process begin\n");
            Util.writeText(current, report.toString());
            Os.setenv("PFD_SESSION_LOG", current.getPath(), true);
        } catch (Exception failure) {
            Log.w("PokeFusionDS", "Startup journal unavailable", failure);
            failure(c, "startup metadata", failure);
        }
    }

    public static void mark(Context c, String stage) {
        try (FileOutputStream out = new FileOutputStream(file(c, false), true)) {
            out.write((SystemClock.elapsedRealtime() + " PFD024: " + stage + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) { Log.w("PokeFusionDS", "Startup marker unavailable", e); }
    }

    public static String current(Context c) throws IOException { return read(c,false); }
    static String read(Context c, boolean previous) throws IOException {
        File session = file(c, previous);
        if (!session.isFile()) return "No recorded game launch.";
        String report = Util.readText(session);
        if (Build.VERSION.SDK_INT >= 30) try {
            ActivityManager am = (ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE);
            for (ApplicationExitInfo exit : am.getHistoricalProcessExitReasons(c.getPackageName(), 0, 16)) {
                if (report.contains("\nPID " + exit.getPid() + "\n") && exit.getTimestamp() >= started(report)
                        && (c.getPackageName()+":game").equals(exit.getProcessName())) {
                    report += "\nAndroid exit reason " + exit.getReason() + ", status " + exit.getStatus()
                        + (exit.getReason()==ApplicationExitInfo.REASON_CRASH_NATIVE ? " (native crash)" : "");
                    if (exit.getDescription() != null) report += "\n" + exit.getDescription();
                    if (exit.getReason()==ApplicationExitInfo.REASON_CRASH_NATIVE || exit.getReason()==ApplicationExitInfo.REASON_CRASH) {
                        try (java.io.InputStream trace = exit.getTraceInputStream()) {
                            if (trace != null) {
                                report += "\n" + NativeCrashTrace.read(trace);
                            }
                        } catch (IOException unavailable) { report += "\nNative trace unavailable: " + unavailable.getMessage(); }
                    }
                    break;
                }
            }
        } catch (RuntimeException unavailable) { report += "\nAndroid exit history unavailable: " + unavailable.getClass().getSimpleName(); }
        java.util.regex.Matcher stamps = java.util.regex.Pattern.compile("(?m)^(\\d+) PFD024: (.+)$").matcher(report);
        long start = -1;
        while (stamps.find()) {
            long time = Long.parseLong(stamps.group(1));
            if (start < 0) start = time;
            if (stamps.group(2).equals("first game frame presented")) {
                report += "\nStartup to first game frame " + (time-start) + " ms";
                break;
            }
        }
        return report.replaceAll("(?i)(https?://[^\\s?#]+)[?#]\\S+", "$1");
    }

    private static long started(String report) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?m)^Started UTC millis (\\d+)$").matcher(report);
        return m.find() ? Long.parseLong(m.group(1)) : Long.MAX_VALUE;
    }

    static void clearPrevious(Context c) throws IOException {
        File previous = file(c, true);
        if (previous.exists() && !previous.delete()) throw new IOException("Cannot clear previous report");
    }

    public static LaunchProgress progress(Context context) {
        try {
            RandomAccessFile randomAccessFile = new RandomAccessFile(file(context, false), "r");
            try {
                int iMin = (int) Math.min(16384L, randomAccessFile.length());
                byte[] bArr = new byte[iMin];
                randomAccessFile.seek(randomAccessFile.length() - ((long) iMin));
                randomAccessFile.readFully(bArr);
                LaunchProgress launchProgress = LaunchProgress.parse(new String(bArr, StandardCharsets.UTF_8), SystemClock.elapsedRealtime());
                randomAccessFile.close();
                return launchProgress;
            } catch (Throwable th) {
                try {
                    randomAccessFile.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException unused) {
            return LaunchProgress.parse("", SystemClock.elapsedRealtime());
        }
    }
}
