package org.libsdl.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.Toast;
import io.github.afsenovilla.ashdroid.launcher.FusionSceneBridge;
import io.github.afsenovilla.ashdroid.launcher.GameInstaller;
import io.github.afsenovilla.ashdroid.launcher.GameLibrary;
import io.github.afsenovilla.ashdroid.launcher.LaunchProgress;
import io.github.afsenovilla.ashdroid.launcher.StartupReport;
import io.github.afsenovilla.ashdroid.ui.TouchPrefs;
import io.github.afsenovilla.ashdroid.ui.UiMotion;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

final class FusionSceneSurface implements PfdRuntime.Receiver {
    private final Context activityContext;
    private volatile boolean blocked;
    private final File game;
    private volatile long heartbeat;
    private long homeDeadline;
    private int homeSteps;
    private boolean homeWanted;
    private final Activity host;
    private final NativeInput input;
    private volatile boolean interactive;
    private volatile long lastCommand;
    private long lastProgressRead;
    private volatile boolean running;
    private volatile boolean stalled;
    private long startedAt;
    private final DsMenuView view;
    private Handler worker;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final HandlerThread thread = new HandlerThread("pfd-scene-io");
    private final String token = UUID.randomUUID().toString();
    private final Map<String, Bitmap> icons = new LinkedHashMap();
    private final Set<String> requested = new HashSet();
    private final AtomicBoolean drawScheduled = new AtomicBoolean();
    private volatile DsMenuState state = DsMenuState.idle();
    private DsMenuState displayed = DsMenuState.idle();
    private String saveExitNonce = "";
    private String homeContext = "";
    private volatile String statsContext = "";
    private final Runnable homeTask = new Runnable() {
        @Override
        public final void run() {
            FusionSceneSurface.this.advanceHome();
        }
    };
    private final Runnable task = new Runnable() {
        @Override
        public void run() {
            if (FusionSceneSurface.this.running) {
                FusionSceneSurface.this.tick();
                if (FusionSceneSurface.this.running) {
                    FusionSceneSurface.this.worker.postDelayed(this, 150L);
                }
            }
        }
    };
    private final Runnable idleDraw = new Runnable() {
        @Override
        public final void run() {
            FusionSceneSurface.this.m144lambda$new$0$orglibsdlappFusionSceneSurface();
        }
    };

    interface NativeInput {
        void tap(String str);
    }

    FusionSceneSurface(Activity activity, Context context, final NativeInput nativeInput) {
        this.input = nativeInput;
        this.host = activity;
        this.activityContext = activity;
        this.game = GameInstaller.gameDir(activity);
        DsMenuView dsMenuView = new DsMenuView(context);
        this.view = dsMenuView;
        String strActive = GameLibrary.active(activity);
        dsMenuView.edition(strActive.equals("hoenn") ? "POKÉFUSIONDS · HOENN" : strActive.equals("kanto") ? "POKÉFUSIONDS · KANTO" : "POKÉFUSIONDS");
        dsMenuView.opponentDetails(true);
        dsMenuView.listener(new DsMenuView.Listener() {
            @Override
            public void command(String str, String str2) {
                if (str.equals("runtime-save-title") || str.equals("runtime-return-title")) {
                    FusionSceneSurface.this.beginTitleReturn(str.equals("runtime-save-title"));
                    return;
                }
                if (str.equals("runtime-save-exit")) {
                    FusionSceneSurface.this.beginSaveExit();
                    return;
                }
                if (!str.equals("home")) {
                    FusionSceneSurface.this.homeWanted = false;
                    FusionSceneSurface.this.ui.removeCallbacks(FusionSceneSurface.this.homeTask);
                    if (str.startsWith("runtime-")) {
                        FusionSceneSurface.this.runtimeCommand(str);
                        return;
                    } else if (str.equals("input")) {
                        nativeInput.tap(str2);
                        return;
                    } else {
                        FusionSceneSurface.this.send(str, str2);
                        return;
                    }
                }
                FusionSceneSurface.this.beginHome();
            }

            @Override
            public Bitmap icon(String str) {
                return FusionSceneSurface.this.cached(str);
            }
        });
    }

