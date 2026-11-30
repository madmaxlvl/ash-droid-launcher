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
import java.util.concurrent.atomic.AtomicBoolean;

/** Same view for every snapshot. Slow removable-media I/O never blocks Android's UI thread. */
final class FusionSceneSurface implements PfdRuntime.Receiver {
  interface NativeInput {
    void tap(String action);
  }

  private final File game;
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


  FusionSceneSurface(Activity a, Context c, NativeInput input) {
    this.input = input;
    activityContext = a;
    game = GameInstaller.gameDir(a);
    view = new DsMenuView(c);
    String slot = GameLibrary.active(a);
    view.edition(
        slot.equals("hoenn") ? "POKÉFUSIONDS · HOENN" : slot.equals("kanto") ? "POKÉFUSIONDS · KANTO" : "POKÉFUSIONDS");
    view.listener(
        new DsMenuView.Listener() {
          public void command(String op, String arg) {
            if (op.equals("runtime-speed")) {
              int current = PfdRuntime.speed();
              PfdRuntime.setSpeed(current == 100 ? 150 : current == 150 ? 200 : current == 200 ? 300 : 100);
              view.runtimeSettings(PfdRuntime.speed(), PfdRuntime.fit(), PfdRuntime.speedAvailable());
            } else if (op.equals("runtime-fit")) {
              PfdRuntime.setFit(1 - PfdRuntime.fit());
              view.runtimeSettings(PfdRuntime.speed(), PfdRuntime.fit(), PfdRuntime.speedAvailable());
            } else if (op.equals("input")) input.tap(arg);
            else send(op, arg);
          }

          public Bitmap icon(String id) {
            return cached(id);
          }
        });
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
    running = false;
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
