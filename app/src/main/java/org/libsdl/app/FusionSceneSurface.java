package org.libsdl.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.*;
import android.util.Base64;
import android.widget.LinearLayout;
import io.github.afsenovilla.ashdroid.launcher.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import io.github.afsenovilla.ashdroid.ui.BattlePrefs;
import io.github.afsenovilla.ashdroid.ui.UiMotion;
import io.github.afsenovilla.ashdroid.ui.TouchPrefs;
import java.util.concurrent.atomic.AtomicBoolean;

/** Same view for every snapshot. Slow removable-media I/O never blocks Android's UI thread. */
final class FusionSceneSurface implements PfdRuntime.Receiver {
  interface NativeInput {
    void tap(String action);
  }

  private final File game;
  private final Activity host;
  private final Context activityContext;
  private final DsMenuView view;
  private final NativeInput input;
  private final Handler ui = new Handler(Looper.getMainLooper());
  private final HandlerThread thread = new HandlerThread("pfd-scene-io");
  private Handler worker;
  private final String token = UUID.randomUUID().toString();
  private final Map<String, Bitmap> icons = new LinkedHashMap<>();
  private final Set<String> requested = new HashSet<>();
  private volatile boolean running, blocked, stalled;
  private final AtomicBoolean drawScheduled = new AtomicBoolean();
  private volatile DsMenuState state = DsMenuState.idle();
  private DsMenuState displayed = DsMenuState.idle();
  private volatile long heartbeat;
  private volatile long lastCommand;
  private boolean homeWanted;
  private long homeDeadline;
  private int homeSteps;
  private String homeContext="";
  private volatile String statsContext="";
  private final Runnable homeTask=()->advanceHome();


  FusionSceneSurface(Activity a, Context c, NativeInput input) {
    this.input = input;host=a;
    activityContext = a;
    game = GameInstaller.gameDir(a);
    view = new DsMenuView(c);
    String slot = GameLibrary.active(a);
    view.edition(
        slot.equals("hoenn") ? "POKÉFUSIONDS · HOENN" : slot.equals("kanto") ? "POKÉFUSIONDS · KANTO" : "POKÉFUSIONDS");
    view.opponentDetails(BattlePrefs.allowed(a));
    view.listener(
        new DsMenuView.Listener() {
          public void command(String op, String arg) {
            if(op.equals("home")){beginHome();return;}
            if(op.equals("stats-toggle")) {
              boolean enabled=!BattlePrefs.allowed(activityContext);
              BattlePrefs.set(activityContext,enabled);view.opponentDetails(enabled);
              syncStats(displayed,true);return;
            }
            homeWanted=false;ui.removeCallbacks(homeTask);
            if(op.startsWith("runtime-")){runtimeCommand(op);return;}
            if (op.equals("input")) input.tap(arg);
            else send(op, arg);
          }

          public Bitmap icon(String id) {
            return cached(id);
          }
        });
  }