    public void beginSaveExit() {
        DsMenuState dsMenuState = this.displayed;
        if (dsMenuState.mode.equals("field") && Arrays.stream(dsMenuState.fields).anyMatch(new Predicate() {
            @Override
            public final boolean test(Object obj) {
                return ((String) obj).startsWith("SAVE_EXIT|");
            }
        }) && this.running && !this.stalled && !this.blocked && this.state.context.equals(dsMenuState.context)) {
            String string = UUID.randomUUID().toString();
            if (PfdRuntime.send(this.token, dsMenuState.context, "save-exit", string)) {
                this.saveExitNonce = string;
                this.lastCommand = SystemClock.elapsedRealtime();
                this.blocked = true;
                this.view.busy(true);
            }
        }
    }

    void beginTitleReturn(boolean save) {
        DsMenuState displayed=this.displayed;
        if (!running || stalled || blocked || !displayed.mode.equals("field") || !state.context.equals(displayed.context)) return;
        boolean title=Arrays.stream(displayed.fields).anyMatch(value->value.startsWith("RETURN_TITLE|"));
        boolean canSave=Arrays.stream(displayed.fields).anyMatch(value->value.startsWith("SAVE_EXIT|"));
        if (!title || (save&&!canSave)) return;
        String nonce=UUID.randomUUID().toString();
        if(PfdRuntime.send(token,displayed.context,save?"save-title":"return-title",nonce)) {
            saveExitNonce=nonce;lastCommand=SystemClock.elapsedRealtime();blocked=true;view.busy(true);
        }
    }

    @Override
    public void saveExit(final String str, final String str2) {
        this.ui.post(new Runnable() {
            @Override
            public final void run() {
                FusionSceneSurface.this.handleSaveResult(str, str2);
            }
        });
    }

    void handleSaveResult(String str, String str2) {
        if (this.running && !this.saveExitNonce.isEmpty() && this.saveExitNonce.equals(str)) {
            this.saveExitNonce = "";
            this.blocked = false;
            this.view.busy(false);
            if (str2.equals("saved")) {
                this.host.finish();
            } else if (str2.equals("title")) {
                // The game switches to its own title scene. Keep the Android runtime open.
            } else {
                Toast.makeText(this.host, str2.equals("failed") ? "Save failed. The game remains open." : "Save not completed. The game remains open.", 1).show();
            }
        }
    }

    private void refreshTools() {
        AudioManager audioManager = (AudioManager) this.host.getSystemService("audio");
        this.view.runtimeSettings(PfdRuntime.speed(), PfdRuntime.fit(), PfdRuntime.speedAvailable());
        this.view.toolSettings(PfdRuntime.boost(), audioManager.getStreamVolume(3), audioManager.getStreamMaxVolume(3), audioManager.isStreamMute(3), (this.host.getWindow().getAttributes().flags & 128) != 0);
    }


    public void runtimeCommand(String str) {
        AudioManager audioManager = (AudioManager) this.host.getSystemService("audio");
        try {
            switch (str) {
                case "runtime-speed":
                    PfdRuntime.toggleSpeed();
                    break;
                case "runtime-boost":
                    PfdRuntime.cycleBoost();
                    break;
                case "runtime-fit":
                    PfdRuntime.setFit(1 - PfdRuntime.fit());
                    break;
                case "runtime-motion":
                    Activity activity = this.host;
                    UiMotion.set(activity, (UiMotion.read(activity) + 2) % 3);
                    break;
                case "runtime-sound":
                    TouchPrefs.toggle(this.host, "sound");
                    break;
                case "runtime-haptic":
                    TouchPrefs.toggle(this.host, "haptic");
                    break;
                case "runtime-volume-up":
                    audioManager.adjustStreamVolume(3, 1, 0);
                    break;
                case "runtime-volume-down":
                    audioManager.adjustStreamVolume(3, -1, 0);
                    break;
                case "runtime-mute":
                    audioManager.adjustStreamVolume(3, 101, 0);
                    break;
                case "runtime-awake":
                    boolean z = (this.host.getWindow().getAttributes().flags & 128) == 0;
                    this.host.getSharedPreferences("pfd-touch-feedback", 0).edit().putBoolean("awake", z).apply();
                    if(!z)this.host.getWindow().clearFlags(128);
                    else this.host.getWindow().addFlags(128);
                    break;
                case "runtime-diagnostics":
                    Handler handler = this.worker;
                    if (handler != null) {
                        handler.post(new Runnable() {
                            @Override
                            public final void run() {
                                FusionSceneSurface.this.copyDiagnostics();
                            }
                        });
                        break;
                    }
                    break;
                case "runtime-exit":
                    this.saveExitNonce = "";
                    this.host.finish();
                    return;
            }
        } catch (SecurityException unused) {
            Toast.makeText(this.host, "Android blocked this audio setting", 0).show();
        }
        refreshTools();
    }

