package io.github.afsenovilla.ashdroid.launcher;

import java.io.File;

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
    private CommunityNotice communityNotice;
    private LinearLayout mRoot;
    private DeviceProfile mDevice;
    private volatile boolean mBusy = false;
    private View mScaleButton;
    private Button mPlayButton;
    private android.widget.FrameLayout mFrame;
    private boolean mStarting = false;
    private int libraryPage;
    private int appOptionsPage;
    private String installationSource="Selected game files";
    private GameLibrary.Game detailGame;
    private String pendingZipProfile;
    private Runnable pendingStorageAction;
    private static final int REQ_SHARED_STORAGE=7, REQ_OLD_STORAGE=8;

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
        if(savedInstanceState!=null)pendingZipProfile=savedInstanceState.getString("zip-profile");
        mUi = new Ui(this);
        communityNotice = new CommunityNotice(this);
        mRoot = mUi.column();
        mRoot.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        android.widget.ScrollView sv = mUi.scroll(mRoot);
        sv.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        mFrame = new android.widget.FrameLayout(this);
        mFrame.setBackground(new io.github.afsenovilla.ashdroid.ui.FusionChrome.Surface(this,Ui.ACCENT,true));
        mFrame.addView(new io.github.afsenovilla.ashdroid.ui.ScrollHintLayout(this,sv), new android.widget.FrameLayout.LayoutParams(-1, -1));
        setContentView(mFrame);
        // Only on a fresh launch from the home screen, not when returning from the game
        mAutostartPending = false; // always start in the library
        // PokéFusionDS test builds do not install upstream Ash Droid updates.
    }

    @Override protected void onDestroy(){
        if(communityNotice!=null)communityNotice.dismiss();
        mHandler.removeCallbacks(mTick);super.onDestroy();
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
            new AdventureDialog.Builder(this)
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
        final AlertDialog dlg = new AdventureDialog.Builder(this)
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
        new AdventureDialog.Builder(this)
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
        if (mPlayButton != null) mPlayButton.setText(mPlayButton instanceof io.github.afsenovilla.ashdroid.ui.CircularContinueButton?"Continue":getString(R.string.btn_play));
    }

    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent evt)
    {
        if(libraryPage==1&&evt.getAction()==android.view.KeyEvent.ACTION_DOWN&&(evt.getKeyCode()==android.view.KeyEvent.KEYCODE_BUTTON_L1||evt.getKeyCode()==android.view.KeyEvent.KEYCODE_BUTTON_R1)) {
            appOptionsPage=Math.max(0,Math.min(2,appOptionsPage+(evt.getKeyCode()==android.view.KeyEvent.KEYCODE_BUTTON_R1?1:-1)));render();return true;
        }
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
        if(pendingStorageAction!=null&&android.os.Build.VERSION.SDK_INT>=30) {
            Runnable next=pendingStorageAction;pendingStorageAction=null;
            if(android.os.Environment.isExternalStorageManager())next.run();
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);state.putString("zip-profile",pendingZipProfile);
    }
    @Override public void onBackPressed() {
        if(operationRunning())return;
        if(libraryPage!=0){libraryPage=0;detailGame=null;render();return;}
        super.onBackPressed();
    }
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] granted) {
        super.onRequestPermissionsResult(request,permissions,granted);
        if(request==REQ_OLD_STORAGE&&pendingStorageAction!=null) {
            Runnable next=pendingStorageAction;pendingStorageAction=null;
            if(granted.length>0&&granted[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)next.run();
            else showError("Folder access","Shared storage was not allowed. You can still install into app storage.");
        }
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
        if(mRoot.getParent() instanceof ScrollView)((ScrollView)mRoot.getParent()).scrollTo(0,0);
        mRoot.removeAllViews();
        mRoot.setOrientation(LinearLayout.VERTICAL);
        if (GameLibrary.busy(this)) {
            io.github.afsenovilla.ashdroid.ui.ContinueScreen running=new io.github.afsenovilla.ashdroid.ui.ContinueScreen(this,"Your adventure",v->DisplayRouter.launch(this));
            running.button().setText("Return to game");mRoot.addView(running,new LinearLayout.LayoutParams(-1,-2));
            return;
        }

        if(libraryPage==1)renderAppOptions();
        else if(libraryPage==4)renderLegacyContinue();
        else if(libraryPage==2&&detailGame!=null&&GameLibrary.installed(this,detailGame))renderContinue();
        else if((libraryPage==2||libraryPage==3)&&detailGame!=null)renderEdition();
        else renderLibrary();
    }

    private void renderWelcome(){renderLibrary();}
    private void renderMain(){renderLibrary();}

    private void renderLibrary() {
        mRoot.setOrientation(LinearLayout.VERTICAL);
        mRoot.addView(mUi.hero("GAME LIBRARY"));
        mRoot.addView(mUi.big("Select a game"));
        if(legacyInstalled())mRoot.addView(mUi.action("Imported game","Open your existing manual installation","POKEMON",v->{libraryPage=4;render();}));
        if(getResources().getConfiguration().screenWidthDp>=560) {
            LinearLayout cards=mUi.row();
            for(GameLibrary.Game game:GameLibrary.Game.values()) {
                View card=gameCard(game);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1f);
                lp.setMargins(0,mUi.dp(6),game==GameLibrary.Game.KANTO?mUi.dp(12):0,mUi.dp(12));card.setLayoutParams(lp);cards.addView(card);
            }
            mRoot.addView(cards);
        } else addGameCards(mRoot);
        LinearLayout actions=mUi.row();
        Button importGame=mUi.button("Import a ZIP",v->pickZip());
        Button settings=mUi.button("App Options",v->{libraryPage=1;render();});
        actions.addView(importGame);actions.addView(mUi.button("Manage games",v->chooseManagedGame()));actions.addView(settings);mRoot.addView(actions);
        mRoot.addView(mUi.small("Choose internal storage or your SD card during setup. Your saved adventures stay separate."));
        if(mPlayButton!=null)mPlayButton.requestFocus();else settings.requestFocus();
    }
    private View gameCard(GameLibrary.Game game) {
        boolean present=GameLibrary.installed(this,game);
        return mUi.gameCard(game==GameLibrary.Game.KANTO?"KANTO":"HOENN",present?"Ready to play":"Choose how to install",game==GameLibrary.Game.KANTO?0xffef666b:0xff31b8b5,v->showFusionGame(game));
    }
    private void addGameCards(LinearLayout parent){for(GameLibrary.Game game:GameLibrary.Game.values())parent.addView(gameCard(game));}

    private void renderAppOptions() {
        mRoot.setOrientation(LinearLayout.VERTICAL);mRoot.addView(mUi.hero("APP OPTIONS"));
        mRoot.addView(mUi.button("‹ Back to Game Library",v->{libraryPage=0;render();}));
        LinearLayout pages=mUi.row();Button previous=mUi.button("‹ Previous",v->{appOptionsPage--;render();});previous.setEnabled(appOptionsPage>0);pages.addView(previous);
        TextView indicator=mUi.accent("PAGE "+(appOptionsPage+1)+" / 3");indicator.setGravity(android.view.Gravity.CENTER);pages.addView(indicator,new LinearLayout.LayoutParams(0,-2,1));
        Button next=mUi.button("Next ›",v->{appOptionsPage++;render();});next.setEnabled(appOptionsPage<2);pages.addView(next);mRoot.addView(pages);
        LinearLayout g1=mUi.group();g1.setTag("app-settings-list");
        if(appOptionsPage==0) {
            mRoot.addView(mUi.big("Controls & touch menus"));
            mUi.item(g1,getString(R.string.tile_buttons),mUi.value(buttonsValue()+"  ›"),false,v->startActivityForResult(new Intent(this,ButtonWizardActivity.class),REQ_WIZARD));
            mUi.item(g1,getString(R.string.tile_touch),mUi.toggle(ButtonMapping.touchControlsEnabled(this)),false,v->{ButtonMapping.setTouchControlsEnabled(this,!ButtonMapping.touchControlsEnabled(this));render();focusItem(1);});
            mUi.item(g1,getString(R.string.tile_touch_buttons),mUi.value("›"),false,v->touchButtonsMenu());
            mUi.item(g1,"DS touch menus",mUi.toggle(FusionSceneBridge.enabled(this)),false,v->changeDsMode());
        } else if(appOptionsPage==1) {
            mRoot.addView(mUi.big("Display & presentation"));
            mScaleButton=mUi.item(g1,getString(R.string.tile_display),mUi.value(ConfigWriter.scaleMode(this).label(this)+"  ›"),false,v->cycleScaleMode());
            mUi.item(g1,"Menu motion",mUi.value(UiMotion.label(this)+"  ›"),false,v->showMotionSettings());
            mUi.item(g1,"Screen arrangement",mUi.value("›"),false,v->showDisplaySettings());
            mRoot.addView(mUi.small(DisplayRouter.summary(this)));
        } else {
            mRoot.addView(mUi.big("Updates & recovery"));
            mUi.item(g1,"Manage games",mUi.value("›"),false,v->chooseManagedGame());
            mUi.item(g1,"Game & sprite updates",mUi.value("›"),false,v->chooseGameUpdateCheck());
            mUi.item(g1,"Diagnostics & recovery",mUi.value("›"),false,v->showFusionDiagnostics());
            mUi.item(g1,"Official community & first-run guide",mUi.value("›"),false,v->communityNotice.guide());
            mUi.item(g1,"Artwork & credits",mUi.value("›"),false,v->showArtworkCredits());
        }
        mRoot.addView(g1);mRoot.addView(mUi.small("L / R: change page  ·  D-pad: select  ·  A: confirm  ·  Back: Game Library"));
    }
    private void showArtworkCredits() {
        new AdventureDialog.Builder(this).setTitle("Made for Pokémon fans")
            .setMessage("Character artwork: the official-artwork collection hosted by PokéAPI. Pokémon characters and images belong to The Pokémon Company / Nintendo / Creatures Inc. / GAME FREAK.\n\nPokéFusionDS is an independent fan project. Built on Ash Droid Launcher and mkxp-z. Fonts and other artwork retain their included notices.\n\nhttps://github.com/PokeAPI/sprites")
            .setPositiveButton("Back",null).show();
    }

    private void renderEdition() {
        GameLibrary.Game game=detailGame;boolean present=GameLibrary.installed(this,game),linked=GameLibrary.linked(this,game);
        mRoot.setOrientation(LinearLayout.VERTICAL);mRoot.addView(mUi.hero(game==GameLibrary.Game.KANTO?"KANTO ADVENTURE":"HOENN ADVENTURE"));
        mRoot.addView(mUi.button("‹ Back to Game Library",v->{libraryPage=0;render();}));
        boolean wide=getResources().getConfiguration().screenWidthDp>=560;
        LinearLayout body=new LinearLayout(this);body.setOrientation(wide?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        LinearLayout cover=new LinearLayout(this);cover.setOrientation(LinearLayout.VERTICAL);
        View art=mUi.gameCard(game==GameLibrary.Game.KANTO?"KANTO":"HOENN",present?"Ready to play":"Choose how to install",0,v->{if(present)showFusionGame(game);else chooseInstallMethod(game);});cover.addView(art);
        TextView location=mUi.small((linked?"Linked game":"Game files")+"\n"+GameLibrary.gameFolder(this,game).getAbsolutePath());location.setTextIsSelectable(true);cover.addView(location);
        cover.addView(mUi.small("Saves and automatic backups are kept separately from replaceable game files."));
        LinearLayout commands=new LinearLayout(this);commands.setOrientation(LinearLayout.VERTICAL);
        if(present)commands.addView(mUi.primaryButton("Continue your adventure",v->showFusionGame(game)));
        else if(!linked) {
            commands.addView(mUi.action("Download official game","Choose the install folder before downloading","DOWNLOAD",v->installFusionGame(game)));
            commands.addView(mUi.action("Install from a ZIP","Pick an archive, then choose its destination","BAG",v->pickZipFor(game.id)));
            commands.addView(mUi.action("Use an existing game folder","Play the original folder without copying it","POKEDEX",v->linkFusionGame(game)));
            commands.addView(mUi.action("Copy an existing game","Choose a source and a new installation folder","SAVE",v->chooseFusionSource(game)));
        }
        commands.addView(mUi.action("Check game & sprite updates","Check this edition's release and sprite catalogs","INFO",v->checkGameAndSprites(game)));
        if(present) {
            if(!linked)commands.addView(mUi.action("Reinstall / update from ZIP","Review the destination and keep your saves","BAG",v->pickZipFor(game.id)));
            commands.addView(mUi.action("Save files","Export, import or restore automatic backups","SAVE",v->{try{GameLibrary.select(this,game.id);showSaveActions();}catch(IOException e){showError("Save files",e.getMessage());}}));
            commands.addView(mUi.action(linked?"Remove game link":"Uninstall game","Keep saves and backups","EXIT",v->confirmFusionUninstall(game)));
        }
        if(wide){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,.9f);lp.rightMargin=mUi.dp(20);body.addView(cover,lp);body.addView(commands,new LinearLayout.LayoutParams(0,-2,1.1f));}
        else{body.addView(cover);body.addView(commands);}
        mRoot.addView(body);
    }
    private void renderContinue() {
        final GameLibrary.Game game=detailGame;
        mRoot.addView(mUi.button("‹ Back to Game Library",v->showFusionLibrary()));
        io.github.afsenovilla.ashdroid.ui.ContinueScreen panel=new io.github.afsenovilla.ashdroid.ui.ContinueScreen(this,game==GameLibrary.Game.KANTO?"Kanto":"Hoenn",v->playEdition(game));
        mPlayButton=panel.button();mRoot.addView(panel,new LinearLayout.LayoutParams(-1,-2));mPlayButton.requestFocus();
    }
    private boolean legacyInstalled() {
        if(GameLibrary.active(this).equals("legacy"))return GameInstaller.isInstalled(this);
        return new File(new File(GameLibrary.slot(this,"legacy"),"game"),".ashdroid_installed").isFile();
    }
    private void renderLegacyContinue() {
        mRoot.addView(mUi.button("‹ Back to Game Library",v->showFusionLibrary()));
        io.github.afsenovilla.ashdroid.ui.ContinueScreen panel=new io.github.afsenovilla.ashdroid.ui.ContinueScreen(this,"Imported game",v->{try{GameLibrary.select(this,"legacy");play();}catch(IOException e){showError("Open imported game",e.getMessage());}});
        mPlayButton=panel.button();mRoot.addView(panel,new LinearLayout.LayoutParams(-1,-2));mPlayButton.requestFocus();
    }
    private void chooseManagedGame() {
        GameLibrary.Game[] editions=GameLibrary.Game.values();String[] names=new String[editions.length];for(int i=0;i<names.length;i++)names[i]=editions[i].title;
        new AdventureDialog.Builder(this).setTitle("Manage games").setItems(names,(d,i)->{detailGame=editions[i];libraryPage=3;render();}).setNegativeButton("Back",null).show();
    }
    private void chooseInstallMethod(GameLibrary.Game game) {
        new AdventureDialog.Builder(this).setTitle("Set up "+(game==GameLibrary.Game.KANTO?"Kanto":"Hoenn"))
            .setItems(new String[]{"Download official game","Install from a ZIP","Use an existing folder","Copy an existing folder"},(d,which)->{
                if(which==0)installFusionGame(game);else if(which==1)pickZipFor(game.id);else if(which==2)linkFusionGame(game);else chooseFusionSource(game);
            }).setNegativeButton("Back",null).show();
    }
    private void playEdition(GameLibrary.Game game) {
        if(operationRunning()||communityNotice.intercept(game.id,true,()->playEdition(game)))return;
        try{GameLibrary.select(this,game.id);play();}catch(IOException e){showError("Open adventure",e.getMessage());}
    }
    private void showSaveActions() {
        new AdventureDialog.Builder(this).setTitle("Your saved adventure").setItems(new String[]{"Export saves & backups","Import saves","Restore automatic backup"},(d,i)->{if(i==0)pickExportSaves();else if(i==1)pickImportSaves();else showSaveBackups();}).setNegativeButton("Back",null).show();
    }
    private void linkFusionGame(GameLibrary.Game game) {
        if(operationRunning()||communityNotice.intercept(game.id,false,()->linkFusionGame(game)))return;requestSharedStorage(()->fusionStorageRoots(folder->{
            try{GameLibrary.link(this,game,folder);GameLibrary.select(this,game.id);render();}catch(Exception e){showError("Use existing game",e.getMessage());}
        }));
    }

    /** Puts the focus back on a row of the settings list after re-rendering. */
    @Override public void onConfigurationChanged(android.content.res.Configuration config){super.onConfigurationChanged(config);if(!mBusy&&!mStarting){mDevice=DeviceProfile.detect(this);render();}}
    private void showDisplaySettings(){cancelAutostart();android.view.Display[] all=DisplayRouter.screens(this);String[] labels=new String[all.length+1];labels[0]="Automatic · larger display for the game";for(int i=0;i<all.length;i++)labels[i+1]=DisplayRouter.label(all[i])+" · game screen";new AdventureDialog.Builder(this).setTitle("Screen arrangement").setMessage("The library opens on either screen. The game uses your chosen display; touch menus use the other available display.").setPositiveButton("Choose game display",(d,w)->new AdventureDialog.Builder(this).setTitle("Game display").setItems(labels,(dialog,index)->{DisplayRouter.choose(this,index==0?-1:all[index-1].getDisplayId());render();}).setNegativeButton("Back",null).show()).setNegativeButton("Close",null).show();}
    private void showMotionSettings() {
        String[] labels={"Still · no animation","Reduced · gentle effects","Dynamic · animated menus"};
        new AdventureDialog.Builder(this).setTitle("Menu motion").setSingleChoiceItems(labels,UiMotion.read(this),(dialog,which)->{UiMotion.set(this,which);dialog.dismiss();render();}).setNegativeButton("Back",null).show();
    }
    private void changeDsMode(){if(operationRunning())return;mBusy=true;new Thread(()->{String error=null;try{synchronized(GameInstaller.lock()){FusionSceneBridge.setEnabled(this,!FusionSceneBridge.enabled(this));FusionSceneBridge.prepare(this);}}catch(Exception e){error=e.getMessage();}String message=error;runOnUiThread(()->{mBusy=false;render();if(message!=null)showError("DS touch menus",message);});},"ds-menus").start();}

    private void focusItem(int index)
    {
        try {
            LinearLayout g1 = (LinearLayout)mRoot.findViewWithTag("app-settings-list");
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
        if (operationRunning() || communityNotice.intercept(GameLibrary.active(this),true,()->play(safe))) return;
        String reviewKey = "legacy-saves-reviewed-" + GameLibrary.active(this);
        android.content.SharedPreferences storage = getSharedPreferences("pfd-storage", MODE_PRIVATE);
        if (GameInstaller.hasUnassignedSaves(this) && !storage.getBoolean(reviewKey, false)) {
            new AdventureDialog.Builder(this)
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
        final CharSequence readyLabel=mPlayButton==null?getString(R.string.btn_play):mPlayButton.getText();
        mStarting = true;
        if (mPlayButton != null) {
            mPlayButton.setText(R.string.preparing);
            mPlayButton.setEnabled(false);
        }
        final java.util.concurrent.atomic.AtomicReference<String> stage=new java.util.concurrent.atomic.AtomicReference<>("Preparing game");
        final long began=android.os.SystemClock.elapsedRealtime();
        final io.github.afsenovilla.ashdroid.ui.JourneyProgressView preparation=new io.github.afsenovilla.ashdroid.ui.JourneyProgressView(this);
        final AlertDialog preparing=new AdventureDialog.Builder(this).setView(preparation).setCancelable(false).create();
        preparing.show();
        final android.os.Handler progressUi=new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable tick=new Runnable(){public void run(){if(!mStarting||isFinishing()||isDestroyed())return;
            preparation.setState(stage.get(),android.os.SystemClock.elapsedRealtime()-began);progressUi.postDelayed(this,250);}};progressUi.post(tick);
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
                    mPlayButton.setText(readyLabel);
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

    private void pickZip() {
        if(operationRunning())return;
        new AdventureDialog.Builder(this).setTitle("Which adventure is in this ZIP?")
            .setItems(new String[]{"Infinite Fusion — Kanto","Infinite Fusion — Hoenn","Other compatible game"},(d,index)->pickZipFor(index==0?"kanto":index==1?"hoenn":"legacy"))
            .setNegativeButton("Back",null).show();
    }
    private void pickZipFor(String profile) {
        if(operationRunning()||communityNotice.intercept(profile,false,()->pickZipFor(profile)))return;cancelAutostart();pendingZipProfile=profile;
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
        new AdventureDialog.Builder(this)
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
        new AdventureDialog.Builder(this)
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
        new AdventureDialog.Builder(this)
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
                    new AdventureDialog.Builder(this)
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
        new AdventureDialog.Builder(this).setTitle(R.string.btn_diagnostics).setView(sv)
                .setPositiveButton(R.string.ok, null).show();
    }

    private void confirmDelete()
    {
        if (operationRunning()) return;
        new AdventureDialog.Builder(this)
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
            Uri archive=data.getData();String profile=pendingZipProfile;pendingZipProfile=null;installationSource="Selected ZIP: "+archive.getLastPathSegment();
            if(profile==null){showError("Choose an edition","Choose Kanto or Hoenn and select the ZIP again.");return;}
            try{getContentResolver().takePersistableUriPermission(archive,data.getFlags()&Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(SecurityException ignored){}
            chooseInstallLocation(profile,"Install ZIP",()->startImport(archive));
        } else if (requestCode == REQ_EXPORT_SAVES && resultCode == RESULT_OK && data != null && data.getData() != null) {
            runSaveTransfer(data.getData(), true);
        } else if (requestCode == REQ_IMPORT_SAVES && resultCode == RESULT_OK && data != null && data.getData() != null) {
            runSaveTransfer(data.getData(), false);
        } else if (requestCode == REQ_WIZARD_THEN_PLAY && resultCode == RESULT_OK) {
            play(pendingSafeLaunch);
        }
    }

    private interface InstallationTask { void run(GameLibrary.Progress progress)throws Exception; }
    private void runInstallation(String title,java.io.File destination,InstallationTask task,Runnable success) {
        if(operationRunning())return;mBusy=true;cancelAutostart();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        InstallationProgress panel=new InstallationProgress(this,title,destination);
        java.util.concurrent.atomic.AtomicBoolean stopping=new java.util.concurrent.atomic.AtomicBoolean();
        AlertDialog dialog=new AdventureDialog.Builder(this).setTitle(title).setView(panel).setCancelable(false).setNegativeButton("Cancel installation",null).create();
        final Thread[] worker=new Thread[1];
        dialog.show();dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v->{
            if(stopping.compareAndSet(false,true)){panel.stopping();dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(false);if(worker[0]!=null)worker[0].interrupt();}
        });
        worker[0]=new Thread(()->{
            String error=null;
            try{task.run(message->runOnUiThread(()->{if(!stopping.get()&&!isFinishing()&&!isDestroyed())panel.update(message);}));}
            catch(Exception e){error=e.getMessage()==null?e.toString():e.getMessage();}
            final String failure=error;
            runOnUiThread(()->{
                mBusy=false;getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                if(isFinishing()||isDestroyed())return;dialog.dismiss();render();
                if(failure!=null) {
                    if(stopping.get())new AdventureDialog.Builder(this).setTitle("Installation cancelled").setMessage("Installation stopped. Your existing game and saves were kept.").setPositiveButton("Back",null).show();
                    else showError("Installation could not finish",failure);
                }else success.run();
            });
        },"adventure-install");worker[0].start();
    }
    private void installedAdventure() {
        new AdventureDialog.Builder(this).setTitle("Your adventure is ready")
            .setMessage("The game is installed in your chosen folder. You can play now or return to the library.")
            .setPositiveButton("Play now",(d,w)->play()).setNegativeButton("Game Library",(d,w)->showFusionLibrary()).show();
    }
    private void startImport(Uri uri) {
        runInstallation("Install game ZIP",GameLibrary.root(this),progress->{
            final long[] last={0};
            GameInstaller.importZip(this,uri,(done,total,file)->{
                long now=System.currentTimeMillis();if(now-last[0]<150)return;last[0]=now;
                progress.report(total>0?"Installing: "+Math.min(100,done*100/total)+"%\n"+(done>>20)+" / "+(total>>20)+" MiB read\n"+file:"Importing: "+(done>>20)+" MiB read\n"+file);
            },this::askUnverified);
            ConfigWriter.write(this,DeviceProfile.detect(this));progress.report("Installed game ZIP");
        },()->{
            if(!ButtonMapping.ensureConfigured(this,DeviceProfile.detect(this))&&ButtonMapping.hasPhysicalGamepad())startActivityForResult(new Intent(this,ButtonWizardActivity.class),REQ_WIZARD);
            else installedAdventure();
        });
    }

    /** Worker thread: asks on the UI thread whether to install a zip that isn't a known official release. */
    private boolean askUnverified(String sha256)
    {
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        final boolean[] allow = { false };
        runOnUiThread(() -> new AdventureDialog.Builder(this)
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
        new AdventureDialog.Builder(this).setTitle(title).setMessage(msg).setPositiveButton(R.string.ok, null).show();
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
    private void showFusionLibrary(){libraryPage=0;detailGame=null;render();}
    private void showFusionGame(GameLibrary.Game game){if(operationRunning())return;cancelAutostart();detailGame=game;libraryPage=2;render();}
    private void chooseGameUpdateCheck(){
        if(operationRunning())return;GameLibrary.Game[] editions=GameLibrary.Game.values();String[] titles=new String[editions.length];
        for(int i=0;i<titles.length;i++)titles[i]=editions[i].title;
        new AdventureDialog.Builder(this).setTitle("Check Game & Sprite Updates").setItems(titles,(d,i)->checkGameAndSprites(editions[i])).setNegativeButton("Back",(d,w)->showFusionLibrary()).show();
    }
    private void checkGameAndSprites(GameLibrary.Game game){
        cancelAutostart();if(operationRunning())return;mBusy=true;
        final java.util.concurrent.atomic.AtomicBoolean cancelled=new java.util.concurrent.atomic.AtomicBoolean();
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(mUi.dp(24),mUi.dp(12),mUi.dp(24),mUi.dp(16));
        ProgressBar spinner=new ProgressBar(this);panel.addView(spinner,new LinearLayout.LayoutParams(-1,mUi.dp(35)));
        TextView detail=mUi.body("Checking official release and sprite catalogs…");panel.addView(detail);final Thread[] worker=new Thread[1];
        AlertDialog dialog=new AdventureDialog.Builder(this).setTitle(game.title).setView(panel).setCancelable(false)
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
                new AdventureDialog.Builder(this).setTitle(game.title+" — Updates").setView(scroll).setPositiveButton("Back",(d,w)->showFusionGame(game)).setNeutralButton("Check Again",(d,w)->checkGameAndSprites(game)).show();
            });
        },"game-sprite-check-"+game.id);worker[0].start();
    }
    private void confirmFusionUninstall(GameLibrary.Game game){
        if(operationRunning())return;final java.io.File reviewed=GameLibrary.gameFolder(this,game);boolean linked=GameLibrary.linked(this,game);
        new AdventureDialog.Builder(this).setTitle(linked?"Remove game link?":"Uninstall game?")
            .setMessage(game.title+"\n"+reviewed.getAbsolutePath()+"\n\n"+(linked?"The external folder and all its files will be kept.":"This game's managed files will be removed. Saves and backups will be kept."))
            .setNegativeButton("Cancel",(d,w)->showFusionGame(game)).setPositiveButton(linked?"Remove Link":"Uninstall",(d,w)->{
                if(operationRunning())return;mBusy=true;TextView detail=mUi.body("Preparing to keep your saves…");
                AlertDialog progress=new AdventureDialog.Builder(this).setTitle(game.title).setView(detail).setCancelable(false).show();
                new Thread(()->{
                    String error=null;try{GameLibrary.uninstall(this,game,reviewed,text->runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())detail.setText(text);}));}catch(Exception e){error=e.getMessage();}
                    final String failure=error;runOnUiThread(()->{mBusy=false;if(isFinishing()||isDestroyed())return;progress.dismiss();render();if(failure!=null)showError("Game removal stopped",failure);else showFusionGame(game);});
                },"game-uninstall-"+game.id).start();
            }).show();
    }

    private void requestSharedStorage(Runnable next) {
        if(android.os.Build.VERSION.SDK_INT>=30) {
            if(android.os.Environment.isExternalStorageManager()){next.run();return;}
            new AdventureDialog.Builder(this).setTitle("Use shared storage or an SD card")
                .setMessage("The native game engine needs access to real folders for game files and saves. Android will ask you to allow this app to manage shared files. App storage works without this permission.")
                .setPositiveButton("Open folder access",(d,w)->{
                    pendingStorageAction=next;
                    try{startActivityForResult(new Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,Uri.parse("package:"+getPackageName())),REQ_SHARED_STORAGE);}
                    catch(Exception e){pendingStorageAction=null;showError("Folder access",e.getMessage());}
                }).setNegativeButton("Back",null).show();return;
        }
        if(android.os.Build.VERSION.SDK_INT>=23&&checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)!=android.content.pm.PackageManager.PERMISSION_GRANTED) {
            pendingStorageAction=next;requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE,android.Manifest.permission.READ_EXTERNAL_STORAGE},REQ_OLD_STORAGE);return;
        }
        next.run();
    }
    private boolean fusionStoragePermission(){
        return android.os.Build.VERSION.SDK_INT<30||android.os.Environment.isExternalStorageManager();
    }
    private String profileTitle(String profile){return profile.equals("kanto")?"Kanto":profile.equals("hoenn")?"Hoenn":"your game";}
    private void chooseInstallLocation(String profile,String action,Runnable next) {
        if(operationRunning())return;cancelAutostart();
        java.io.File current=GameLibrary.slot(this,profile);
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(mUi.dp(20),mUi.dp(12),mUi.dp(20),mUi.dp(8));
        panel.addView(mUi.caption("1 SOURCE   →   2 LOCATION   →   3 INSTALL"));
        panel.addView(mUi.body("Where should "+profileTitle(profile)+" be installed?"));
        final AlertDialog[] dialog=new AlertDialog[1];
        panel.addView(mUi.action("Use current destination",current.getAbsolutePath(),"SAVE",v->{dialog[0].dismiss();reviewInstallLocation(profile,current,action,next);}));
        panel.addView(mUi.action("App storage","Use the app's internal installation folder","BAG",v->{
            dialog[0].dismiss();java.io.File folder=GameLibrary.defaultSlot(this,profile);
            if((folder.isDirectory()||folder.mkdirs()))reviewInstallLocation(profile,folder,action,next);
            else showError("Installation folder","Cannot create the app storage folder.");
        }));
        panel.addView(mUi.action("Shared storage / SD card","Browse folders or create a new one","POKEDEX",v->{
            dialog[0].dismiss();requestSharedStorage(()->fusionStorageRoots(folder->reviewInstallLocation(profile,folder,action,next)));
        }));
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);
        dialog[0]=new AdventureDialog.Builder(this).setTitle("Choose installation location").setView(scroll).setNegativeButton("Cancel",null).create();dialog[0].show();
    }
    private void reviewInstallLocation(String profile,java.io.File selected,String action,Runnable next) {
        if(operationRunning())return;
        try {
            if(!selected.exists()&&selected.equals(GameLibrary.slot(this,profile))&&!selected.mkdirs())throw new IOException("Cannot create the current installation folder.");
            final java.io.File target=InstallFolders.review(this,profile,selected);
            LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(mUi.dp(22),mUi.dp(12),mUi.dp(22),mUi.dp(10));
            panel.addView(mUi.caption("READY TO INSTALL  ·  "+profileTitle(profile).toUpperCase(java.util.Locale.ROOT)));
            panel.addView(mUi.small("Source: "+installationSource));
            TextView paths=mUi.body("Game files\n"+new java.io.File(target,"game").getAbsolutePath()+"\n\nSave folder\n"+new java.io.File(target,profile.equals("legacy")?"game":"saves").getAbsolutePath());paths.setTextIsSelectable(true);panel.addView(paths);
            panel.addView(mUi.accent(android.text.format.Formatter.formatFileSize(this,target.getUsableSpace())+" available"));
            panel.addView(mUi.small(new java.io.File(target,"game").exists()?"The game files will be replaced. Existing saves are kept by the installer.":"The archive and extracted files will use this storage. File transfers start only after you continue."));
            ScrollView scroll=new ScrollView(this);scroll.addView(panel);
            new AdventureDialog.Builder(this).setTitle("Review installation").setView(scroll)
                .setPositiveButton(action,(d,w)->{
                    if(operationRunning())return;
                    try{GameLibrary.setInstallDestination(this,profile,target);GameLibrary.select(this,profile);next.run();}
                    catch(IOException e){showError("Installation location",e.getMessage());}
                }).setNeutralButton("Change folder",(d,w)->chooseInstallLocation(profile,action,next)).setNegativeButton("Cancel",null).show();
        } catch(IOException e) {
            new AdventureDialog.Builder(this).setTitle("Choose another folder").setMessage(e.getMessage())
                .setPositiveButton("Choose folder",(d,w)->chooseInstallLocation(profile,action,next)).setNegativeButton("Cancel",null).show();
        }
    }
    private void chooseFusionStorage(GameLibrary.Game game){chooseInstallLocation(game.id,"Use this location",()->showFusionGame(game));}
    private void chooseFusionSource(GameLibrary.Game game) {
        if(operationRunning()||communityNotice.intercept(game.id,false,()->chooseFusionSource(game)))return;
        requestSharedStorage(()->fusionStorageRoots(source->{installationSource=source.getAbsolutePath();chooseInstallLocation(game.id,"Copy & install",()->importFusionFolder(game,source));}));
    }
    private void fusionStorageRoots(java.util.function.Consumer<java.io.File> chosen) {
        java.util.ArrayList<java.io.File> roots=new java.util.ArrayList<>();roots.add(android.os.Environment.getExternalStorageDirectory());
        android.os.storage.StorageManager sm=(android.os.storage.StorageManager)getSystemService(STORAGE_SERVICE);
        if(android.os.Build.VERSION.SDK_INT>=30)for(android.os.storage.StorageVolume volume:sm.getStorageVolumes()) {
            java.io.File folder=volume.getDirectory();if(folder!=null&&folder.isDirectory()&&!roots.contains(folder))roots.add(folder);
        }
        String[] names=new String[roots.size()];
        for(int i=0;i<names.length;i++)names[i]=(i==0?"Shared internal storage":"SD card / external storage")+"\n"+roots.get(i).getAbsolutePath();
        new AdventureDialog.Builder(this).setTitle("Choose storage").setItems(names,(d,i)->browseFusionFolder(roots.get(i),roots.get(i),chosen)).setNegativeButton("Back",null).show();
    }
    private void browseFusionFolder(java.io.File root,java.io.File current,java.util.function.Consumer<java.io.File> chosen) {
        browseFusionFolder(root,current,chosen,0);
    }
    private void browseFusionFolder(java.io.File root,java.io.File current,java.util.function.Consumer<java.io.File> chosen,int page) {
        try{if(!InstallFolders.within(root.getCanonicalFile(),current.getCanonicalFile()))throw new IOException("This folder is outside the selected storage.");}
        catch(IOException e){showError("Folder access",e.getMessage());return;}
        java.io.File[] dirs=current.listFiles(f->f.isDirectory()&&!f.getName().startsWith("."));
        if(dirs==null){showError("Folder access","Cannot read "+current+". Android may restrict this folder.");return;}
        java.util.Arrays.sort(dirs,(a,b)->a.getName().compareToIgnoreCase(b.getName()));
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(mUi.dp(20),mUi.dp(8),mUi.dp(20),mUi.dp(8));
        TextView path=mUi.small(current.getAbsolutePath());path.setTextIsSelectable(true);panel.addView(path);
        panel.addView(mUi.accent(android.text.format.Formatter.formatFileSize(this,current.getUsableSpace())+" available"));
        final AlertDialog[] dialog=new AlertDialog[1];
        LinearLayout controls=mUi.row();
        if(!root.equals(current))controls.addView(mUi.button("↑ Parent folder",v->{dialog[0].dismiss();browseFusionFolder(root,current.getParentFile(),chosen);}));
        controls.addView(mUi.button("＋ New folder",v->{dialog[0].dismiss();createInstallFolder(root,current,chosen);}));panel.addView(controls);
        if(dirs.length==0)panel.addView(mUi.body("This folder is empty and ready for an installation."));
        else {
            int start=Math.max(0,Math.min(page*32,((dirs.length-1)/32)*32)),end=Math.min(dirs.length,start+32);
            panel.addView(mUi.small("Folders "+(start+1)+"–"+end+" of "+dirs.length));
            for(int index=start;index<end;index++) {
                java.io.File folder=dirs[index];panel.addView(mUi.action(folder.getName(),"Open folder","BAG",v->{dialog[0].dismiss();browseFusionFolder(root,folder,chosen);}));
            }
            if(dirs.length>32) {
                LinearLayout pages=mUi.row();
                if(start>0)pages.addView(mUi.button("‹ Previous folders",v->{dialog[0].dismiss();browseFusionFolder(root,current,chosen,page-1);}));
                if(end<dirs.length)pages.addView(mUi.button("More folders ›",v->{dialog[0].dismiss();browseFusionFolder(root,current,chosen,page+1);}));
                panel.addView(pages);
            }
        }
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);
        dialog[0]=new AdventureDialog.Builder(this).setTitle("Choose a folder").setView(scroll)
            .setPositiveButton("Use this folder",(d,w)->chosen.accept(current)).setNegativeButton("Cancel",null).create();dialog[0].show();
    }
    private void createInstallFolder(java.io.File root,java.io.File current,java.util.function.Consumer<java.io.File> chosen) {
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(mUi.dp(22),mUi.dp(10),mUi.dp(22),mUi.dp(8));
        panel.addView(mUi.small("Create inside\n"+current.getAbsolutePath()));
        android.widget.EditText input=new android.widget.EditText(this);input.setSingleLine(true);input.setHint("Folder name");input.setContentDescription("New folder name");panel.addView(input);
        AlertDialog dialog=new AdventureDialog.Builder(this).setTitle("Create a new folder").setView(panel)
            .setPositiveButton("Create folder",null).setNegativeButton("Back",(d,w)->browseFusionFolder(root,current,chosen)).create();
        dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try{java.io.File child=InstallFolders.createChild(root,current,input.getText().toString());dialog.dismiss();browseFusionFolder(root,child,chosen);}
            catch(IOException e){input.setError(e.getMessage());}
        });
        input.requestFocus();
    }
    private void importFusionFolder(GameLibrary.Game game,java.io.File folder) {
        runInstallation("Copy "+profileTitle(game.id),GameLibrary.slot(this,game.id),progress->{
            GameLibrary.importFolder(this,game,folder,progress);progress.report("Imported game folder");
        },this::installedAdventure);
    }
    private void selectFusionSlot(String id){
        if(operationRunning())return;cancelAutostart();
        try{GameLibrary.select(this,id);render();}catch(Exception e){showError("Game library",String.valueOf(e.getMessage()));}
    }
    private void installFusionGame(GameLibrary.Game game){if(operationRunning()||communityNotice.intercept(game.id,false,()->installFusionGame(game)))return;installationSource="Official "+game.title+" release";chooseInstallLocation(game.id,"Download & install",()->beginFusionDownload(game));}
    private void beginFusionDownload(GameLibrary.Game game) {
        runInstallation("Install "+profileTitle(game.id),GameLibrary.slot(this,game.id),progress->GameLibrary.install(this,game,progress),this::installedAdventure);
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
                    new AdventureDialog.Builder(this).setTitle("The game stopped during launch")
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
        new AdventureDialog.Builder(this).setTitle("Restore save snapshot").setItems(labels,(d,index)->{
            new AdventureDialog.Builder(this).setTitle("Restore "+labels[index]+"?")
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
        new AdventureDialog.Builder(this).setTitle("Runtime diagnostics").setItems(actions, (dialog, which) -> {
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