  private void refreshTools(){
    android.media.AudioManager audio=(android.media.AudioManager)host.getSystemService(Context.AUDIO_SERVICE);
    view.runtimeSettings(PfdRuntime.speed(),PfdRuntime.fit(),PfdRuntime.speedAvailable());
    view.toolSettings(PfdRuntime.boost(),audio.getStreamVolume(android.media.AudioManager.STREAM_MUSIC),audio.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC),audio.isStreamMute(android.media.AudioManager.STREAM_MUSIC),(host.getWindow().getAttributes().flags&android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)!=0);
  }
  private void runtimeCommand(String op){
    android.media.AudioManager audio=(android.media.AudioManager)host.getSystemService(Context.AUDIO_SERVICE);
    try { switch(op){
      case "runtime-speed":PfdRuntime.toggleSpeed();break;
      case "runtime-boost":PfdRuntime.cycleBoost();break;
      case "runtime-fit":PfdRuntime.setFit(1-PfdRuntime.fit());break;
      case "runtime-motion":UiMotion.set(host,(UiMotion.read(host)+2)%3);break;
      case "runtime-sound":TouchPrefs.toggle(host,"sound");break;
      case "runtime-haptic":TouchPrefs.toggle(host,"haptic");break;
      case "runtime-volume-up":audio.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,android.media.AudioManager.ADJUST_RAISE,0);break;
      case "runtime-volume-down":audio.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,android.media.AudioManager.ADJUST_LOWER,0);break;
      case "runtime-mute":audio.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,android.media.AudioManager.ADJUST_TOGGLE_MUTE,0);break;
      case "runtime-awake":
        boolean keep=(host.getWindow().getAttributes().flags&android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)==0;
        host.getSharedPreferences("pfd-touch-feedback",0).edit().putBoolean("awake",keep).apply();
        if(keep)host.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);else host.getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);break;
      case "runtime-diagnostics":if(worker!=null)worker.post(()->{
        try{String report=StartupReport.current(host);ui.post(()->{((android.content.ClipboardManager)host.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("PokéFusionDS diagnostics",report));android.widget.Toast.makeText(host,"Diagnostic report copied",android.widget.Toast.LENGTH_SHORT).show();});}
        catch(IOException e){ui.post(()->android.widget.Toast.makeText(host,"No current report available",android.widget.Toast.LENGTH_SHORT).show());}
      });break;
      case "runtime-exit":host.finish();return;
      default:break;
    } } catch(SecurityException denied){android.widget.Toast.makeText(host,"Android blocked this audio setting",android.widget.Toast.LENGTH_SHORT).show();}
    refreshTools();
  }

  private final Runnable task =
      new Runnable() {
        public void run() {
          if (!running) return;
          tick();
          if (running) worker.postDelayed(this, 150);
        }
      };

  void start() {
    if (running) return;
    running = true;
    PfdRuntime.listen(token, this);
    thread.start();
    worker = new Handler(thread.getLooper());
    view.runtimeSettings(PfdRuntime.speed(), PfdRuntime.fit(), PfdRuntime.speedAvailable());
    worker.post(() -> {
      String report = FusionSceneBridge.status(activityContext);
      String detail = report.contains("Overworld / pause: installed")
          ? "Start or load your game\nBag and Options appear in the overworld\nBattle controls appear when choosing an action"
          : report;
      ui.post(() -> { if (running) view.diagnostics(detail); });
    });
    android.content.SharedPreferences touch=host.getSharedPreferences("pfd-touch-feedback",0);
    if(touch.contains("awake")){if(touch.getBoolean("awake",false))host.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);else host.getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}
    refreshTools();
    worker.post(task);
  }

  @Override public void snapshot(String packet) {
    if (!running) return;
    try {
      String[] fields = packet.split("\n", -1);
      if (fields.length > 0 && fields[fields.length - 1].isEmpty()) fields = java.util.Arrays.copyOf(fields, fields.length - 1);
      for (int i = 0; i < fields.length; i++)
        fields[i] = new String(Base64.decode(fields[i], Base64.DEFAULT), StandardCharsets.UTF_8);
      DsMenuState next = DsMenuState.parse(fields, token, System.currentTimeMillis());
      if (next == null) return;
      heartbeat = SystemClock.elapsedRealtime();
      boolean wasStalled = stalled;
      stalled = false;
      DsMenuState previous = state;
      state = next;
      syncStats(next,false);
      if (!previous.mode.equals(next.mode) && worker != null) {
        worker.post(() -> StartupReport.mark(activityContext, "PFD026 JNI scene " + next.mode));
      }
      if (!previous.same(next) || wasStalled) {
        blocked = false;
        scheduleDraw();
      }
    } catch (RuntimeException e) { android.util.Log.w("PokeFusionDS", "Invalid native scene message", e); }
  }

  private void scheduleDraw() {
    if (!drawScheduled.compareAndSet(false, true)) return;
    ui.post(() -> {
      drawScheduled.set(false);
      if (!running) return;
      displayed = state;
      view.busy(blocked);
      view.loading(stalled);
      view.update(displayed);
    });
  }

  void stop() {
    running = false;homeWanted=false;ui.removeCallbacks(homeTask);
    PfdRuntime.stop(this);
    blocked = false;
    stalled = false;
    if (worker != null) {
      worker.removeCallbacksAndMessages(null);
      thread.quitSafely();
    }
    displayed = DsMenuState.idle();
    view.update(displayed);
  }

  boolean render(LinearLayout root) {
    if (view.getParent() != root) {
      root.removeAllViews();
      root.setPadding(0, 0, 0, 0);
      root.addView(view, new LinearLayout.LayoutParams(-1, -1));
    }
    return true;
  }

  boolean controller(int key, int repeat) {
    homeWanted=false;ui.removeCallbacks(homeTask);
    return running && view.controller(key, repeat);
  }

  private void tick() {
    long now = SystemClock.elapsedRealtime();
    if (!state.mode.equals("idle") && now - heartbeat > 3000 && !stalled) {
      stalled = true;
      PfdRuntime.discardPending(token);
      scheduleDraw();
    }
    if (blocked && now - lastCommand > 500) {
      blocked = false;
      ui.post(() -> { if (running) view.busy(false); });
    }
  }

  private void syncStats(DsMenuState current,boolean force) {
    if(!running || current.context.isEmpty() || !MenuNavigation.battle(current.mode) || current.mode.equals("battle_wait"))return;
    if(force || !statsContext.equals(current.context)) {
      if(PfdRuntime.send(token,current.context,"opponent-stats",BattlePrefs.allowed(activityContext)?"1":"0"))statsContext=current.context;
    }
  }

  private void beginHome() {
    homeWanted=true;homeSteps=0;homeContext="";homeDeadline=SystemClock.elapsedRealtime()+2800;
    ui.removeCallbacks(homeTask);advanceHome();
  }
  private void advanceHome() {
    if(!running || !homeWanted)return;
    DsMenuState current=displayed;long now=SystemClock.elapsedRealtime();
    if(MenuNavigation.root(current)){homeWanted=false;return;}
    if(stalled || now>homeDeadline || homeSteps>=6){homeWanted=false;return;}
    if(!current.mode.equals("idle")&&!current.mode.equals("battle_wait")&&!MenuNavigation.canBack(current)){homeWanted=false;return;}
    if(!blocked&&now-lastCommand>=180&&MenuNavigation.canBack(current)&&!homeContext.equals(current.context)&&state.context.equals(current.context)) {
      if(PfdRuntime.send(token,current.context,"back","")) {
        homeContext=current.context;homeSteps++;lastCommand=now;blocked=true;view.busy(true);
      }
    }
    if(homeWanted)ui.postDelayed(homeTask,160);
  }

  private void send(String op, String arg) {
    DsMenuState current = displayed;
    if (!running || stalled || current.context.isEmpty() || !state.context.equals(current.context)) return;
    boolean typing = op.equals("char") || op.equals("delete");
    long now = SystemClock.elapsedRealtime();
    if (!typing && (blocked || now - lastCommand < 180)) return;
    if (!typing) {
      lastCommand = now;
      blocked = true;
      view.busy(true);
    }
    if (!PfdRuntime.send(token, current.context, op, arg)) {
      blocked = false;
      view.busy(false);
    }
  }

  private Bitmap cached(String id) {
    if (id == null || id.isEmpty()) return null;
    synchronized (icons) {
      if (icons.containsKey(id)) return icons.get(id);
      if (!running || worker == null || !requested.add(id)) return null;
    }
    worker.post(
        () -> {
          Bitmap bitmap = null;
          try {
            String path = id.matches("[A-Z]+") ? "Graphics/Icons/menuIcons/" + id + ".png" : id;
            File f = new File(path);
            if (!f.isAbsolute()) f = new File(game, path);
            if (!f.isFile() && !path.toLowerCase(Locale.ROOT).endsWith(".png"))
              f = new File(f.getPath() + ".png");
            if (f.getCanonicalPath().startsWith(game.getCanonicalPath() + File.separator)
                && f.isFile()
                && f.length() < 4 * 1024 * 1024) {
              BitmapFactory.Options bounds = new BitmapFactory.Options();
              bounds.inJustDecodeBounds = true;
              BitmapFactory.decodeFile(f.getPath(), bounds);
              if (bounds.outWidth > 0
                  && bounds.outHeight > 0
                  && bounds.outWidth <= 2048
                  && bounds.outHeight <= 2048) bitmap = BitmapFactory.decodeFile(f.getPath());
            }
          } catch (IOException ignored) {
          }
          synchronized (icons) {
            icons.put(id, bitmap);
            if (icons.size() > 96) {
              String first = icons.keySet().iterator().next();
              icons.remove(first);
              requested.remove(first);
            }
          }
          ui.post(
              () -> {
                if (running) view.invalidate();
              });
        });
    return null;
  }
}