    void copyReport(String str) {
        ((ClipboardManager) this.host.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("PokéFusionDS diagnostics", str));
        Toast.makeText(this.host, "Diagnostic report copied", 0).show();
    }

    void copyDiagnostics() {
        try {
            final String strCurrent = StartupReport.current(this.host);
            this.ui.post(new Runnable() {
                @Override
                public final void run() {
                    FusionSceneSurface.this.copyReport(strCurrent);
                }
            });
        } catch (IOException unused) {
            this.ui.post(new Runnable() {
                @Override
                public final void run() {
                    FusionSceneSurface.this.showNoReport();
                }
            });
        }
    }

    void showNoReport() {
        Toast.makeText(this.host, "No current report available", 0).show();
    }

    void start() {
        if (this.running) {
            return;
        }
        this.running = true;
        this.startedAt = SystemClock.elapsedRealtime();
        this.view.loadingState("Starting game runtime", 0L, true);
        PfdRuntime.listen(this.token, this);
        this.thread.start();
        this.worker = new Handler(this.thread.getLooper());
        this.view.runtimeSettings(PfdRuntime.speed(), PfdRuntime.fit(), PfdRuntime.speedAvailable());
        this.worker.post(new Runnable() {
            @Override
            public final void run() {
                FusionSceneSurface.this.readAdapterStatus();
            }
        });
        SharedPreferences sharedPreferences = this.host.getSharedPreferences("pfd-touch-feedback", 0);
        if (sharedPreferences.contains("awake")) {
            if (sharedPreferences.getBoolean("awake", false)) {
                this.host.getWindow().addFlags(128);
            } else {
                this.host.getWindow().clearFlags(128);
            }
        }
        refreshTools();
        this.worker.post(this.task);
    }

    void readAdapterStatus() {
        String status=FusionSceneBridge.status(this.activityContext);
        final String strStatus=status.contains("Overworld / pause: installed")?"Start or load your game\nBag and Game Options appear in the overworld\nBattle controls appear when choosing an action":status;
        this.ui.post(new Runnable() {
            @Override
            public final void run() {
                FusionSceneSurface.this.showAdapterStatus(strStatus);
            }
        });
    }

    void showAdapterStatus(String str) {
        if (this.running) {
            this.view.diagnostics(str);
        }
    }

    void showNotice(String str) {
        if (this.running) {
            Toast.makeText(this.host, str, 1).show();
        }
    }

    @Override
    public void notice(final String str) {
        this.ui.post(new Runnable() {
            @Override
            public final void run() {
                FusionSceneSurface.this.showNotice(str);
            }
        });
    }

    @Override
    public void snapshot(String str) {
        Handler handler;
        if (this.running) {
            try {
                String[] strArrSplit = str.split("\n", -1);
                if (strArrSplit.length > 0 && strArrSplit[strArrSplit.length - 1].isEmpty()) {
                    strArrSplit = (String[]) Arrays.copyOf(strArrSplit, strArrSplit.length - 1);
                }
                for (int i = 0; i < strArrSplit.length; i++) {
                    strArrSplit[i] = new String(Base64.decode(strArrSplit[i], 0), StandardCharsets.UTF_8);
                }
                final DsMenuState dsMenuState = DsMenuState.parse(strArrSplit, this.token, System.currentTimeMillis());
                if (dsMenuState == null) {
                    return;
                }
                this.heartbeat = SystemClock.elapsedRealtime();
                if (!dsMenuState.mode.equals("idle")) {
                    this.interactive = true;
                }
                boolean z = this.stalled;
                this.stalled = false;
                DsMenuState dsMenuState2 = this.state;
                this.state = dsMenuState;
                syncStats(dsMenuState, false);
                if (!dsMenuState2.mode.equals(dsMenuState.mode) && (handler = this.worker) != null) {
                    handler.post(new Runnable() {
                        @Override
                        public final void run() {
                            FusionSceneSurface.this.logScene(dsMenuState);
                        }
                    });
                }
                if (!dsMenuState2.same(dsMenuState) || z) {
                    this.blocked = false;
                    scheduleDraw();
                }
            } catch (RuntimeException e) {
                Log.w("PokeFusionDS", "Invalid native scene message", e);
            }
        }
    }

