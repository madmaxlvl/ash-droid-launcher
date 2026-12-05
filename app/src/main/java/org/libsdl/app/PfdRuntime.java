package org.libsdl.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.system.Os;
import android.util.Base64;
import io.github.afsenovilla.ashdroid.launcher.FusionSceneBridge;
import io.github.afsenovilla.ashdroid.launcher.GameLibrary;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Arrays;

public final class PfdRuntime {
    private static int fit;
    private static boolean nativeReady;
    private static SharedPreferences preferences;
    private static Receiver receiver;
    private static boolean speedAvailable;
    private static final ArrayDeque<String[]> commands = new ArrayDeque<>();
    private static String session = "";
    private static String context = "";
    private static int speed = 100;
    private static int boost = 200;

    interface Receiver {
        default void notice(String str) {
        }

        default void saveExit(String str, String str2) {
        }

        void snapshot(String str);
    }

    private static native void nativeConfigure(int i, int i2);

    static int validSpeed(int i) {
        if (i == 150 || i == 200 || i == 300) {
            return i;
        }
        return 100;
    }

    private PfdRuntime() {
    }

    public static synchronized void begin(Context context2) {
        preferences = context2.getSharedPreferences("pfd-runtime-" + GameLibrary.active(context2), 0);
        speedAvailable = !"1".equals(Os.getenv("PFD_SAFE_LAUNCH")) && FusionSceneBridge.status(context2).contains("Speed: installed");
        SharedPreferences sharedPreferences = preferences;
        int iValidSpeed = validSpeed(sharedPreferences.getInt("boost", sharedPreferences.getInt("speed", 200)));
        boost = iValidSpeed;
        if (iValidSpeed == 100) {
            boost = 200;
        }
        speed = speedAvailable ? validSpeed(preferences.getInt("speed", 100)) : 100;
        fit = preferences.getInt("fit", 0) == 1 ? 1 : 0;
        configure();
    }

    private static void configure() {
        try {
            nativeConfigure(speed, fit);
            nativeReady = true;
        } catch (UnsatisfiedLinkError unused) {
            nativeReady = false;
        }
    }

    public static synchronized boolean speedAvailable() {
        return speedAvailable;
    }

    public static synchronized int speed() {
        return speed;
    }

    public static synchronized int boost() {
        return boost;
    }

    public static synchronized void toggleSpeed() {
        setSpeed(speed == 100 ? boost : 100);
    }

    public static synchronized void cycleBoost() {
        int i = boost;
        int i2 = 200;
        if (i != 150) {
            i2 = i == 200 ? 300 : 150;
        }
        boost = i2;
        SharedPreferences sharedPreferences = preferences;
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt("boost", boost).apply();
        }
        if (speed != 100) {
            setSpeed(boost);
        }
    }

    public static synchronized int fit() {
        return fit;
    }

    public static synchronized void setSpeed(int i) {
        if (speedAvailable) {
            speed = validSpeed(i);
            SharedPreferences sharedPreferences = preferences;
            if (sharedPreferences != null) {
                sharedPreferences.edit().putInt("speed", speed).apply();
            }
            configure();
        }
    }

    public static synchronized void setFit(int i) {
        fit = i != 1 ? 0 : 1;
        SharedPreferences sharedPreferences = preferences;
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt("fit", fit).apply();
        }
        configure();
    }

    static synchronized void listen(String str, Receiver receiver2) {
        receiver = receiver2;
        session = str;
        context = "";
        commands.clear();
    }

    static synchronized void stop(Receiver receiver2) {
        if (receiver != receiver2) {
            return;
        }
        receiver = null;
        context = "";
        session = "";
        commands.clear();
    }

    static synchronized void discardPending(String str) {
        if (session.equals(str)) {
            commands.clear();
        }
    }

    public static synchronized String session() {
        return (!nativeReady || receiver == null) ? "" : session;
    }

    public static synchronized boolean publish(String str) {
        if (receiver == null || str == null || str.length() > 65536) {
            return false;
        }
        String[] strArrSplit = str.split("\n", 6);
        if (strArrSplit.length < 5) {
            return false;
        }
        try {
            String strDecode = decode(strArrSplit[0]);
            String strDecode2 = decode(strArrSplit[3]);
            if (!strDecode.equals(session) || !strDecode2.matches("[0-9]+-[0-9]+")) {
                return false;
            }
            if (decode(strArrSplit[2]).equals("notice")) {
                if (!strDecode2.equals("0-0") || !decode(strArrSplit[1]).equals("2") || strArrSplit.length < 6) {
                    return false;
                }
                String strDecode3 = decode(strArrSplit[5].trim());
                if (strDecode3.length() > 1000) {
                    return false;
                }
                receiver.notice(strDecode3);
                return true;
            }
            if (decode(strArrSplit[2]).equals("save-exit-result")) {
                if (!strDecode2.equals("0-0") || !decode(strArrSplit[1]).equals("2") || strArrSplit.length < 6) {
                    return false;
                }
                String[] strArrSplit2 = strArrSplit[5].trim().split("\\n", -1);
                if (strArrSplit2.length != 2) {
                    return false;
                }
                String strDecode4 = decode(strArrSplit2[0]);
                String strDecode5 = decode(strArrSplit2[1]);
                if (!strDecode4.matches("[0-9a-f-]{36}") || !Arrays.asList("saved", "title", "not-saved", "failed").contains(strDecode5)) {
                    return false;
                }
                receiver.saveExit(strDecode4, strDecode5);
                return true;
            }
            context = strDecode2;
            receiver.snapshot(str);
            return true;
        } catch (RuntimeException unused) {
            return false;
        }
    }

    static synchronized boolean send(String str, String str2, String str3, String str4) {
        if (receiver != null && session.equals(str) && context.equals(str2)) {
            ArrayDeque<String[]> arrayDeque = commands;
            if (arrayDeque.size() < 32) {
                if (str3.length() > 32 || str4.length() > 1024) {
                    return false;
                }
                arrayDeque.add(new String[]{str2, str3, str4});
                return true;
            }
        }
        return false;
    }

    public static synchronized String take(String currentContext) {
        StringBuilder result=new StringBuilder();
        while(!commands.isEmpty()){
            String[] action=commands.remove();
            if(action[0].equals(currentContext)&&context.equals(currentContext))result.append(encode(action[1])).append('\n').append(encode(action[2])).append('\n');
        }
        return result.toString();
    }

    private static String encode(String str) {
        return Base64.encodeToString(str.getBytes(StandardCharsets.UTF_8), 2);
    }

    private static String decode(String str) {
        return new String(Base64.decode(str, 0), StandardCharsets.UTF_8);
    }
}
