package org.libsdl.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import io.github.afsenovilla.ashdroid.launcher.GameLibrary;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.UUID;

/** JNI mailbox. Ruby enters only from its own VM thread; Android never enters Ruby. */
public final class PfdRuntime {
  interface Receiver { void snapshot(String packet); }
  private static final ArrayDeque<String[]> commands = new ArrayDeque<>();
  private static Receiver receiver;
  private static String session = "", context = "";
  private static SharedPreferences preferences;
  private static int speed = 100, fit, boost = 200;
  private static boolean nativeReady, speedAvailable;
  private PfdRuntime() {}

  private static native void nativeConfigure(int speedPercent, int fitMode);

  public static synchronized void begin(Context c) {
    preferences = c.getSharedPreferences("pfd-runtime-" + GameLibrary.active(c), 0);
    speedAvailable = !"1".equals(android.system.Os.getenv("PFD_SAFE_LAUNCH")) && io.github.afsenovilla.ashdroid.launcher.FusionSceneBridge.status(c).contains("Speed: installed");
    boost = validSpeed(preferences.getInt("boost",preferences.getInt("speed",200)));if(boost==100)boost=200;
    speed = speedAvailable ? validSpeed(preferences.getInt("speed", 100)) : 100;
    fit = preferences.getInt("fit", 0) == 1 ? 1 : 0;
    configure();
  }
  private static void configure() {
    try { nativeConfigure(speed, fit); nativeReady = true; }
    catch (UnsatisfiedLinkError e) { nativeReady = false; }
  }
  static int validSpeed(int value) { return value == 150 || value == 200 || value == 300 ? value : 100; }
  public static synchronized boolean speedAvailable() { return speedAvailable; }
  public static synchronized int speed() { return speed; }
  public static synchronized int boost(){return boost;}
  public static synchronized void toggleSpeed(){setSpeed(speed==100?boost:100);}
  public static synchronized void cycleBoost(){boost=boost==150?200:boost==200?300:150;if(preferences!=null)preferences.edit().putInt("boost",boost).apply();if(speed!=100)setSpeed(boost);}
  public static synchronized int fit() { return fit; }
  public static synchronized void setSpeed(int value) {
    if (!speedAvailable) return;
    speed = validSpeed(value);
    if (preferences != null) preferences.edit().putInt("speed", speed).apply();
    configure();
  }
  public static synchronized void setFit(int value) {
    fit = value == 1 ? 1 : 0;
    if (preferences != null) preferences.edit().putInt("fit", fit).apply();
    configure();
  }
  static synchronized void listen(String token, Receiver next) {
    receiver = next; session = token; context = ""; commands.clear();
  }
  static synchronized void stop(Receiver old) {
    if (receiver != old) return;
    receiver = null; session = context = ""; commands.clear();
  }
  static synchronized void discardPending(String token) {
    if (session.equals(token)) commands.clear();
  }
  /** Called by JNI. A blank session keeps the original game UI usable. */
  public static synchronized String session() { return nativeReady && receiver != null ? session : ""; }
  public static synchronized boolean publish(String packet) {
    if (receiver == null || packet == null || packet.length() > 65536) return false;
    String[] values = packet.split("\n", 6);
    if (values.length < 5) return false;
    try {
      String token = decode(values[0]), next = decode(values[3]);
      if (!token.equals(session) || !next.matches("[0-9]+-[0-9]+")) return false;
      context = next;
      receiver.snapshot(packet);
      return true;
    } catch (RuntimeException e) { return false; }
  }
  static synchronized boolean send(String token, String ctx, String op, String arg) {
    if (receiver == null || !session.equals(token) || !context.equals(ctx) || commands.size() >= 32) return false;
    if (op.length() > 32 || arg.length() > 1024) return false;
    commands.add(new String[] {ctx, op, arg});
    return true;
  }
  /** Stale scene commands are consumed and discarded, never replayed later. */
  public static synchronized String take(String ctx) {
    StringBuilder out = new StringBuilder();
    while (!commands.isEmpty()) {
      String[] command = commands.remove();
      if (!command[0].equals(ctx) || !context.equals(ctx)) continue;
      out.append(encode(command[1])).append('\n').append(encode(command[2])).append('\n');
    }
    return out.toString();
  }
  private static String encode(String s) { return Base64.encodeToString(s.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP); }
  private static String decode(String s) { return new String(Base64.decode(s, Base64.DEFAULT), StandardCharsets.UTF_8); }
}