    void logScene(DsMenuState dsMenuState) {
        StartupReport.mark(this.activityContext, "PFD026 JNI scene " + dsMenuState.mode);
    }

    private void scheduleDraw() {
        if (this.drawScheduled.compareAndSet(false, true)) {
            this.ui.post(new Runnable() {
                @Override
                public final void run() {
                    FusionSceneSurface.this.drawScheduledSnapshot();
                }
            });
        }
    }

    void m144lambda$new$0$orglibsdlappFusionSceneSurface() {
        if (this.running && this.state.mode.equals("idle")) {
            drawCurrentState();
        }
    }

    void drawScheduledSnapshot() {
        this.drawScheduled.set(false);
        if (this.running) {
            this.ui.removeCallbacks(this.idleDraw);
            if (this.state.mode.equals("idle") && (this.displayed.mode.equals("field") || this.displayed.mode.equals("menu"))) {
                this.view.busy(true);
                this.ui.postDelayed(this.idleDraw, 300L);
            } else {
                drawCurrentState();
            }
        }
    }

    private void drawCurrentState() {
        this.displayed = this.state;
        this.view.busy(this.blocked);
        this.view.loading(this.stalled);
        if (this.interactive) {
            this.view.loadingState("", 0L, false);
        }
        this.view.update(this.displayed);
    }

