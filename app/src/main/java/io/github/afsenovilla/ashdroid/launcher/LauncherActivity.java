package io.github.afsenovilla.ashdroid.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.IOException;
import io.github.afsenovilla.ashdroid.ui.UiMotion;


import io.github.afsenovilla.ashdroid.MainActivity;
import io.github.afsenovilla.ashdroid.R;

/**
 * Entry point. First run: import the game's original .zip, detect the device
 * and run the button wizard. Afterwards: one-button "Jugar".
 */
public class LauncherActivity extends Activity
{
    private static final int REQ_IMPORT = 1;
    private static final int REQ_WIZARD = 2;
    private static final int REQ_WIZARD_THEN_PLAY = 3;
    private boolean pendingSafeLaunch;
    private static final int REQ_EXPORT_SAVES = 4;
    private static final int REQ_IMPORT_SAVES = 5;

    private Ui mUi;
    private LinearLayout mRoot;
    private DeviceProfile mDevice;
    private volatile boolean mBusy = false;
    private View mScaleButton;
    private Button mPlayButton;
    private android.widget.FrameLayout mFrame;
    private boolean mStarting = false;

    // Auto-start: on a fresh app launch, start the game after a short countdown.
    // Any button press or touch cancels it and stays in the menu.
    private static final String PREFS = "ashdroid";
    private static final String KEY_AUTOSTART = "autostart";
    private static final int AUTOSTART_SECONDS = 3;
    private boolean mAutostartPending = false;
    private int mCountdown;
    private final android.os.Handler mHandler = new android.os.Handler();
    private final Runnable mTick = new Runnable() {
        @Override
        public void run()
        {
            if (!mAutostartPending || mPlayButton == null) return;
            if (mCountdown <= 0) {
                mAutostartPending = false;
                play();
                return;
            }
            mPlayButton.setText(getString(R.string.btn_play_countdown, mCountdown));
            mCountdown--;
            mHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        mUi = new Ui(this);
        mRoot = mUi.column();
        mRoot.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        android.widget.ScrollView sv = mUi.scroll(mRoot);
        sv.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        mFrame = new android.widget.FrameLayout(this);
        mFrame.setBackground(new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                new int[] { 0xff0a1325, 0xff112940 }));
        mFrame.addView(sv, new android.widget.FrameLayout.LayoutParams(-1, -1));
        setContentView(mFrame);
        // Only on a fresh launch from the home screen, not when returning from the game
        mAutostartPending = false; // always start in the library
        // PokéFusionDS test builds do not install upstream Ash Droid updates.
    }

    // ---- updates (GitHub releases)
    private Updater.Info mUpdate;

    private void checkForUpdate()
    {
        final String cur = io.github.afsenovilla.ashdroid.BuildConfig.VERSION_NAME;
        new Thread(() -> {
            Updater.Info info = Updater.check(cur);
            if (info == null) return;
            runOnUiThread(() -> {
                if (isFinishing()) return;
                mUpdate = info;
                // Stay in the menu once per new version so the player sees it
                android.content.SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
                if (!info.version.equals(sp.getString("update_seen", ""))) {
                    sp.edit().putString("update_seen", info.version).apply();
                    cancelAutostart();
                }
                if (!mBusy) render();
            });
        }, "update-check").start();
    }

