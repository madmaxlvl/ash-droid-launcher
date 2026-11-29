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

/** Same view for every snapshot. Slow removable-media I/O never blocks Android's UI thread. */
final class FusionSceneSurface {
  interface NativeInput {
    void tap(String action);
  }

  private final File game, dir;
  private final DsMenuView view;
  private final NativeInput input;
  private final Handler ui = new Handler(Looper.getMainLooper());
  private final HandlerThread thread = new HandlerThread("pfd-scene-io");
  private Handler worker;
  private final String token = UUID.randomUUID().toString();
  private final Map<String, Bitmap> icons = new LinkedHashMap<>();
  private final Set<String> requested = new HashSet<>();
  private volatile boolean running, blocked;
  private volatile DsMenuState state = DsMenuState.idle();
  private long heartbeat;
  private volatile long lastCommand;
  private int sequence;

  FusionSceneSurface(Activity a, Context c, NativeInput input) {
    this.input = input;
    game = GameInstaller.gameDir(a);
    dir = new File(game, ".pfd-ui");
    view = new DsMenuView(c);
    String slot = GameLibrary.active(a);
    view.edition(
        slot.equals("hoenn") ? "HOENN LINK" : slot.equals("kanto") ? "KANTO LINK" : "POKÉFUSIONDS");
    view.listener(
        new DsMenuView.Listener() {
          public void command(String op, String arg) {
            if (op.equals("input")) input.tap(arg);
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
    thread.start();
    worker = new Handler(thread.getLooper());
    worker.post(
        () -> {
          if (!dir.isDirectory() && !dir.mkdirs()) {
            android.util.Log.w("PokeFusionDS", "Touch bridge folder unavailable");
            return;
          }
          File[] files = dir.listFiles();
          if (files != null)
            for (File f : files)
              if (f.getName().endsWith(".cmd") || f.getName().endsWith(".tmp")) f.delete();
          worker.post(task);
        });
  }

  void stop() {
    running = false;
    blocked = false;
    if (worker != null) {
      worker.removeCallbacksAndMessages(null);
      worker.post(
          () -> {
            try {
              File f = new File(dir, "ready");
              if (read(f, 128).trim().equals(token)) f.delete();
            } catch (IOException ignored) {
            }
          });
      thread.quitSafely();
    }
    view.update(DsMenuState.idle());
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

  private static String read(File f, int limit) throws IOException {
    try (InputStream in = new FileInputStream(f);
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      byte[] b = new byte[4096];
      int n;
      while ((n = in.read(b)) != -1) {
        if (out.size() + n > limit) throw new IOException("Scene message exceeds limit");
        out.write(b, 0, n);
      }
      return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
  }

  private static void atomic(File f, String text) throws IOException {
    File tmp = new File(f.getPath() + ".tmp");
    try (FileOutputStream out = new FileOutputStream(tmp)) {
      out.write(text.getBytes(StandardCharsets.UTF_8));
    }
    if (!tmp.renameTo(f)) {
      tmp.delete();
      throw new IOException("Cannot write game bridge");
    }
  }

  private void tick() {
    try {
      long now = System.currentTimeMillis();
      if (now - heartbeat >= 600) {
        atomic(new File(dir, "ready"), token);
        heartbeat = now;
      }
      String[] fields = read(new File(dir, "state"), 65536).split("\n");
      for (int i = 0; i < fields.length; i++)
        fields[i] = new String(Base64.decode(fields[i], Base64.DEFAULT), StandardCharsets.UTF_8);
      DsMenuState next = DsMenuState.parse(fields, token, now);
      if (next == null) next = DsMenuState.idle();
      if (!state.same(next)) {
        state = next;
        blocked = false;
        DsMenuState update = next;
        ui.post(
            () -> {
              if (running) {
                view.busy(false);
                view.update(update);
              }
            });
      }
      if (blocked && SystemClock.elapsedRealtime() - lastCommand > 1200) {
        blocked = false;
        ui.post(() -> view.busy(false));
      }
    } catch (Exception e) {
      if (!state.mode.equals("idle")) {
        state = DsMenuState.idle();
        ui.post(
            () -> {
              if (running) view.update(DsMenuState.idle());
            });
      }
    }
  }

  private void send(String op, String arg) {
    DsMenuState current = state;
    if (!running || current.context.isEmpty()) return;
    boolean typing = op.equals("char") || op.equals("delete");
    long now = SystemClock.elapsedRealtime();
    if (!typing && (blocked || now - lastCommand < 180)) return;
    if (!typing) {
      lastCommand = now;
      blocked = true;
      view.busy(true);
    }
    worker.post(
        () -> {
          if (!running || !state.context.equals(current.context)) return;
          try {
            StringBuilder data = new StringBuilder();
            for (String field : new String[] {token, current.context, op, arg})
              data.append(
                      Base64.encodeToString(field.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP))
                  .append('\n');
            atomic(
                new File(
                    dir,
                    String.format(Locale.ROOT, "%020d-%06d.cmd", System.nanoTime(), sequence++)),
                data.toString());
          } catch (IOException e) {
            blocked = false;
            ui.post(() -> view.busy(false));
            android.util.Log.w("PokeFusionDS", "Touch command unavailable", e);
          }
        });
  }

  private Bitmap cached(String id) {
    if (id == null || id.isEmpty()) return null;
    synchronized (icons) {
      if (icons.containsKey(id)) return icons.get(id);
      if (!running || !requested.add(id)) return null;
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