    void stop() {
        this.running = false;
        this.ui.removeCallbacks(this.idleDraw);
        this.saveExitNonce = "";
        this.homeWanted = false;
        this.ui.removeCallbacks(this.homeTask);
        PfdRuntime.stop(this);
        this.blocked = false;
        this.stalled = false;
        Handler handler = this.worker;
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            this.thread.quitSafely();
        }
        DsMenuState dsMenuStateIdle = DsMenuState.idle();
        this.displayed = dsMenuStateIdle;
        this.view.update(dsMenuStateIdle);
    }

    boolean render(LinearLayout linearLayout) {
        if (this.view.getParent() == linearLayout) {
            return true;
        }
        linearLayout.removeAllViews();
        linearLayout.setPadding(0, 0, 0, 0);
        linearLayout.addView(this.view, new LinearLayout.LayoutParams(-1, -1));
        return true;
    }

    boolean controller(int i, int i2) {
        this.homeWanted = false;
        this.ui.removeCallbacks(this.homeTask);
        return this.running && this.view.controller(i, i2);
    }

    public void tick() {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (!this.interactive && jElapsedRealtime - this.lastProgressRead >= 1000) {
            this.lastProgressRead = jElapsedRealtime;
            final LaunchProgress launchProgressProgress = StartupReport.progress(this.activityContext);
            this.ui.post(new Runnable() {
                @Override
                public final void run() {
                    FusionSceneSurface.this.showLoadingProgress(launchProgressProgress);
                }
            });
        }
        if (this.stalled) {
            this.ui.post(new Runnable() {
                @Override
                public final void run() {
                    FusionSceneSurface.this.showWaitingForInput();
                }
            });
        }
        if (!this.state.mode.equals("idle") && jElapsedRealtime - this.heartbeat > 3000 && !this.stalled) {
            this.stalled = true;
            PfdRuntime.discardPending(this.token);
            scheduleDraw();
        }
        if (!this.blocked || jElapsedRealtime - this.lastCommand <= 500) {
            return;
        }
        this.blocked = false;
        this.ui.post(new Runnable() {
            @Override
            public final void run() {
                FusionSceneSurface.this.showUnblocked();
            }
        });
    }

    void showLoadingProgress(LaunchProgress launchProgress) {
        if (!this.running || this.interactive) {
            return;
        }
        this.view.loadingState(launchProgress.stage, launchProgress.elapsed > 0 ? launchProgress.elapsed : SystemClock.elapsedRealtime() - this.startedAt, !launchProgress.complete);
    }

    void showWaitingForInput() {
        if (this.running) {
            this.view.loadingState("", Math.max(0L, SystemClock.elapsedRealtime() - this.heartbeat), false);
        }
    }

    void showUnblocked() {
        if (this.running) {
            this.view.busy(false);
        }
    }

    public void syncStats(DsMenuState dsMenuState, boolean z) {
        if (!this.running || dsMenuState.context.isEmpty() || !MenuNavigation.battle(dsMenuState.mode) || dsMenuState.mode.equals("battle_wait")) {
            return;
        }
        if ((z || !this.statsContext.equals(dsMenuState.context)) && PfdRuntime.send(this.token, dsMenuState.context, "opponent-stats", "1")) {
            this.statsContext = dsMenuState.context;
        }
    }

    public void beginHome() {
        this.homeWanted = true;
        this.homeSteps = 0;
        this.homeContext = "";
        this.homeDeadline = SystemClock.elapsedRealtime() + 2800;
        this.ui.removeCallbacks(this.homeTask);
        advanceHome();
    }

    public void advanceHome() {
        if (this.running && this.homeWanted) {
            DsMenuState dsMenuState = this.displayed;
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            if (MenuNavigation.root(dsMenuState)) {
                this.homeWanted = false;
                return;
            }
            if (this.stalled || jElapsedRealtime > this.homeDeadline || this.homeSteps >= 6) {
                this.homeWanted = false;
                return;
            }
            if (!dsMenuState.mode.equals("idle") && !dsMenuState.mode.equals("battle_wait") && !MenuNavigation.canBack(dsMenuState)) {
                this.homeWanted = false;
                return;
            }
            if (!this.blocked && jElapsedRealtime - this.lastCommand >= 180 && MenuNavigation.canBack(dsMenuState) && !this.homeContext.equals(dsMenuState.context) && this.state.context.equals(dsMenuState.context) && PfdRuntime.send(this.token, dsMenuState.context, "back", "")) {
                this.homeContext = dsMenuState.context;
                this.homeSteps++;
                this.lastCommand = jElapsedRealtime;
                this.blocked = true;
                this.view.busy(true);
            }
            if (this.homeWanted) {
                this.ui.postDelayed(this.homeTask, 160L);
            }
        }
    }

    public void send(String str, String str2) {
        DsMenuState dsMenuState = this.displayed;
        if (!this.running || this.stalled || dsMenuState.context.isEmpty() || !this.state.context.equals(dsMenuState.context)) {
            return;
        }
        boolean z = str.equals("char") || str.equals("delete") || str.equals("name-key");
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (z || (!this.blocked && jElapsedRealtime - this.lastCommand >= 180)) {
            if (!z) {
                this.lastCommand = jElapsedRealtime;
                this.blocked = true;
                this.view.busy(true);
            }
            if (PfdRuntime.send(this.token, dsMenuState.context, str, str2)) {
                return;
            }
            this.blocked = false;
            this.view.busy(false);
        }
    }

    public Bitmap cached(final String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        synchronized (this.icons) {
            if (this.icons.containsKey(str)) {
                return this.icons.get(str);
            }
            if (!this.running || this.worker == null || !this.requested.add(str)) {
                return null;
            }
            this.worker.post(new Runnable() {
                @Override
                public final void run() {
                    FusionSceneSurface.this.loadIcon(str);
                }
            });
            return null;
        }
    }

    void loadIcon(String str) {
        Bitmap bitmapDecodeFile = null;
        try {
            String str2 = str.matches("[A-Z]+") ? "Graphics/Icons/menuIcons/" + str + ".png" : str;
            File file = new File(str2);
            if (!file.isAbsolute()) {
                file = new File(this.game, str2);
            }
            if (!file.isFile() && !str2.toLowerCase(Locale.ROOT).endsWith(".png")) {
                file = new File(file.getPath() + ".png");
            }
            if (file.getCanonicalPath().startsWith(this.game.getCanonicalPath() + File.separator) && file.isFile() && file.length() < 4194304) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(file.getPath(), options);
                if (options.outWidth > 0 && options.outHeight > 0 && options.outWidth <= 2048 && options.outHeight <= 2048) {
                    bitmapDecodeFile = BitmapFactory.decodeFile(file.getPath());
                }
            }
        } catch (IOException unused) {
        }
        synchronized (this.icons) {
            this.icons.put(str, bitmapDecodeFile);
            if (this.icons.size() > 96) {
                String next = this.icons.keySet().iterator().next();
                this.icons.remove(next);
                this.requested.remove(next);
            }
        }
        this.ui.post(new Runnable() {
            @Override
            public final void run() {
                FusionSceneSurface.this.redrawIcon();
            }
        });
    }

    void redrawIcon() {
        if (this.running) {
            this.view.invalidate();
        }
    }
}