    private void startUpdate()
    {
        final Updater.Info info = mUpdate;
        if (info == null) return;
        // No guessing from version numbers: the manual-reinstall notice is shown only if the
        // downloaded APK really is signed with another key (Updater.SignatureMismatch).
        if (android.os.Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.update_title, info.version))
                    .setMessage(R.string.update_permission)
                    .setPositiveButton(R.string.ok, (d, w) -> {
                        try {
                            startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    Uri.parse("package:" + getPackageName())));
                        } catch (Exception ignored) {
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return;
        }
        final AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.update_title, info.version))
                .setMessage(getString(R.string.update_downloading, 0))
                .setCancelable(false)
                .show();
        new Thread(() -> {
            try {
                final int[] last = { -1 };
                Updater.install(this, info, (done, total) -> {
                    int pct = total > 0 ? (int) (done * 100 / total) : 0;
                    if (pct != last[0]) {
                        last[0] = pct;
                        runOnUiThread(() -> dlg.setMessage(getString(R.string.update_downloading, pct)));
                    }
                });
                runOnUiThread(dlg::dismiss);
            } catch (Updater.SignatureMismatch e) {
                runOnUiThread(() -> {
                    dlg.dismiss();
                    showSigningChange(info);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    dlg.dismiss();
                    showError(getString(R.string.update_failed), String.valueOf(e.getMessage()));
                });
            }
        }, "update-install").start();
    }

    /**
     * Android refuses to install an APK with a different signature over this one,
     * so instead of a failing update, explain the manual steps and offer the export.
     */
    private void showSigningChange(Updater.Info info)
    {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.update_title, info.version))
                .setMessage(R.string.signing_change_msg)
                .setPositiveButton(R.string.tile_export_saves, (d, w) -> pickExportSaves())
                .setNeutralButton(R.string.signing_change_open, (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
                                "https://github.com/madmaxlvl/ash-droid-launcher/releases")));
                    } catch (Exception ignored) {
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private boolean autostartEnabled()
    {
        return getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_AUTOSTART, true);
    }

    private void cancelAutostart()
    {
        if (!mAutostartPending) return;
        mAutostartPending = false;
        mHandler.removeCallbacks(mTick);
        if (mPlayButton != null) mPlayButton.setText(R.string.btn_play);
    }

    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent evt)
    {
        if (mAutostartPending && evt.getAction() == android.view.KeyEvent.ACTION_DOWN) {
            cancelAutostart();
            return true; // swallow the press that cancelled
        }
        return super.dispatchKeyEvent(evt);
    }

    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent evt)
    {
        if (mAutostartPending && evt.getAction() == android.view.MotionEvent.ACTION_DOWN) {
            cancelAutostart();
            return true;
        }
        return super.dispatchTouchEvent(evt);
    }

    @Override
    protected void onPause()
    {
        super.onPause();
        cancelAutostart();
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        if (!mBusy) render();
        checkFusionVersions(false,false);
        checkLastLaunch();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus)
    {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) Ui.immersive(getWindow());
    }

    // ---------------------------------------------------------------- screens

    private void render()
    {
        mDevice = DeviceProfile.detect(this);
        mScaleButton = null;
        mPlayButton = null;
        mRoot.removeAllViews();
        mRoot.setOrientation(LinearLayout.VERTICAL);
        if (GameLibrary.busy(this)) {
            mRoot.addView(mUi.body("Your adventure is running on the game display."));
            mRoot.addView(mUi.primaryButton("Return to game",v->DisplayRouter.launch(this)));
            mRoot.addView(mUi.button("Refresh", v -> render()));
            return;
        }

        if (!GameInstaller.isInstalled(this)) {
            renderWelcome();
        } else {
            renderMain();
        }
    }

    private void renderWelcome() {
        mRoot.addView(mUi.hero("YOUR INFINITE FUSION LIBRARY"));
        mRoot.addView(mUi.small("Choose an edition or link a game you already have."));
        if(getResources().getConfiguration().screenWidthDp>=700) {
            LinearLayout cards=mUi.row();
            for(GameLibrary.Game game:GameLibrary.Game.values()) {
                View card=gameCard(game);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1f);
                lp.setMargins(0,mUi.dp(10),game==GameLibrary.Game.KANTO?mUi.dp(14):0,mUi.dp(16));card.setLayoutParams(lp);cards.addView(card);
            }
            mRoot.addView(cards);
        } else addGameCards(mRoot);
        mRoot.addView(mUi.button("Import a game ZIP",v->pickZip()));mRoot.addView(mUi.button("Screen arrangement",v->showDisplaySettings()));addFusionLibrary(mRoot);
    }
    private View gameCard(GameLibrary.Game game) {
        return mUi.gameCard(game==GameLibrary.Game.KANTO?"KANTO":"HOENN",GameLibrary.installed(this,game)?"Installed · ready to select":"Use an existing folder or install",game==GameLibrary.Game.KANTO?0xffff7b91:0xff66f2da,v->showFusionGame(game));
    }
    private void addGameCards(LinearLayout parent) { for(GameLibrary.Game game:GameLibrary.Game.values())parent.addView(gameCard(game)); }

    private void renderMain()
    {
        boolean wide=getResources().getConfiguration().screenWidthDp>=700;
        mRoot.setOrientation(wide?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);

        // ---- left: game + Play
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(android.view.Gravity.CENTER_VERTICAL);
        left.setPadding(0,0,wide?mUi.dp(24):0,mUi.dp(12));
        left.setLayoutParams(wide?new LinearLayout.LayoutParams(0,-2,1f):new LinearLayout.LayoutParams(-1,-2));

        String verified = GameInstaller.verifiedRelease(this);
        left.addView(mUi.hero(GameLibrary.active(this).equals("hoenn")?"INFINITE FUSION · HOENN":GameLibrary.active(this).equals("kanto")?"INFINITE FUSION · KANTO":GameInstaller.gameTitle(this)));
        left.addView(mUi.small(verified != null
                ? getString(R.string.game_verified, verified) : getString(R.string.game_unverified)));

        if (mUpdate != null) {
            Button up = mUi.button(getString(R.string.update_button, mUpdate.version), v -> { cancelAutostart(); startUpdate(); });
            left.addView(up);
        }
        mPlayButton = mUi.primaryButton(getString(R.string.btn_play), v -> { cancelAutostart(); play(); });
        left.addView(mPlayButton);
        left.addView(mUi.small(DisplayRouter.summary(this)));
        TextView autoHint = mUi.small(getString(R.string.autostart_hint));
        autoHint.setVisibility(View.GONE);
        left.addView(autoHint);

        addGameCards(left);
        addFusionLibrary(left);
        mRoot.addView(left);

        // ---- right: console-style settings list
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(android.view.Gravity.CENTER_VERTICAL);
        right.setLayoutParams(wide?new LinearLayout.LayoutParams(0,-2,1f):new LinearLayout.LayoutParams(-1,-2));

        TextView cap = mUi.caption(getString(R.string.settings).toUpperCase(java.util.Locale.getDefault()));
        cap.setPadding(mUi.dp(4), 0, 0, mUi.dp(4));
        right.addView(cap);
        LinearLayout g1 = mUi.group();
        mUi.item(g1, getString(R.string.tile_buttons), mUi.value(buttonsValue() + "  ›"), false, v ->
                startActivityForResult(new Intent(this, ButtonWizardActivity.class), REQ_WIZARD));
        mScaleButton = mUi.item(g1, getString(R.string.tile_display),
                mUi.value("‹  " + ConfigWriter.scaleMode(this).label(this) + "  ›"), false, v -> cycleScaleMode());
        mUi.item(g1, getString(R.string.tile_autostart), mUi.toggle(autostartEnabled()), false, v -> toggleAutostart());
        mUi.item(g1, getString(R.string.tile_touch), mUi.toggle(ButtonMapping.touchControlsEnabled(this)), false, v -> {
            ButtonMapping.setTouchControlsEnabled(this, !ButtonMapping.touchControlsEnabled(this));
            render();
            focusItem(3);
        });
        mUi.item(g1, getString(R.string.tile_touch_buttons), mUi.value("›"), false, v -> touchButtonsMenu());
        mUi.item(g1,"DS touch menus",mUi.toggle(FusionSceneBridge.enabled(this)),false,v->changeDsMode());
        mUi.item(g1,"Menu motion",mUi.value(UiMotion.label(this)+"  ›"),false,v->showMotionSettings());
        right.addView(g1);
        right.addView(mUi.button("Screen arrangement",v->showDisplaySettings()));

        TextView cap2 = mUi.caption(getString(R.string.game_section).toUpperCase(java.util.Locale.getDefault()));
        cap2.setPadding(mUi.dp(4), mUi.dp(6), 0, mUi.dp(4));
        right.addView(cap2);
        LinearLayout g2 = mUi.group();
        mUi.item(g2, getString(R.string.tile_reimport), mUi.value(getString(R.string.tile_reimport_value) + "  ›"),
                false, v -> pickZip());
        mUi.item(g2, getString(R.string.tile_export_saves), mUi.value("›"), false, v -> pickExportSaves());
        mUi.item(g2, getString(R.string.tile_import_saves), mUi.value("›"), false, v -> pickImportSaves());
        mUi.item(g2, getString(R.string.tile_delete), mUi.value(getString(R.string.tile_delete_value)), true,
                v -> confirmDelete());
        right.addView(g2);
        mRoot.addView(right);

        mPlayButton.requestFocus();

        // Auto-start only when everything is ready (no wizard pending)
        boolean ready = ButtonMapping.isConfigured(this) || !ButtonMapping.hasPhysicalGamepad();
        if (mAutostartPending && ready) {
            mCountdown = AUTOSTART_SECONDS;
            mHandler.removeCallbacks(mTick);
            mHandler.post(mTick);
            autoHint.setVisibility(View.VISIBLE);
        } else {
            mAutostartPending = false;
        }
    }

    /** Puts the focus back on a row of the settings list after re-rendering. */
    @Override public void onConfigurationChanged(android.content.res.Configuration config){super.onConfigurationChanged(config);if(!mBusy&&!mStarting){mDevice=DeviceProfile.detect(this);render();}}
    private void showDisplaySettings(){cancelAutostart();android.view.Display[] all=DisplayRouter.screens(this);String[] labels=new String[all.length+1];labels[0]="Automatic · larger display for the game";for(int i=0;i<all.length;i++)labels[i+1]=DisplayRouter.label(all[i])+" · game screen";new AlertDialog.Builder(this).setTitle("Screen arrangement").setMessage("The library opens on either screen. The game uses your chosen display; touch menus use the other available display.").setPositiveButton("Choose game display",(d,w)->new AlertDialog.Builder(this).setTitle("Game display").setItems(labels,(dialog,index)->{DisplayRouter.choose(this,index==0?-1:all[index-1].getDisplayId());render();}).setNegativeButton("Back",null).show()).setNegativeButton("Close",null).show();}
    private void showMotionSettings() {
        String[] labels={"Still · no animation","Reduced · gentle effects","Dynamic · animated menus"};
        new AlertDialog.Builder(this).setTitle("Menu motion").setSingleChoiceItems(labels,UiMotion.read(this),(dialog,which)->{UiMotion.set(this,which);dialog.dismiss();render();}).setNegativeButton("Back",null).show();
    }
    private void changeDsMode(){if(operationRunning())return;mBusy=true;new Thread(()->{String error=null;try{synchronized(GameInstaller.lock()){FusionSceneBridge.setEnabled(this,!FusionSceneBridge.enabled(this));FusionSceneBridge.prepare(this);}}catch(Exception e){error=e.getMessage();}String message=error;runOnUiThread(()->{mBusy=false;render();if(message!=null)showError("DS touch menus",message);});},"ds-menus").start();}

    private void focusItem(int index)
    {
        try {
            LinearLayout right = (LinearLayout) mRoot.getChildAt(1);
            LinearLayout g1 = (LinearLayout) right.getChildAt(1);
            g1.getChildAt(index * 2).requestFocus(); // rows alternate with dividers
        } catch (RuntimeException ignored) {
        }
    }

    private String buttonsValue()
    {
        ButtonMapping.ensureConfigured(this, mDevice);
        if (!ButtonMapping.isConfigured(this)) return getString(R.string.tile_buttons_unset);
        if (ButtonMapping.isAutomatic(this)) return getString(R.string.tile_buttons_auto);
        return getString(ButtonMapping.load(this).isIdentity() ? R.string.tile_buttons_default : R.string.tile_buttons_custom);
    }

    private String deviceLine()
    {
        String c = mDevice.controllerName != null ? mDevice.controllerName : getString(R.string.controller_none);
        return mDevice.displayName() + "  ·  " + mDevice.screenW + "x" + mDevice.screenH
                + String.format(java.util.Locale.ROOT, "  ·  %.0f Hz", mDevice.refreshRate)
                + "\n" + getString(R.string.controller_info, c);
    }

    private View deviceInfo()
    {
        String s = getString(R.string.device_info, mDevice.displayName())
                + (mDevice.isKnown() ? getString(R.string.known_profile) : "")
                + "\n" + getString(R.string.screen_info, mDevice.screenW, mDevice.screenH, mDevice.refreshRate)
                + "\n" + getString(R.string.controller_info, mDevice.controllerName != null
                        ? mDevice.controllerName : getString(R.string.controller_none));
        if (mDevice.notes != null && !mDevice.notes.isEmpty()) s += "\n" + mDevice.notes;
        return mUi.small(s);
    }

    private String controlsInfo()
    {
        ButtonMapping.ensureConfigured(this, mDevice);
        if (!ButtonMapping.isConfigured(this)) return getString(R.string.buttons_unset);
        ButtonMapping m = ButtonMapping.load(this);
        if (m.isIdentity()) return getString(R.string.buttons_default);
        StringBuilder sb = new StringBuilder(getString(ButtonMapping.isAutomatic(this)
                ? R.string.buttons_auto_prefix : R.string.buttons_prefix));
        for (ButtonMapping.Action a : ButtonMapping.ACTIONS) {
            Integer k = m.physicalFor(a);
            if (k != null) sb.append("  ").append(a.label(this)).append("=").append(ButtonMapping.keyName(this, k)).append(" ·");
        }
        if (sb.charAt(sb.length() - 1) == '·') sb.setLength(sb.length() - 2);
        return sb.toString();
    }

    // ---------------------------------------------------------------- actions

    /** True while Play preparation, import or deletion is running. */
    private boolean operationRunning()
    {
        return mStarting || mBusy || GameLibrary.busy(this);
    }

    private void play() { play(false); }

    private void play(boolean safe)
    {
        if (operationRunning()) return;
        String reviewKey = "legacy-saves-reviewed-" + GameLibrary.active(this);
        android.content.SharedPreferences storage = getSharedPreferences("pfd-storage", MODE_PRIVATE);
        if (GameInstaller.hasUnassignedSaves(this) && !storage.getBoolean(reviewKey, false)) {
            new AlertDialog.Builder(this)
                    .setTitle("Saves from an older version")
                    .setMessage("Older versions shared an Android save folder between games. Export these saves first, then import the relevant save into the selected game. The original files will be kept.")
                    .setPositiveButton(R.string.tile_export_saves, (d, w) -> pickExportSaves())
                    .setNeutralButton("Continue with this game's saves", (d, w) -> {
                        storage.edit().putBoolean(reviewKey, true).apply();
                        play(safe);
                    })
                    .setNegativeButton(R.string.cancel, null).show();
            return;
        }
        if (!ButtonMapping.ensureConfigured(this, DeviceProfile.detect(this))
                && ButtonMapping.hasPhysicalGamepad()) {
            pendingSafeLaunch=safe;
            startActivityForResult(new Intent(this, ButtonWizardActivity.class), REQ_WIZARD_THEN_PLAY);
            return;
        }
        mStarting = true;
        if (mPlayButton != null) {
            mPlayButton.setText(R.string.preparing);
            mPlayButton.setEnabled(false);
        }
        final java.util.concurrent.atomic.AtomicReference<String> stage=new java.util.concurrent.atomic.AtomicReference<>("Preparing game");
        final long began=android.os.SystemClock.elapsedRealtime();final android.app.ProgressDialog preparing=new android.app.ProgressDialog(this);
        preparing.setTitle("Loading game");preparing.setMessage(stage.get());preparing.setCancelable(false);preparing.show();
        final android.os.Handler progressUi=new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable tick=new Runnable(){public void run(){if(!mStarting||isFinishing()||isDestroyed())return;
            preparing.setMessage(stage.get()+"\nElapsed: "+((android.os.SystemClock.elapsedRealtime()-began)/1000)+"s");progressUi.postDelayed(this,250);}};progressUi.post(tick);
        new Thread(() -> {
            String err = null, attempt = null;
            try {
                attempt = StartupReport.prepare(this, safe);
                synchronized (GameInstaller.lock()) { try (GameLibrary.Lease lease = new GameLibrary.Lease(this)) {
                    if (!GameInstaller.isInstalled(this)) throw new IOException(getString(R.string.err_no_game));
                    stage.set("Checking game installation");
                    StartupReport.mark(this, "game validation begin");
                    GameLibrary.validateActive(this);
                    stage.set("Preparing saves and backups");
                    StartupReport.mark(this, "save preparation begin");
                    GameInstaller.prepareSaves(this);
                    SaveBackups.snapshot(this);
                    stage.set("Preparing display and controls");
                    StartupReport.mark(this, "configuration begin");
                    ConfigWriter.write(this, DeviceProfile.detect(this));
                    stage.set("Preparing game integration");
                    StartupReport.mark(this, "game adapters begin");
                    FusionSceneBridge.prepare(this, !safe && FusionSceneBridge.enabled(this));
                    stage.set("Starting game runtime");
                    StartupReport.mark(this, "launch preparation ready");
                } }
            } catch (Exception e) {
                StartupReport.failure(this, "preparation", e);
                err = e.getClass().getSimpleName() + ": " + e.getMessage();
            }
            final String launchAttempt = attempt;
            final String e2 = err;
            runOnUiThread(() -> {
                mStarting = false;progressUi.removeCallbacks(tick);
                if(!isFinishing()&&!isDestroyed())preparing.dismiss();
                if (mPlayButton != null) {
                    mPlayButton.setText(R.string.btn_play);
                    mPlayButton.setEnabled(true);
                }
                if (e2 != null) {
                    showError(getString(R.string.err_prepare_config), e2);
                } else {
                    try {
                        StartupReport.mark(this, "dispatch game activity");
                        DisplayRouter.launch(this, launchAttempt, safe);
                    } catch (RuntimeException failure) {
                        StartupReport.failure(this, "display dispatch", failure);
                        showError("Game could not start", failure.toString());
                    }
                }
            });
        }, "prepare").start();
    }

    private void toggleAutostart()
    {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_AUTOSTART, !autostartEnabled()).apply();
        render();
        focusItem(2);
    }

    private void cycleScaleMode()
    {
        ConfigWriter.ScaleMode[] all = ConfigWriter.ScaleMode.values();
        ConfigWriter.ScaleMode cur = ConfigWriter.scaleMode(this);
        ConfigWriter.setScaleMode(this, all[(cur.ordinal() + 1) % all.length]);
        render();
        // keep focus on the same tile for quick cycling with the controller
        if (mScaleButton != null) mScaleButton.requestFocus();
    }

    private void pickZip()
    {
        if (operationRunning()) return;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {
                "application/zip", "application/x-zip-compressed", "application/octet-stream" });
        try {
            startActivityForResult(i, REQ_IMPORT);
        } catch (Exception e) {
            showError(getString(R.string.err_no_picker_title), getString(R.string.err_no_picker));
        }
    }

    // ------------------------------------------------------- touch buttons

    private void touchButtonsMenu()
    {
        if (operationRunning()) return;
        String[] items = {
            getString(R.string.touch_menu_actions),
            getString(R.string.touch_menu_layout),
            getString(R.string.touch_menu_reset),
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.tile_touch_buttons)
                .setItems(items, (d, which) -> {
                    if (which == 0) touchActionsList();
                    else if (which == 1) startActivity(new Intent(this, TouchLayoutActivity.class));
                    else {
                        io.github.afsenovilla.ashdroid.gamepad.TouchMapping.reset(this);
                        io.github.afsenovilla.ashdroid.gamepad.TouchMapping.resetPositions(this);
                        android.widget.Toast.makeText(this, R.string.touch_reset_done, android.widget.Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** One row per touch button: "A — Confirm / Interact". Tap a row to pick its action. */
    private void touchActionsList()
    {
        io.github.afsenovilla.ashdroid.gamepad.TouchMapping tm =
                io.github.afsenovilla.ashdroid.gamepad.TouchMapping.load(this);
        String[] slots = io.github.afsenovilla.ashdroid.gamepad.TouchMapping.SLOTS;
        String[] rows = new String[slots.length];
        for (int i = 0; i < slots.length; i++) {
            io.github.afsenovilla.ashdroid.gamepad.TouchMapping.Option o = tm.get(slots[i]);
            rows[i] = getString(R.string.touch_row, slots[i],
                    o != null ? o.label(this) : getString(R.string.touch_opt_original));
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.touch_menu_actions)
                .setItems(rows, (d, which) -> pickTouchAction(tm, slots[which]))
                .setNegativeButton(R.string.ok, null)
                .show();
    }

    private void pickTouchAction(io.github.afsenovilla.ashdroid.gamepad.TouchMapping tm, String slot)
    {
        io.github.afsenovilla.ashdroid.gamepad.TouchMapping.Option[] opts =
                io.github.afsenovilla.ashdroid.gamepad.TouchMapping.OPTIONS;
        String[] labels = new String[opts.length];
        int checked = -1;
        io.github.afsenovilla.ashdroid.gamepad.TouchMapping.Option cur = tm.get(slot);
        for (int i = 0; i < opts.length; i++) {
            labels[i] = opts[i].label(this);
            if (opts[i] == cur) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.touch_pick_title, slot))
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    tm.set(slot, opts[which]);
                    tm.save(this);
                    d.dismiss();
                    touchActionsList();
                })
                .setNegativeButton(R.string.cancel, (d, w) -> touchActionsList())
                .show();
    }

    private void pickExportSaves()
    {
        if (operationRunning()) return;
        String stamp = new java.text.SimpleDateFormat("yyyyMMdd-HHmm", java.util.Locale.ROOT).format(new java.util.Date());
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/zip");
        i.putExtra(Intent.EXTRA_TITLE, "PokeFusionDS-" + GameLibrary.active(this) + "-saves-" + stamp + ".zip");
        try {
            startActivityForResult(i, REQ_EXPORT_SAVES);
        } catch (Exception e) {
            showError(getString(R.string.err_no_picker_title), getString(R.string.err_no_picker));
        }
    }

    private void pickImportSaves()
    {
        if (operationRunning()) return;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        // Any type: besides our zip, loose .rxdata saves (no registered MIME) are accepted.
        i.setType("*/*");
        try {
            startActivityForResult(i, REQ_IMPORT_SAVES);
        } catch (Exception e) {
            showError(getString(R.string.err_no_picker_title), getString(R.string.err_no_picker));
        }
    }

    /** Runs a save export/import off the UI thread under the shared operation guard. */
    private void runSaveTransfer(Uri uri, boolean export)
    {
        if (operationRunning()) return;
        mBusy = true;
        new Thread(() -> {
            String err = null;
            int n = 0;
            try {
                n = export ? GameInstaller.exportSaves(this, uri) : GameInstaller.importSaves(this, uri);
            } catch (Exception e) {
                err = e.getMessage() != null ? e.getMessage() : e.toString();
            }
            final String e2 = err;
            final int count = n;
            runOnUiThread(() -> {
                mBusy = false;
                render();
                if (e2 != null) {
                    showError(getString(export ? R.string.err_export_saves : R.string.err_import_saves), e2);
                } else {
                    new AlertDialog.Builder(this)
                            .setMessage(getString(export ? R.string.saves_exported : R.string.saves_imported, count))
                            .setPositiveButton(R.string.ok, null).show();
                }
            });
        }, "save-transfer").start();
    }

    /** Shows what the runtime patch reported during the last game session. */
    private void showDiagnostics()
    {
        java.io.File game = GameInstaller.gameDir(this);
        StringBuilder sb = new StringBuilder();
        sb.append("v").append(io.github.afsenovilla.ashdroid.BuildConfig.VERSION_NAME).append('\n');
        for (String f : new String[] { "mkxp.json", "ashdroid_patches.rb", "ashdroid_es.dat",
                "ashdroid_art/index.txt" }) {
            java.io.File x = new java.io.File(game, f);
            sb.append(f).append(": ").append(x.exists() ? x.length() + " B" : "—").append('\n');
        }
        sb.append("\n");
        java.io.File log = new java.io.File(game, "ashdroid_patch.log");
        try {
            sb.append(log.exists() ? Util.readText(log) : getString(R.string.diag_no_log));
        } catch (IOException e) {
            sb.append(e.toString());
        }
        TextView tv = mUi.small(sb.toString());
        tv.setTextIsSelectable(true);
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.setPadding(32, 16, 32, 16);
        sv.addView(tv);
        new AlertDialog.Builder(this).setTitle(R.string.btn_diagnostics).setView(sv)
                .setPositiveButton(R.string.ok, null).show();
    }

    private void confirmDelete()
    {
        if (operationRunning()) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_msg)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    if (operationRunning()) return;
                    mBusy = true;
                    new Thread(() -> {
                        String error=null;try{GameInstaller.uninstall(this);}catch(Exception e){error=e.getMessage();}
                        final String failure=error;runOnUiThread(()->{mBusy=false;render();if(failure!=null)showError("Game removal stopped",failure);});
                    }, "game-delete").start();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_EXPORT_REPORT && resultCode == RESULT_OK && data != null && data.getData() != null) {
            exportReport(data.getData());
            return;
        }
        if (requestCode == REQ_IMPORT && resultCode == RESULT_OK && data != null && data.getData() != null) {
            startImport(data.getData());
        } else if (requestCode == REQ_EXPORT_SAVES && resultCode == RESULT_OK && data != null && data.getData() != null) {
            runSaveTransfer(data.getData(), true);
        } else if (requestCode == REQ_IMPORT_SAVES && resultCode == RESULT_OK && data != null && data.getData() != null) {
            runSaveTransfer(data.getData(), false);
        } else if (requestCode == REQ_WIZARD_THEN_PLAY && resultCode == RESULT_OK) {
            play(pendingSafeLaunch);
        }
    }

    private void startImport(Uri uri)
    {
        if (operationRunning()) return;
        mBusy = true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        mRoot.removeAllViews();
        mRoot.addView(mUi.title(getString(R.string.importing_title)));
        mRoot.addView(mUi.small(getString(R.string.importing_hint)));
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(1000);
        bar.setIndeterminate(true);
        mRoot.addView(bar);
        TextView status = mUi.small("");
        mRoot.addView(status);

        final long[] lastUi = { 0 };
        new Thread(() -> {
            String error = null;
            try {
                GameInstaller.importZip(this, uri, (done, total, file) -> {
                    long now = System.currentTimeMillis();
                    if (now - lastUi[0] < 150) return;
                    lastUi[0] = now;
                    runOnUiThread(() -> {
                        if (total > 0) {
                            bar.setIndeterminate(false);
                            bar.setProgress((int) (done * 1000 / total));
                            status.setText(getString(R.string.import_progress,
                                    (int) (done >> 20), (int) (total >> 20), file));
                        } else {
                            status.setText(getString(R.string.import_progress_nototal, (int) (done >> 20), file));
                        }
                    });
                }, this::askUnverified);
                ConfigWriter.write(this, DeviceProfile.detect(this));
            } catch (IOException e) {
                error = e.getMessage();
            } catch (Exception e) {
                error = e.toString();
            }
            final String err = error;
            runOnUiThread(() -> {
                mBusy = false;
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                render();
                if (err != null) {
                    showError(getString(R.string.err_import_title), err);
                } else if (!ButtonMapping.ensureConfigured(this, DeviceProfile.detect(this))
                        && ButtonMapping.hasPhysicalGamepad()) {
                    startActivityForResult(new Intent(this, ButtonWizardActivity.class), REQ_WIZARD);
                }
            });
        }, "game-import").start();
    }

    /** Worker thread: asks on the UI thread whether to install a zip that isn't a known official release. */
    private boolean askUnverified(String sha256)
    {
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        final boolean[] allow = { false };
        runOnUiThread(() -> new AlertDialog.Builder(this)
                .setTitle(R.string.unverified_title)
                .setMessage(getString(R.string.unverified_msg, sha256))
                .setCancelable(false)
                .setPositiveButton(R.string.unverified_continue, (d, w) -> { allow[0] = true; done.countDown(); })
                .setNegativeButton(R.string.cancel, (d, w) -> done.countDown())
                .show());
        try {
            done.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
        return allow[0];
    }

    private void showError(String title, String msg)
    {
        new AlertDialog.Builder(this).setTitle(title).setMessage(msg).setPositiveButton(R.string.ok, null).show();
    }
    // PokéFusionDS library: the legacy slot remains available for existing imports.
    private final java.util.EnumMap<GameLibrary.Game,String> fusionRemote = new java.util.EnumMap<>(GameLibrary.Game.class);
    private boolean fusionChecking;
    private long fusionLastCheck;
    private android.widget.Button fusionLibraryButton;
    private String fusionLabel() {
        String active = GameLibrary.active(this);
        String title = active.equals("kanto") ? "Kanto" : active.equals("hoenn") ? "Hoenn" : "Manual import";
        int updates=0;
        for(GameLibrary.Game g: GameLibrary.Game.values()) {
            String current=GameLibrary.revision(this,g), latest=fusionRemote.get(g);
            if(GameLibrary.installed(this,g)&&!current.isEmpty()&&latest!=null&&!current.equals(latest))updates++;
        }
        return "Game Library • "+title+(updates>0?" • "+updates+" release difference(s)":"");
    }
    private void addFusionLibrary(android.widget.LinearLayout parent) {
        fusionLibraryButton=mUi.button(fusionLabel(), v -> showFusionLibrary());
        parent.addView(fusionLibraryButton);
        parent.addView(mUi.button("Runtime diagnostics & DS mode", v -> showFusionDiagnostics()));
    }
    private void checkFusionVersions(boolean force, boolean reopen) {
        if(fusionChecking||(!force&&System.currentTimeMillis()-fusionLastCheck<30*60*1000))return;
        fusionChecking=true; fusionLastCheck=System.currentTimeMillis();
        new Thread(() -> {
            java.util.EnumMap<GameLibrary.Game,String> found=new java.util.EnumMap<>(GameLibrary.Game.class);
            StringBuilder errors=new StringBuilder();
            for(GameLibrary.Game g:GameLibrary.Game.values()) {
                try{found.put(g,GameLibrary.latest(g));}catch(Exception e){errors.append(g.title).append(": ").append(e.getMessage()).append('\n');}
            }
            runOnUiThread(() -> {
                fusionChecking=false;fusionRemote.clear();fusionRemote.putAll(found);
                if(isFinishing()||isDestroyed())return;
                if(fusionLibraryButton!=null)fusionLibraryButton.setText(fusionLabel());
                if(reopen&&!mBusy){if(errors.length()>0)showError("Update check",errors.toString());else showFusionLibrary();}
            });
        },"fusion-versions").start();
    }
    private void showFusionLibrary() {
        cancelAutostart();if(operationRunning())return;
        java.util.ArrayList<String> labels=new java.util.ArrayList<>();
        java.util.ArrayList<Runnable> actions=new java.util.ArrayList<>();
        for(GameLibrary.Game g:GameLibrary.Game.values()){
            String local=GameLibrary.revision(this,g),remote=fusionRemote.get(g);
            boolean present=GameLibrary.installed(this,g);
            String state=!present?"Not installed":local.isEmpty()?"Imported • revision unknown":remote==null?"Installed • version unchecked":local.equals(remote)?"Up to date":"Different release build";
            labels.add(g.title+" — "+state);actions.add(() -> showFusionGame(g));
        }
        labels.add("Manual import / existing installation");actions.add(() -> selectFusionSlot("legacy"));
        labels.add("Check Game & Sprite Updates");actions.add(this::chooseGameUpdateCheck);
        new AlertDialog.Builder(this).setTitle("PokéFusionDS Game Library").setItems(labels.toArray(new String[0]),(d,i)->actions.get(i).run()).setNegativeButton("Close",null).show();
    }
    private void showFusionGame(GameLibrary.Game game) {
        if(operationRunning())return;
        boolean linked=GameLibrary.linked(this,game),present=GameLibrary.installed(this,game);
        java.util.ArrayList<String> labels=new java.util.ArrayList<>();java.util.ArrayList<Runnable> actions=new java.util.ArrayList<>();
        if(present){labels.add("Select Game");actions.add(()->selectFusionSlot(game.id));}
        else if(!linked){
            labels.add("Download & Install");actions.add(()->installFusionGame(game));
            labels.add("Choose Installation Folder");actions.add(()->chooseFusionStorage(game));
            labels.add("Link Existing Game Folder");actions.add(()->{
                if(!operationRunning()&&fusionStoragePermission())fusionStorageRoots(folder->{
                    try{GameLibrary.link(this,game,folder);selectFusionSlot(game.id);}catch(Exception e){showError("Existing folder",e.getMessage());}
                });
            });
            labels.add("Copy Existing Game Folder");actions.add(()->chooseFusionSource(game));
            labels.add("Select Slot / Import ZIP");actions.add(()->selectFusionSlot(game.id));
        }
        labels.add("Check Game & Sprite Updates");actions.add(()->checkGameAndSprites(game));
        if(present||linked){labels.add(linked?"Remove Game Link (Keep Original Files)":"Uninstall Game (Keep Saves)");actions.add(()->confirmFusionUninstall(game));}
        labels.add("Storage Details");actions.add(()->new AlertDialog.Builder(this).setTitle(game.title)
            .setMessage((linked?"Linked folder: ":"Game folder: ")+GameLibrary.gameFolder(this,game).getAbsolutePath()+"\n\nEdition storage: "+GameLibrary.slot(this,game.id).getAbsolutePath()+"\n\nSaves and backups are kept when you uninstall a game or remove its link.")
            .setPositiveButton("Back",(d,w)->showFusionGame(game)).show());
        new AlertDialog.Builder(this).setTitle(game.title).setItems(labels.toArray(new String[0]),(d,i)->actions.get(i).run()).setNegativeButton("Back",(d,w)->showFusionLibrary()).show();
    }
    private void chooseGameUpdateCheck(){
        if(operationRunning())return;GameLibrary.Game[] editions=GameLibrary.Game.values();String[] titles=new String[editions.length];
        for(int i=0;i<titles.length;i++)titles[i]=editions[i].title;
        new AlertDialog.Builder(this).setTitle("Check Game & Sprite Updates").setItems(titles,(d,i)->checkGameAndSprites(editions[i])).setNegativeButton("Back",(d,w)->showFusionLibrary()).show();
    }
    private void checkGameAndSprites(GameLibrary.Game game){
        cancelAutostart();if(operationRunning())return;mBusy=true;
        final java.util.concurrent.atomic.AtomicBoolean cancelled=new java.util.concurrent.atomic.AtomicBoolean();
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(mUi.dp(24),mUi.dp(12),mUi.dp(24),mUi.dp(16));
        ProgressBar spinner=new ProgressBar(this);panel.addView(spinner,new LinearLayout.LayoutParams(-1,mUi.dp(35)));
        TextView detail=mUi.body("Checking official release and sprite catalogs…");panel.addView(detail);final Thread[] worker=new Thread[1];
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(game.title).setView(panel).setCancelable(false)
            .setNegativeButton("Cancel",(d,w)->{cancelled.set(true);mBusy=false;if(worker[0]!=null)worker[0].interrupt();render();}).create();dialog.show();
        worker[0]=new Thread(()->{
            GameUpdates.Report report=null;String error=null;
            try{report=GameUpdates.check(this,game,text->runOnUiThread(()->{if(!cancelled.get()&&!isFinishing()&&!isDestroyed())detail.setText(text);}));}catch(Exception e){error=e.getMessage();}
            final GameUpdates.Report result=report;final String failure=error;
            runOnUiThread(()->{
                if(cancelled.get())return;mBusy=false;if(isFinishing()||isDestroyed())return;dialog.dismiss();
                if(result!=null){GameUpdates.remember(this,game,result);if(result.gameKnown&&!result.latestRevision.isEmpty())fusionRemote.put(game,result.latestRevision);}
                if(fusionLibraryButton!=null)fusionLibraryButton.setText(fusionLabel());
                String message=result==null?(failure==null?"Update check could not complete.":failure):result.text();
                if(result==null||!result.gameKnown||!result.spritesKnown){GameUpdates.Report previous=GameUpdates.previous(this,game);if(previous!=null)message+="\n\nPREVIOUS SUCCESSFUL CHECK (CACHED)\n"+previous.text();}
                TextView copy=mUi.body(message);copy.setTextIsSelectable(true);ScrollView scroll=new ScrollView(this);scroll.setPadding(mUi.dp(20),mUi.dp(6),mUi.dp(20),mUi.dp(8));scroll.addView(copy);
                new AlertDialog.Builder(this).setTitle(game.title+" — Updates").setView(scroll).setPositiveButton("Back",(d,w)->showFusionGame(game)).setNeutralButton("Check Again",(d,w)->checkGameAndSprites(game)).show();
            });
        },"game-sprite-check-"+game.id);worker[0].start();
    }
    private void confirmFusionUninstall(GameLibrary.Game game){
        if(operationRunning())return;final java.io.File reviewed=GameLibrary.gameFolder(this,game);boolean linked=GameLibrary.linked(this,game);
        new AlertDialog.Builder(this).setTitle(linked?"Remove game link?":"Uninstall game?")
            .setMessage(game.title+"\n"+reviewed.getAbsolutePath()+"\n\n"+(linked?"The external folder and all its files will be kept.":"This game's managed files will be removed. Saves and backups will be kept."))
            .setNegativeButton("Cancel",(d,w)->showFusionGame(game)).setPositiveButton(linked?"Remove Link":"Uninstall",(d,w)->{
                if(operationRunning())return;mBusy=true;TextView detail=mUi.body("Preparing to keep your saves…");
                AlertDialog progress=new AlertDialog.Builder(this).setTitle(game.title).setView(detail).setCancelable(false).show();
                new Thread(()->{
                    String error=null;try{GameLibrary.uninstall(this,game,reviewed,text->runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())detail.setText(text);}));}catch(Exception e){error=e.getMessage();}
                    final String failure=error;runOnUiThread(()->{mBusy=false;if(isFinishing()||isDestroyed())return;progress.dismiss();render();if(failure!=null)showError("Game removal stopped",failure);else showFusionGame(game);});
                },"game-uninstall-"+game.id).start();
            }).show();
    }

    private boolean fusionStoragePermission(){
        if(android.os.Build.VERSION.SDK_INT<30||android.os.Environment.isExternalStorageManager())return true;
        new AlertDialog.Builder(this).setTitle("Folder access").setMessage("Android requires all-files access for the native game runtime to use shared folders. Enable it, then reopen this option. App-private storage is still available without it.")
            .setPositiveButton("Open settings",(d,w)->{try{startActivity(new android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));}catch(Exception e){showError("Folder access",e.toString());}}).setNegativeButton("Cancel",null).show();return false;
    }
    private void chooseFusionStorage(GameLibrary.Game g){
        if(operationRunning()||!fusionStoragePermission())return;
        fusionStorageRoots(folder->{try{GameLibrary.setDestination(this,g,folder);showFusionGame(g);}catch(Exception e){showError("Storage",e.toString());}});
    }
    private void chooseFusionSource(GameLibrary.Game g){
        if(operationRunning()||!fusionStoragePermission())return;
        fusionStorageRoots(folder->new AlertDialog.Builder(this).setTitle("Import existing folder").setMessage("Copy "+folder.getAbsolutePath()+" into "+GameLibrary.slot(this,g.id).getAbsolutePath()+"? Original files will not be modified. Choose installation folder first if you want another drive.").setPositiveButton("Import",(d,w)->importFusionFolder(g,folder)).setNegativeButton("Cancel",null).show());
    }
    private void fusionStorageRoots(java.util.function.Consumer<java.io.File> chosen){
        java.util.ArrayList<java.io.File> roots=new java.util.ArrayList<>();roots.add(android.os.Environment.getExternalStorageDirectory());
        android.os.storage.StorageManager sm=(android.os.storage.StorageManager)getSystemService(STORAGE_SERVICE);
        if(android.os.Build.VERSION.SDK_INT>=30)for(android.os.storage.StorageVolume v:sm.getStorageVolumes()){java.io.File f=v.getDirectory();if(f!=null&&f.isDirectory()&&!roots.contains(f))roots.add(f);}
        String[] names=new String[roots.size()];for(int i=0;i<names.length;i++)names[i]=roots.get(i).getAbsolutePath();
        new AlertDialog.Builder(this).setTitle("Select storage").setItems(names,(d,i)->browseFusionFolder(roots.get(i),roots.get(i),chosen)).setNegativeButton("Cancel",null).show();
    }
    private void browseFusionFolder(java.io.File root,java.io.File current,java.util.function.Consumer<java.io.File> chosen){
        java.io.File[] dirs=current.listFiles(f->f.isDirectory()&&!f.getName().startsWith("."));
        if(dirs==null){showError("Folder access","Cannot read "+current);return;}
        java.util.Arrays.sort(dirs,(a,b)->a.getName().compareToIgnoreCase(b.getName()));
        String[] names=new String[dirs.length];for(int i=0;i<names.length;i++)names[i]=dirs[i].getName();
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(current.getAbsolutePath()).setItems(names,(d,i)->browseFusionFolder(root,dirs[i],chosen)).setPositiveButton("Use this folder",(d,w)->chosen.accept(current)).setNegativeButton("Cancel",null);
        if(!root.equals(current))b.setNeutralButton("Up",(d,w)->browseFusionFolder(root,current.getParentFile(),chosen));b.show();
    }
    private void importFusionFolder(GameLibrary.Game g,java.io.File folder){
        if(operationRunning())return;mBusy=true;cancelAutostart();
        android.widget.TextView detail=mUi.body("Checking game folder…");
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(g.title).setView(detail).setCancelable(false).show();
        new Thread(()->{String error=null;try{GameLibrary.importFolder(this,g,folder,msg->runOnUiThread(()->detail.setText(msg)));GameLibrary.select(this,g.id);}catch(Exception e){error=e.toString();}final String result=error;
            runOnUiThread(()->{mBusy=false;if(isFinishing()||isDestroyed())return;dialog.dismiss();render();if(result!=null)showError("Folder import failed",result);});},"fusion-folder-import").start();
    }
    private void selectFusionSlot(String id){
        if(operationRunning())return;cancelAutostart();
        try{GameLibrary.select(this,id);render();}catch(Exception e){showError("Game library",String.valueOf(e.getMessage()));}
    }
    private void installFusionGame(GameLibrary.Game g){
        if(operationRunning())return;cancelAutostart();mBusy=true;
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        android.widget.LinearLayout box=new android.widget.LinearLayout(this);box.setOrientation(android.widget.LinearLayout.VERTICAL);box.setPadding(mUi.dp(24),mUi.dp(8),mUi.dp(24),mUi.dp(20));
        android.widget.ProgressBar bar=new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setIndeterminate(true);box.addView(bar,new android.widget.LinearLayout.LayoutParams(-1,mUi.dp(18)));
        android.widget.TextView detail=mUi.body("Preparing download…");box.addView(detail);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(g.title).setView(box).setCancelable(false).show();
        new Thread(() -> {
            String error=null;
            try{GameLibrary.install(this,g,message->runOnUiThread(()->{if(!isFinishing()&&!isDestroyed()){
                    detail.setText(message);
                    java.util.regex.Matcher match=java.util.regex.Pattern.compile("^(?:Downloading|Download|Installing): ~?([0-9]{1,3})%").matcher(message);
                    if(match.find()){bar.setIndeterminate(false);bar.setProgress(Math.min(100,Integer.parseInt(match.group(1))));}else{bar.setIndeterminate(true);}
                }}));GameLibrary.select(this,g.id);}
            catch(Exception e){error=e.getMessage();if(e.getCause()!=null)error+="\n"+e.getCause().getMessage();}
            final String result=error;
            runOnUiThread(()->{mBusy=false;getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);if(isFinishing()||isDestroyed())return;dialog.dismiss();render();if(result!=null)showError("Download or installation failed",result);else new AlertDialog.Builder(this).setTitle("Game installed").setMessage("Select Play to test the game. Game compatibility is not yet verified.").setPositiveButton("OK",null).show();});
        },"fusion-download").start();
    }

    private static final int REQ_EXPORT_REPORT = 6;

    private void checkLastLaunch() {
        if (mStarting || mBusy || GameLibrary.busy(this)) return;
        new Thread(() -> {
            try {
                String report=StartupReport.read(this,false);
                if(!report.contains("LAUNCH FAILED") && !report.matches("(?s).*Android exit reason [456],.*"))return;
                java.util.regex.Matcher stamp=java.util.regex.Pattern.compile("(?m)^Started UTC millis (\\d+)$").matcher(report);
                if(!stamp.find())return;
                String id=stamp.group(1);
                runOnUiThread(()->{
                    if(isFinishing() || isDestroyed() || mStarting || mBusy || GameLibrary.busy(this))return;
                    android.content.SharedPreferences prefs=getSharedPreferences("pfd-launch-notices",0);
                    if(id.equals(prefs.getString("seen","")))return;
                    prefs.edit().putString("seen",id).apply();
                    new AlertDialog.Builder(this).setTitle("The game stopped during launch")
                        .setMessage("The startup report is available. Safe launch restores the original game scripts for one attempt. Your DS setting is kept for the next normal launch.")
                        .setPositiveButton("View report",(d,w)->readFusionReport(false,false))
                        .setNeutralButton("Safe launch once",(d,w)->play(true))
                        .setNegativeButton("Close",null).show();
                });
            } catch(Exception e) { android.util.Log.w("PokeFusionDS","Previous launch report unavailable",e); }
        },"pfd-exit-check").start();
    }

    private void showSaveBackups() {
        if(operationRunning())return;
        java.io.File[] backups=SaveBackups.list(this);
        if(backups.length==0){showError("Automatic save backups","No snapshots yet. A snapshot is made before Play when save files exist; unchanged saves reuse the existing snapshot.");return;}
        String[] labels=new String[backups.length];
        java.text.DateFormat dates=java.text.DateFormat.getDateTimeInstance();
        for(int i=0;i<backups.length;i++)labels[i]=dates.format(new java.util.Date(Long.parseLong(backups[i].getName().substring(7,20))));
        new AlertDialog.Builder(this).setTitle("Restore save snapshot").setItems(labels,(d,index)->{
            new AlertDialog.Builder(this).setTitle("Restore "+labels[index]+"?")
                .setMessage("Matching save slots will be replaced. Their current files will first be copied to a separate before-restore backup. Other slots are kept. Close the game before restoring.")
                .setPositiveButton("Restore",(confirm,w)->{
                    if(operationRunning())return;mBusy=true;
                    new Thread(()->{
                        String message;
                        try(GameLibrary.Lease lease=new GameLibrary.Lease(this)) {
                            synchronized(GameInstaller.lock()){SaveBackups.restore(this,backups[index]);}
                            message="Save snapshot restored. Current save copies were retained.";
                        }catch(Exception error){message="Restore stopped: "+error.getMessage();}
                        String result=message;runOnUiThread(()->{mBusy=false;if(!isFinishing()&&!isDestroyed())showError("Save restore",result);});
                    },"pfd-save-restore").start();
                }).setNegativeButton("Cancel",null).show();
        }).setNegativeButton("Close",null).show();
    }

    private void showFusionDiagnostics() {
        if (operationRunning()) return;
        boolean enabled = FusionSceneBridge.enabled(this);
        String[] actions = {"View current launch", "View previous launch", "Copy current report", "Export current report",
            enabled ? "Disable DS mode and restore original scripts" : "Enable DS mode",
            "Validate installed game", "Clear previous report", "Safe launch once — original game scripts", "Restore automatic save backup"};
        new AlertDialog.Builder(this).setTitle("Runtime diagnostics").setItems(actions, (dialog, which) -> {
            if (which == 7) { play(true); return; }
            if (which == 8) { showSaveBackups(); return; }
            if (which <= 2) readFusionReport(which == 1, which == 2);
            else if (which == 3) {
                Intent pick = new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/plain")
                        .putExtra(Intent.EXTRA_TITLE, "PokeFusionDS-startup.txt");
                try { startActivityForResult(pick, REQ_EXPORT_REPORT); }
                catch (Exception e) { showError("Report export", e.getMessage()); }
            } else if (which == 6) {
                try { StartupReport.clearPrevious(this); } catch (IOException e) { showError("Diagnostics", e.getMessage()); }
            } else {
                mBusy = true;
                new Thread(() -> {
                    String message;
                    try (GameLibrary.Lease lease = new GameLibrary.Lease(this)) {
                        if (which == 4) {
                            FusionSceneBridge.setEnabled(this, !enabled);
                            FusionSceneBridge.prepare(this);
                            message = enabled ? "Original game scripts restored." : "DS mode enabled.";
                        } else {
                            GameLibrary.validateActive(this);
                            message = "Game.ini, script archive, Graphics and Audio passed validation.";
                        }
                    } catch (Exception e) { message = e.getMessage(); }
                    String result = message;
                    runOnUiThread(() -> {
                        mBusy=false;
                        if (!isFinishing() && !isDestroyed()) { render(); showError("Game diagnostics", result); }
                    });
                }, "pfd-validation").start();
            }
        }).setNegativeButton("Close", null).show();
    }

    private void readFusionReport(boolean previous, boolean copy) {
        new Thread(() -> {
            String text;
            try { text = StartupReport.read(this, previous); }
            catch (Exception e) { text = "Could not read the report: " + e.getMessage(); }
            String report = text;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (copy) {
                    android.content.ClipboardManager clipboard = (android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("PokéFusionDS startup", report));
                } else showError(previous ? "Previous launch" : "Current launch", report);
            });
        }, "pfd-diagnostics").start();
    }

    private void exportReport(Uri uri) {
        new Thread(() -> {
            try (java.io.OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                if (out == null) throw new IOException("Cannot open destination");
                out.write(StartupReport.read(this, false).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            } catch (Exception e) { runOnUiThread(() -> showError("Report export failed", e.getMessage())); }
        }, "pfd-export").start();
    }
}
