package org.libsdl.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import io.github.afsenovilla.ashdroid.ui.AnimeIcons;
import io.github.afsenovilla.ashdroid.ui.BattleSymbols;
import io.github.afsenovilla.ashdroid.ui.FusionChrome;
import io.github.afsenovilla.ashdroid.ui.KantoMenu;
import io.github.afsenovilla.ashdroid.ui.KantoTheme;
import io.github.afsenovilla.ashdroid.ui.KantoArt;
import io.github.afsenovilla.ashdroid.ui.PokemonTypography;
import io.github.afsenovilla.ashdroid.ui.RingSegment;
import io.github.afsenovilla.ashdroid.ui.TouchPrefs;
import io.github.afsenovilla.ashdroid.ui.UiMotion;
import io.github.afsenovilla.ashdroid.ui.JourneyChrome;
import io.github.afsenovilla.ashdroid.ui.ContinueChrome;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

public final class DsMenuView extends View {
    private static final int BLUE = KantoTheme.BLUE;
    private static final int EDGE = KantoTheme.MUTED;
    private static final int INK = KantoTheme.INK;
    private static final int RED = KantoTheme.RED;
    private int allyPage;
    private boolean ambientScheduled;
    private final Runnable ambientTick;
    private boolean awake;
    private int boostPercent;
    private boolean busy;
    private final FusionChrome chrome;
    private final LinearGradient[] commandTints;
    private int detailSide;
    private String diagnostic;
    private String edition;
    private boolean exitConfirm;
    private boolean titleConfirm;
    private long lastSavedAt;
    private final KantoMenu cards;
    private final JourneyChrome journey;
    private final ContinueChrome continuation;
    private boolean loadOptions;
    private int extraPage;
    private int fitMode;
    private final Typeface font;
    private long frameTime;
    private boolean gameMenu;
    private final BattleSymbols glyphs;
    private final Matrix gradientMatrix;
    private boolean guide;
    private final ArrayList<Hit> hits;
    private int hover;
    private boolean infoOpen;
    private int infoTab;
    private int keyFocus;
    private boolean keyboardController;
    private int keyboardTab;
    private final PokemonTypography labels;
    private BattleDetails lastBattle;
    private boolean launching;
    private Listener listener;
    private long loadElapsed;
    private String loadStage;
    private boolean loading;
    private boolean localController;
    private int matchupPage;
    private int maxVolume;
    private boolean moreOpen;
    private int moveDetail;
    private final Map<String, LinearGradient> moveTints;
    private boolean muted;
    private boolean nativeMenuOpen;
    private String nativePageFocus;
    private int opponentPage;
    private boolean opponentStats = true;
    private final Paint p;
    private int page;
    private int pointer;
    private int pressed;
    private final Map<String, RingSegment> ringCache;
    private final RectF rippleBounds;
    private long rippleStart;
    private KantoMenu.Segment rippleSegment;
    private float scale;
    private long sceneStart;
    private final Path selectionArrow;
    private boolean speedAvailable;
    private int speedPercent;
    private DsMenuState state;
    private final SharedPreferences.OnSharedPreferenceChangeListener styleListener;
    private boolean symbols;
    private int toolsPage;
    private boolean upper;
    private int volume;
    private float swipeStartX,swipeStartY;
    private boolean listTouch,swiping;
    private String swipeContext="";

    public interface Listener {
        void command(String str, String str2);

        Bitmap icon(String str);
    }

    public void loadingState(String str, long j, boolean z) {
        this.loadStage = str;
        this.loadElapsed = j;
        this.launching = z;
        invalidate();
    }

    private BattleDetails battleData() {
        return (this.state.battle.allies.isEmpty() && this.state.battle.opponents.isEmpty()) ? this.lastBattle : this.state.battle;
    }

    public void toolSettings(int i, int i2, int i3, boolean z, boolean z2) {
        this.boostPercent = i;
        this.volume = i2;
        this.maxVolume = Math.max(1, i3);
        this.muted = z;
        this.awake = z2;
        invalidate();
    }

    void styleChanged(SharedPreferences sharedPreferences, String str) {
        UiMotion.read(getContext());
        restartAmbient();
        invalidate();
    }

    void animateFrame() {
        this.ambientScheduled = false;
        if (canAnimate()) {
            invalidate();
            scheduleAmbient();
        }
    }

    private boolean canAnimate() {
        return isAttachedToWindow() && isShown() && getWindowVisibility() == 0 && UiMotion.enabled();
    }

    private void scheduleAmbient() {
        if (this.ambientScheduled || !canAnimate()) {
            return;
        }
        this.ambientScheduled = true;
        postDelayed(this.ambientTick, UiMotion.interval());
    }

    private void restartAmbient() {
        removeCallbacks(this.ambientTick);
        this.ambientScheduled = false;
        scheduleAmbient();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        UiMotion.read(getContext());
        getContext().getSharedPreferences(UiMotion.PREFS, 0).registerOnSharedPreferenceChangeListener(this.styleListener);
        restartAmbient();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(this.ambientTick);
        this.ambientScheduled = false;
        getContext().getSharedPreferences(UiMotion.PREFS, 0).unregisterOnSharedPreferenceChangeListener(this.styleListener);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int i) {
        super.onWindowVisibilityChanged(i);
        if (this.ambientTick != null) {
            restartAmbient();
        }
    }

    @Override
    public void onVisibilityAggregated(boolean z) {
        super.onVisibilityAggregated(z);
        if (this.ambientTick != null) {
            restartAmbient();
        }
    }

    public void opponentDetails(boolean z) {
        this.opponentStats = z;
        invalidate();
    }

    private static final class Hit {
        final String arg;
        final boolean circular;
        final boolean enabled;
        final float focusX;
        float focusY;
        float offsetY;
        final String op;
        final RectF r;
        final RingSegment segment;
        final KantoMenu.Segment cardSegment;

        Hit(RectF rectF, String str, String str2, boolean z) {
            this(rectF, str, str2, z, false);
        }

        Hit(RectF rectF, String str, String str2, boolean z, boolean z2) {
            this.segment = null;
            this.cardSegment = null;
            this.focusX = rectF.centerX();
            this.focusY = rectF.centerY();
            this.circular = z2;
            this.r = rectF;
            this.op = str;
            this.arg = str2;
            this.enabled = z;
        }

        Hit(RingSegment ringSegment, String str, String str2, boolean z) {
            this.segment = ringSegment;
            this.cardSegment = null;
            this.r = new RectF(ringSegment.bounds);
            this.op = str;
            this.arg = str2;
            this.enabled = z;
            this.circular = false;
            this.focusX = ringSegment.focusX;
            this.focusY = ringSegment.focusY;
        }

        Hit(KantoMenu.Segment shape, String operation, String argument, boolean enabled) {
            segment = null; cardSegment = shape; circular = false;
            r = new RectF(shape.bounds); focusX = shape.focusX; focusY = shape.focusY;
            op = operation; arg = argument; this.enabled = enabled;
        }

        boolean contains(float f, float f2) {
            if (cardSegment != null) return cardSegment.contains(f, f2-offsetY);
            RingSegment ringSegment = this.segment;
            if (ringSegment != null) {
                return ringSegment.contains(f, f2-offsetY);
            }
            if (!this.r.contains(f, f2)) {
                return false;
            }
            if (!this.circular) {
                return true;
            }
            float fCenterX = (f - this.r.centerX()) / (this.r.width() / 2.0f);
            float fCenterY = (f2 - this.r.centerY()) / (this.r.height() / 2.0f);
            return (fCenterX * fCenterX) + (fCenterY * fCenterY) <= 1.0f;
        }
    }

    public DsMenuView(Context context) {
        super(context);
        Typeface typefaceCreate;
        this.nativePageFocus = "";
        this.moveTints = new LinkedHashMap();
        this.chrome = new FusionChrome();
        this.cards = new KantoMenu(context);
        this.journey = new JourneyChrome(context);
        this.continuation = new ContinueChrome(context);
        KantoArt.load(context);
        this.glyphs = new BattleSymbols();
        this.lastBattle = new BattleDetails(new String[0], 0);
        this.loadStage = "Starting the game runtime";
        this.moveDetail = -1;
        this.boostPercent = 200;
        this.maxVolume = 1;
        this.styleListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
            @Override
            public final void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
                DsMenuView.this.styleChanged(sharedPreferences, str);
            }
        };
        this.ambientTick = new Runnable() {
            @Override
            public final void run() {
                DsMenuView.this.animateFrame();
            }
        };
        this.p = new Paint();
        this.gradientMatrix = new Matrix();
        this.selectionArrow = new Path();
        this.commandTints = new LinearGradient[]{new LinearGradient(0,0,0,1,0xffffe1b8,0xfff7c975,Shader.TileMode.CLAMP),new LinearGradient(0,0,0,1,0xffe9f4db,0xffbddb99,Shader.TileMode.CLAMP),new LinearGradient(0,0,0,1,0xffe4eefb,0xffa9c6ed,Shader.TileMode.CLAMP),new LinearGradient(0,0,0,1,0xffffe5dd,0xffeaa99b,Shader.TileMode.CLAMP)};
        this.rippleBounds = new RectF();
        this.rippleStart = -1000L;
        this.sceneStart = -1000L;
        this.hits = new ArrayList<>();
        this.ringCache = new LinkedHashMap();
        this.state = DsMenuState.idle();
        this.scale = 1.0f;
        this.pressed = -1;
        this.hover = -1;
        this.pointer = -1;
        this.upper = true;
        this.speedPercent = 100;
        this.diagnostic = "Start or load a game to connect the menus";
        this.edition = "POKÉFUSIONDS";
        try {
            typefaceCreate = Typeface.create("sans-serif-condensed", 1);
        } catch (RuntimeException unused) {
            typefaceCreate = Typeface.MONOSPACE;
        }
        this.font = typefaceCreate;
        this.labels = new PokemonTypography(context);
        UiMotion.read(context);
        setClickable(true);
        setFocusable(false);
    }

    public void listener(Listener listener) {
        this.listener = listener;
    }

    public void edition(String str) {
        this.edition = str;
        invalidate();
    }

    public boolean naming() {
        return this.state.mode.equals("name");
    }

    public void diagnostics(String str) {
        this.diagnostic = str;
        invalidate();
    }

    public void runtimeSettings(int i, int i2, boolean z) {
        this.speedPercent = i;
        this.fitMode = i2;
        this.speedAvailable = z;
        invalidate();
    }

    public void busy(boolean z) {
        this.busy = z;
        invalidate();
    }

    public void loading(boolean z) {
        this.loading = z;
        invalidate();
    }

    private static boolean rootPair(String str, String str2) {
        return (str.equals("field") || str.equals("menu")) && (str2.equals("field") || str2.equals("menu"));
    }

    public void update(DsMenuState dsMenuState) {
        if(dsMenuState.mode.equals("load")&&(!state.mode.equals("load")||!state.context.equals(dsMenuState.context)||state.number(0,-1)!=dsMenuState.number(0,-1))) {
            loadOptions=dsMenuState.number(0,0)>0;page=Math.max(0,dsMenuState.number(0,0)-1)/6;
        }
        for (String field : dsMenuState.fields) if (field.startsWith("LAST_SAVE|")) {
            try { lastSavedAt = Long.parseLong(field.substring(10)) * 1000L; }
            catch (NumberFormatException ignored) { }
        }
        if(dsMenuState.mode.equals("menu"))this.nativeMenuOpen=true;
        if (dsMenuState.mode.equals("field") && !this.state.context.equals(dsMenuState.context)) {
            this.nativeMenuOpen = false;
        }
        if (!this.state.context.equals(dsMenuState.context) || !this.state.mode.equals(dsMenuState.mode)) {
            this.infoOpen = false;
            this.opponentPage = 0;
            this.infoTab = 0;
            this.moveDetail = -1;
            this.exitConfirm = false;
            this.titleConfirm = false;
            this.guide = false;
            this.moreOpen = false;
            this.gameMenu = false;
            if (!rootPair(this.state.mode, dsMenuState.mode)) {
                this.sceneStart = SystemClock.uptimeMillis();
            }
            this.hits.clear();
            this.hover = -1;
            this.pressed = -1;
            this.pointer = -1;
            this.page = 0;
            this.keyFocus = 0;
            this.detailSide = 0;
            this.matchupPage = 0;
            this.allyPage = 0;
            this.localController = false;
            this.busy = false;
        } else if (!Arrays.equals(this.state.fields, dsMenuState.fields)) {
            this.hits.clear();
            this.hover = -1;
            this.pressed = -1;
            this.pointer = -1;
        }
        if (!naming() && dsMenuState.mode.equals("name")) {
            this.upper = true;
            this.symbols = false;
            this.extraPage = 0;
            this.keyboardTab = 0;
        }
        if ((dsMenuState.mode.equals("menu") || dsMenuState.mode.equals("choices") || dsMenuState.mode.equals("prompt") || dsMenuState.mode.equals("load")) && (!this.state.context.equals(dsMenuState.context) || this.state.number(0, -1) != dsMenuState.number(0, -1))) {
            this.page = Math.max(0, dsMenuState.number(0, 0)-(dsMenuState.mode.equals("load")?1:0)) / (dsMenuState.mode.equals("menu") ? 7 : 6);
            if (dsMenuState.mode.equals("menu")) {
                int i = 0;
                for (int i2 = 1; i2 < dsMenuState.fields.length; i2++) {
                    if (!dsMenuState.fields[i2].startsWith("POKENAV|")) {
                        if (i2 - 1 == dsMenuState.number(0, -1)) {
                            this.page = i / 7;
                            break;
                        }
                        i++;
                    }
                }
            }
        }
        if (MenuNavigation.battle(dsMenuState.mode)) {
            if (!dsMenuState.battle.allies.isEmpty() || !dsMenuState.battle.opponents.isEmpty()) {
                this.lastBattle = dsMenuState.battle;
            }
        } else if (dsMenuState.mode.equals("field")) {
            this.lastBattle = new BattleDetails(new String[0], 0);
        }
        this.state = dsMenuState;
        updateMenuDescription();
        invalidate();
    }

    private void updateMenuDescription() {
        String description="PokéFusionDS "+state.mode+" menu";
        if(state.mode.equals("load"))description=loadOptions?"Game options. Back returns to Continue.":
            state.fields.length>4?"Continue. Down arrow opens game options.":"Continue";
        setContentDescription(description);
    }

    private void rect(Canvas canvas, RectF rectF, int i, float f) {
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(i);
        this.p.setAntiAlias(true);
        canvas.drawRoundRect(rectF, f, f, this.p);
    }

    private void text(Canvas canvas, String str, float f, float f2, float f3, int i, boolean z) {
        this.p.setTypeface(this.font);
        this.p.setTextSize(f3);
        this.p.setColor(KantoTheme.text(i));
        this.p.setAntiAlias(true);
        this.p.setTextAlign(z ? Paint.Align.CENTER : Paint.Align.LEFT);
        canvas.drawText(str, f, f2, this.p);
    }

    private void fitText(Canvas canvas, String str, float f, float f2, float f3, float f4, int i) {
        this.p.setTypeface(this.font);
        this.p.setTextSize(f3);
        if (this.p.measureText(str) > f4) {
            while (str.length() > 1 && this.p.measureText(str + "…") > f4) {
                str = str.substring(0, str.length() - 1);
            }
            str = str + "…";
        }
        text(canvas, str, f, f2, f3, i, true);
    }

    private void gradient(Canvas canvas, RectF rectF, LinearGradient linearGradient, float f) {
        this.gradientMatrix.setScale(rectF.width(), rectF.height());
        this.gradientMatrix.postTranslate(rectF.left, rectF.top);
        linearGradient.setLocalMatrix(this.gradientMatrix);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setAlpha(255);
        this.p.setAntiAlias(true);
        this.p.setShader(linearGradient);
        canvas.drawRoundRect(rectF, f, f, this.p);
        this.p.setShader(null);
    }

    private void frame(Canvas canvas, RectF rectF, boolean z, boolean z2) {
        int i = this.pressed;
        this.chrome.panel(canvas, rectF, z, z2, i >= 0 && i < this.hits.size() && this.hits.get(this.pressed).r.equals(rectF), -10030374, this.frameTime);
    }

    private void motion(Canvas canvas) {
        if (UiMotion.enabled()) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            float f = (jUptimeMillis - this.rippleStart) / 220.0f;
            if (f >= 0.0f && f < 1.0f) {
                canvas.save();
                canvas.clipRect(this.rippleBounds);
                this.p.setColor(-13914428);
                this.p.setAlpha((int) ((1.0f - f) * 45.0f));
                this.p.setStyle(Paint.Style.FILL);
                canvas.drawCircle(this.rippleBounds.centerX(), this.rippleBounds.centerY(), this.rippleBounds.width() * 0.7f * f, this.p);
                this.p.setAlpha(255);
                canvas.restore();
                postInvalidateOnAnimation();
            }
            float f2 = (jUptimeMillis - this.sceneStart) / 260.0f;
            if (f2 < 0.0f || f2 >= 1.0f) {
                return;
            }
            postInvalidateOnAnimation();
        }
    }

    private boolean radialBattle() {
        return this.state.mode.equals("battle") && this.state.fields.length == 7 && this.state.number(2, 0) <= 2;
    }

    private boolean active(int i, int i2) {
        int i3 = this.pressed;
        if (i3 >= 0 || (i3 = this.hover) >= 0) {
            i2 = i3;
        } else if (((this.gameMenu || this.titleConfirm || this.moreOpen || this.infoOpen || ((this.nativeMenuOpen && this.state.mode.equals("menu")) || this.state.mode.equals("companion") || radialBattle())) && this.localController) || (naming() && this.keyboardController)) {
            i2 = this.keyFocus;
        }
        return i == i2;
    }

    private void button(Canvas canvas, RectF rectF, String str, String str2, String str3, boolean z, int i) {
        int i2;
        int size = this.hits.size();
        this.hits.add(new Hit(rectF, str2, str3, z));
        if(naming())i2=state.keyboard!=null&&state.keyboard.focused(str2,str3)?size:-1;
        else i2=i;
        boolean z2 = false;
        frame(canvas, rectF, active(size, i2), z || (this.busy && !str2.equals("runtime-speed")));
        float fMin = Math.min(rectF.height() * 0.72f, Math.min(14.0f, ((rectF.width() - 10.0f) / Math.max(1, str.length())) * 1.65f));
        if (naming()) {
            text(canvas, str, rectF.centerX(), rectF.centerY() + (0.33f * fMin), fMin, z ? -1181953 : -4271116, true);
            return;
        }
        PokemonTypography pokemonTypography = this.labels;
        float fMin2 = Math.min(13.0f, fMin);
        if (z || (this.busy && !str2.equals("runtime-speed"))) {
            z2 = true;
        }
        pokemonTypography.label(canvas, str, rectF, fMin2, z2, false);
    }

    private void ball(Canvas canvas, float f, float f2, float f3) {
        this.p.setColor(-1181953);
        canvas.drawCircle(f, f2, f3, this.p);
        this.p.setColor(-1);
        canvas.drawCircle(f, f2, f3 - 1.0f, this.p);
        this.p.setColor(-40578);
        float f4 = f - f3;
        float f5 = f + f3;
        canvas.drawArc(f4 + 1.0f, (f2 - f3) + 1.0f, f5 - 1.0f, (f2 + f3) - 1.0f, 180.0f, 180.0f, true, this.p);
        rect(canvas, new RectF(f4, f2 - 1.0f, f5, 2.0f + f2), -1181953, 0.0f);
        this.p.setColor(-1181953);
        canvas.drawCircle(f, f2, 0.32f * f3, this.p);
        this.p.setColor(-1);
        canvas.drawCircle(f, f2, 0.18f * f3, this.p);
    }

    private void icon(Canvas canvas,String id,float x,float y,float size,boolean enabled) {
        if(AnimeIcons.contains(id)){chrome.icon(canvas,id,x,y,size,enabled);return;}
        Bitmap image=listener==null?null:listener.icon(id);
        if(image!=null&&!image.isRecycled()) {
            p.setShader(null);p.setColor(Color.WHITE);p.setAlpha(enabled?255:140);p.setFilterBitmap(false);
            int width=image.getWidth()>=image.getHeight()*2?image.getHeight():image.getWidth();
            canvas.drawBitmap(image,new Rect(0,0,width,image.getHeight()),new RectF(x-size/2,y-size/2,x+size/2,y+size/2),p);p.setAlpha(255);
        }else chrome.artwork(canvas,"MENU",x,y,size,enabled,frameTime,255);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);hits.clear();frameTime=UiMotion.enabled()?SystemClock.uptimeMillis():0L;
        scale=Math.max(.01f,Math.min(getWidth()/360f,getHeight()/240f));int saved=c.save();
        try {
            c.scale(scale,scale);float w=getWidth()/scale,h=getHeight()/scale;
            boolean menuRoot = (state.mode.equals("field") || radialBattle() || state.mode.equals("battle_wait"))
                    && !gameMenu && !infoOpen && !exitConfirm && !loading && !launching;
            if (menuRoot || titleConfirm) {
                cards.background(c,w,h);
                if (state.mode.equals("field") || titleConfirm) home(c,w,h);
                else battleCommands(c,w,h,state.mode.equals("battle_wait") ? new String[]{"Fight","Bag","Pokémon","Run"}
                        : Arrays.copyOfRange(state.fields,3,7),state.number(0,-1),!busy&&!state.mode.equals("battle_wait"),state.number(2,0)==1);
                if (titleConfirm) titleDialog(c,w,h);
                return;
            }
            chrome.background(c,w,h,frameTime);
            if(state.mode.equals("load")&&!gameMenu&&!loading&&!launching){loadMenu(c,w,h);motion(c);return;}
            if(state.mode.equals("idle")&&!gameMenu&&!loading&&!launching) {
                cards.background(c,w,h);KantoMenu.Segment shape=continuation.layout(w,h);
                hits.add(new Hit(shape,"input","confirm",!busy));continuation.draw(c,w,h,"Continue",!busy,false,pressed==0,frameTime);return;
            }
            // Reclaim the former banner while preserving the page's bottom controls.
            int content=c.save();c.translate(0,-28);float pageHeight=h+28;
            if(gameMenu||exitConfirm)gameMenu(c,w,pageHeight);
            else if((loading||launching)&&!infoOpen)loadingPanel(c,w,pageHeight);
            else if(infoOpen&&MenuNavigation.battle(state.mode))battleDetails(c,w,pageHeight);
            else if(naming())keyboard(c,w,pageHeight);
            else if(state.mode.equals("pokedex")||state.mode.equals("dex-entry"))pokedex(c,w,pageHeight);
            else if(state.mode.equals("quests"))quests(c,w,pageHeight);
            else if(state.mode.equals("trainer"))trainer(c,w,pageHeight);
            else if(state.mode.equals("party"))party(c,w,pageHeight);
            else if(state.mode.equals("bag"))bag(c,w,pageHeight);
            else if(state.mode.equals("choices")||state.mode.equals("prompt"))choices(c,w,pageHeight);
            else if(state.mode.equals("settings"))settings(c,w,pageHeight);
            else if(MenuNavigation.battle(state.mode))battle(c,w,pageHeight);
            else if(state.mode.equals("menu"))nativeMenu(c,w,pageHeight);
            else if(state.mode.equals("field")||state.mode.equals("menu"))home(c,w,pageHeight);
            else {
                ball(c,w/2,pageHeight*.32f,19);text(c,"YOUR ADVENTURE",w/2,pageHeight*.48f,17,BLUE,true);
                String[] lines=diagnostic.split("\n");for(int i=0;i<Math.min(3,lines.length);i++)fitText(c,lines[i],w/2,pageHeight*.48f+18+i*14,10,w-45,INK);
                button(c,new RectF(20,pageHeight-62,w-20,pageHeight-30),"CONTINUE","input","confirm",true,-1);
            }
            c.restoreToCount(content);
            for(Hit hit:hits){hit.r.offset(0,-28);hit.focusY-=28;hit.offsetY-=28;}
            navigation(c,w,h);motion(c);
        } finally {c.restoreToCount(saved);}
    }

    private void navigation(Canvas c,float w,float h) {
        if(launching||loading||(state.mode.equals("prompt")&&!MenuNavigation.canBack(state)))return;
        if(naming()||exitConfirm)return; // These pages own their confirmation/cancellation controls.
        String back=gameMenu?(guide?"guide-close":"tools-close"):moreOpen?"more-close":infoOpen?(moveDetail>=0?"move-list":"local-close"):"back";
        String label=infoOpen&&moveDetail>=0?"Back to Info":"Back";
        boolean canBack=gameMenu||moreOpen||infoOpen||MenuNavigation.canBack(state);
        float gap=5,margin=16,width=(w-margin*2-gap*2)/3;
        button(c,new RectF(margin,h-25,margin+width,h-6),label,back,"",canBack&&!busy,-1);
        boolean battleInfo=MenuNavigation.battle(state.mode)&&!infoOpen&&!gameMenu;
        button(c,new RectF(margin+width+gap,h-25,margin+2*width+gap,h-6),battleInfo?"Info":"Home",battleInfo?"local-info":"home","",infoOpen||MenuNavigation.root(state)||MenuNavigation.canBack(state)||battleInfo,-1);
        if(!gameMenu)button(c,new RectF(margin+2*(width+gap),h-25,w-margin,h-6),"App Options","game-menu","",!state.mode.equals("idle")&&!(state.mode.equals("prompt")&&!MenuNavigation.canBack(state)),-1);
        else fitText(c,"Game stays active",margin+2.5f*width+2*gap,h-12,7,width,EDGE);
    }

    private void wrap(Canvas canvas, String str, float f, float f2, float f3, float f4, int i, int i2) {
        int iLastIndexOf;
        String strTrim = str == null ? "" : str.trim();
        this.p.setTypeface(this.font);
        this.p.setTextSize(f4);
        int i3 = 0;
        while (i3 < i && !strTrim.isEmpty()) {
            int iBreakText = this.p.breakText(strTrim, true, f3, null);
            if (iBreakText < 1) {
                return;
            }
            if (iBreakText < strTrim.length() && (iLastIndexOf = strTrim.lastIndexOf(32, iBreakText)) > iBreakText / 2) {
                iBreakText = iLastIndexOf;
            }
            String strSubstring = strTrim.substring(0, iBreakText);
            String strTrim2 = strTrim.substring(iBreakText).trim();
            if (i3 == i - 1 && !strTrim2.isEmpty()) {
                strSubstring = strSubstring.substring(0, Math.max(0, strSubstring.length() - 2)) + "…";
            }
            text(canvas, strSubstring, f, f2 + (i3 * (3.0f + f4)), f4, i2, false);
            i3++;
            strTrim = strTrim2;
        }
    }

    private void battleDetails(Canvas c,float w,float h) {
        BattleDetails data=battleData();allyPage=Math.min(allyPage,Math.max(0,data.allies.size()-1));opponentPage=Math.min(opponentPage,Math.max(0,data.opponents.size()-1));
        BattleDetails.Opponent ally=data.allies.isEmpty()?null:data.allies.get(allyPage);
        BattleDetails.Opponent foe=opponentStats&&!data.opponents.isEmpty()?data.opponents.get(opponentPage):null;
        float mid=w/2,leftEnd=mid-3,rightStart=mid+3,rightEnd=w-20;
        infoHeader(c,new RectF(20,39,leftEnd,65),ally,"YOUR SIDE","ally-page",data.allies.size());
        infoHeader(c,new RectF(rightStart,39,rightEnd,65),foe,"OPPONENT","info-page",opponentStats?data.opponents.size():0);
        String[] tabs={"STATS","MOVES","ABILITIES","SYMBOL KEY"};
        for(int i=0;i<4;i++)button(c,new RectF(20+i*(w-40)/4,68,17+(i+1)*(w-40)/4,85),tabs[i],"info-tab",""+i,true,infoTab==i?hits.size():-1);
        BattleDetails.Opponent selected=detailSide==0?ally:foe;
        boolean detail=infoTab==1&&moveDetail>=0&&selected!=null&&moveDetail<selected.moves.size();
        if(infoTab==3)battleKey(c,w,h);
        else if(detail){
            BattleDetails.Move move=selected.moves.get(moveDetail);
            glyphs.type(c,move.field(4),37,101,20);fitText(c,move.field(3),mid+8,104,15,w-100,INK);
            fitText(c,"PP "+known(move.field(5))+"/"+known(move.field(6))+"   POWER "+known(move.field(7))+"   ACC "+known(move.field(8)),mid,122,9,w-50,BLUE);
            String category=move.field(9).equals("0")?"PHYSICAL":move.field(9).equals("1")?"SPECIAL":"STATUS";
            fitText(c,category+" · Priority "+known(move.field(10)),mid,136,8,w-50,EDGE);
            wrap(c,known(move.field(11)),28,152,w-56,9,Math.max(1,(int)((h-204)/12)),INK);
        }else for(int side=0;side<2;side++){
            BattleDetails.Opponent mon=side==0?ally:foe;
            RectF card=new RectF(side==0?20:rightStart,89,side==0?leftEnd:rightEnd,h-66);
            chrome.panel(c,card,false,true,false,side==0?BLUE:RED,frameTime);
            if(mon==null){wrap(c,"No active battle data",card.left+8,card.top+20,card.width()-16,8,3,EDGE);continue;}
            if(infoTab==0)infoStats(c,card,mon);
            else if(infoTab==1){
                float row=Math.min(45,(card.height()-9)/4);
                if(mon.moves.isEmpty())wrap(c,"Move information unavailable",card.left+8,card.top+20,card.width()-16,8,3,EDGE);
                for(int i=0;i<mon.moves.size();i++){
                    BattleDetails.Move move=mon.moves.get(i);RectF box=new RectF(card.left+4,card.top+4+i*row,card.right-4,card.top+(i+1)*row);
                    moveFrame(c,box,move.field(4),false,true);hits.add(new Hit(box,"info-move",side+":"+i,true));
                    glyphs.type(c,move.field(4),box.left+12,box.centerY(),Math.min(18,row*.6f));
                    fitText(c,move.field(3),box.centerX()+8,box.centerY()-2,Math.min(11,row*.36f),box.width()-39,INK);
                    fitText(c,"PP "+known(move.field(5))+"/"+known(move.field(6)),box.centerX()+8,box.centerY()+Math.min(8,row*.32f),Math.min(7,row*.28f),box.width()-39,BLUE);
                }
            }else{
                fitText(c,known(mon.field(12)),card.centerX(),card.top+15,11,card.width()-14,BLUE);
                fitText(c,mon.abilityActive().equals("false")?"Ability suppressed":"Ability",card.centerX(),card.top+26,7,card.width()-14,EDGE);
                wrap(c,known(mon.abilityDescription()),card.left+8,card.top+39,card.width()-16,7.5f,Math.max(1,(int)((card.height()-50)/10.5f)),INK);
                fitText(c,"Held item: "+known(mon.heldItem()),card.centerX(),card.bottom-9,8,card.width()-15,EDGE);
            }
        }
        if(state.battle.allies.isEmpty()&&state.battle.opponents.isEmpty())fitText(c,"Last battle snapshot · waiting for game update",mid,h-34,6,w-40,EDGE);
    }

    private void battleKey(Canvas canvas, float f, float f2) {
        this.chrome.panel(canvas, new RectF(20.0f, 99.0f, f - 20.0f, f2 - 59.0f), false, true, false, -10030374, this.frameTime);
        String[] strArr = {"4", "2", "1", "0.5", "0"};
        String[] strArr2 = {"4× effective", "2× effective", "Regular · no marker", "Not very effective", "No effect"};
        float fMin = Math.min(22.0f, (f2 - 176.0f) / 5.0f);
        for (int i = 0; i < 5; i++) {
            float f3 = (i * fMin) + 110.0f;
            this.glyphs.effectiveness(canvas, strArr[i], 38.0f, f3 - 3.0f, 8.0f);
            text(canvas, strArr2[i], 53.0f, f3, 9.0f, -1181953, false);
        }
        String[] strArr3 = {"BURN", "POISON", "TOXIC", "PARALYSIS", "SLEEP", "FROZEN"};
        for (int i2 = 0; i2 < 6; i2++) {
            this.glyphs.status(canvas, strArr3[i2], (f - 138.0f) + ((i2 % 2) * 53), ((i2 / 2) * 18) + 110, 11.0f);
        }
        float f4 = f2 - 80.0f;
        this.glyphs.stage(canvas, "2", f - 130.0f, f4, 7.0f);
        float f5 = f2 - 77.0f;
        text(canvas, "Buff", f - 102.0f, f5, 8.0f, -1181953, false);
        this.glyphs.stage(canvas, "-1", f - 76.0f, f4, 7.0f);
        text(canvas, "Debuff", f - 52.0f, f5, 8.0f, -1181953, false);
        fitText(canvas, "Type matchup · abilities, accuracy and move rules can change the outcome", f / 2.0f, f2 - 65.0f, 7.0f, f - 55.0f, -4271116);
    }

    private void infoHeader(Canvas canvas, RectF rectF, BattleDetails.Opponent opponent, String str, String str2, int i) {
        this.chrome.panel(canvas, rectF, false, true, false, str.equals("YOUR SIDE") ? -10030374 : -40578, this.frameTime);
        text(canvas, str + (i > 1 ? " · TAP TO CYCLE" : ""), rectF.centerX(), rectF.top + 8.0f, 6.0f, -4271116, true);
        if (opponent != null) {
            icon(canvas, opponent.sprite().isEmpty() ? "POKEMON" : opponent.sprite(), rectF.left + 14.0f, rectF.centerY() + 2.0f, 22.0f, true);
            fitText(canvas, opponent.field(1) + " · " + opponent.field(2), rectF.centerX() + 10.0f, rectF.top + 21.0f, 10.0f, rectF.width() - 36.0f, -1181953);
        } else {
            fitText(canvas, "No active data", rectF.centerX(), rectF.top + 21.0f, 10.0f, rectF.width() - 12.0f, -4271116);
        }
        if (i > 1) {
            this.hits.add(new Hit(rectF, str2, "", true));
        }
    }

    private void infoStats(Canvas canvas, RectF rectF, BattleDetails.Opponent opponent) {
        text(canvas, "HP " + known(opponent.field(3)) + " / " + known(opponent.field(4)), rectF.left + 8.0f, rectF.top + 12.0f, 8.0f, -1181953, false);
        float fMax = Math.max(0.0f, Math.min(1.0f, (float) parse(opponent.field(3), 0) / Math.max(1, parse(opponent.field(4), 1))));
        rect(canvas, new RectF(rectF.left + 8.0f, rectF.top + 17.0f, rectF.right - 8.0f, rectF.top + 20.0f), -15588034, 2.0f);
        rect(canvas, new RectF(rectF.left + 8.0f, rectF.top + 17.0f, rectF.left + 8.0f + ((rectF.width() - 16.0f) * fMax), rectF.top + 20.0f), fMax > 0.5f ? BattleSymbols.GREEN : fMax > 0.2f ? BattleSymbols.YELLOW : -40578, 2.0f);
        this.glyphs.status(canvas, opponent.status(), rectF.left + 8.0f, rectF.top + 25.0f, 9.0f);
        String[] strArrTypes = opponent.types();
        for (int i = 0; i < strArrTypes.length; i++) {
            this.glyphs.type(canvas, strArrTypes[i], (rectF.right - 13.0f) - (i * 20), rectF.top + 25.0f, 17.0f);
        }
        float f = 6.0f;
        float fMin = Math.min(23.0f, (rectF.height() - 39.0f) / 6.0f);
        int i2 = 0;
        while (i2 < 5) {
            float f2 = rectF.top + 37.0f + (i2 * fMin);
            String str = BattleDetails.STATS[i2];
            float f3 = rectF.left + 8.0f;
            float f4 = fMin < 10.0f ? f : 9.0f;
            int i3 = i2;
            text(canvas, str, f3, f2, f4, -4271116, false);
            text(canvas, known(opponent.field(i3 + 6)), rectF.left + (rectF.width() * 0.48f), f2, fMin < 10.0f ? 7.0f : 11.0f, -1181953, false);
            this.glyphs.stage(canvas, opponent.stage(i3), rectF.right - 27.0f, f2 - 2.0f, fMin < 10.0f ? 4.5f : 6.0f);
            i2 = i3 + 1;
            f = 6.0f;
        }
        float f5 = rectF.top + 37.0f + (fMin * 5.0f);
        text(canvas, "ACC", rectF.left + 8.0f, f5, 6.0f, -4271116, false);
        float f6 = f5 - 2.0f;
        this.glyphs.stage(canvas, opponent.stage(5), 33.0f + rectF.left, f6, 4.5f);
        text(canvas, "EVA", rectF.centerX() + 2.0f, f5, 6.0f, -4271116, false);
        this.glyphs.stage(canvas, opponent.stage(6), rectF.right - 25.0f, f6, 4.5f);
    }

    private boolean available(String str) {
        for (String str2 : this.state.fields) {
            if (str2.startsWith(str + "|")) {
                return this.state.mode.equals("field");
            }
        }
        return false;
    }

    private void toolCard(Canvas canvas, RectF rectF, String str, String str2, String str3, String str4, boolean z) {
        toolCard(canvas, rectF, str, str2, str3, str4, z, AnimeIcons.action(str3, str4));
    }

    private void toolCard(Canvas canvas, RectF rectF, String str, String str2, String str3, String str4, boolean z, String str5) {
        String str6;
        int iMenuColor;
        int size = this.hits.size();
        this.hits.add(new Hit(rectF, str3, str4, z));
        if (this.nativeMenuOpen && this.state.mode.equals("menu") && str3.equals("choose")) {
            str6 = str5;
            iMenuColor = menuColor(str6);
        } else {
            str6 = str5;
            if (str3.equals("tools-exit")) {
                iMenuColor = -1550986;
            } else if (str3.equals("tools-close")) {
                iMenuColor = -11610181;
            } else if (str3.contains("speed") || str3.contains("boost")) {
                iMenuColor = -40578;
            } else if (str3.contains("fit") || str3.contains("awake")) {
                iMenuColor = FusionChrome.GOLD;
            } else {
                iMenuColor = (str3.contains("volume") || str3.contains("mute")) ? -8144897 : -10030374;
            }
        }
        if(gameMenu) {String[] hues={"POKEMON","POKEDEX","APP_OPTIONS","INFO","PLAYER","BAG"};iMenuColor=KantoMenu.color(hues[(size%6)]);}
        int i = iMenuColor;
        FusionChrome fusionChrome = this.chrome;
        int i2 = -1;
        if (this.nativeMenuOpen && this.state.mode.equals("menu") && str3.equals("choose") && str4.equals("" + this.state.number(0, -1))) {
            i2 = size;
        }
        fusionChrome.panel(canvas, rectF, active(size, i2), z, this.pressed == size, i, this.frameTime);
        int iSave = canvas.save();
        float artSize=Math.min(42,rectF.height()-10);
        RectF artBox=new RectF(rectF.left+5,rectF.centerY()-artSize/2,rectF.left+5+artSize,rectF.centerY()+artSize/2);
        canvas.clipRect(artBox);
        this.chrome.artwork(canvas, AnimeIcons.contains(str5) ? str6 : "MENU", artBox.centerX(), artBox.centerY(), artSize*.93f, z, this.frameTime, 255);
        canvas.restoreToCount(iSave);
        RectF words=new RectF(artBox.right+5,rectF.top+3,rectF.right-5,str2.isEmpty()?rectF.bottom-3:rectF.bottom-13);
        int textSave=canvas.save();canvas.clipRect(words);
        this.labels.label(canvas,str,words,rectF.height()>=60?14:11,z,true);
        canvas.restoreToCount(textSave);
        fitText(canvas,str2,(artBox.right+5+rectF.right-5)/2,rectF.bottom-5,7,rectF.right-artBox.right-10,z?INK:EDGE);
    }

    private void gameMenu(Canvas canvas, float f, float f2) {
        float f3 = f / 2.0f;
        fitText(canvas, "APP OPTIONS", f3, 57.0f, 17.0f, f - 55.0f, -1181953);
        int i = 0;
        if (this.exitConfirm) {
            wrap(canvas, "Return to the launcher? Choose how to handle your current progress.", 25.0f, 82.0f, f - 50.0f, 12.0f, 2, -1181953);
            boolean zAvailable = available("SAVE_EXIT");
            if (!zAvailable) {
                fitText(canvas, "Save in the game first, or return to the overworld.", f3, f2 - 122.0f, 8.0f, f - 45.0f, -4271116);
            }
            float f4 = f - 23.0f;
            button(canvas, new RectF(23.0f, f2 - 116.0f, f4, f2 - 88.0f), "SAVE & EXIT", "save-exit", "", zAvailable && !this.busy, -1);
            button(canvas, new RectF(23.0f, f2 - 82.0f, f4, f2 - 55.0f), "EXIT WITHOUT SAVING", "exit-confirm", "", true, -1);
            button(canvas, new RectF(23.0f, f2 - 49.0f, f4, f2 - 29.0f), "CANCEL", "exit-cancel", "", true, -1);
            return;
        }
        if (this.guide) {
            String[] strArr = {"CONTROLLER GUIDE", "D-pad: move between these buttons", "A: select   B: close this panel", "L / R: change App Options pages", "Native game controls stay active on resume.", "Home returns through cancellable game menus.", "App Options changes no battle turn."};
            for (int i2 = 7; i < i2; i2 = i2) {
                fitText(canvas, strArr[i], f3, (i * 17) + 83, i == 0 ? 14.0f : 10.0f, f - 48.0f, i == 0 ? -10030374 : -1181953);
                i++;
            }
            return;
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add(new String[]{"Resume Game", "Close App Options and continue", "tools-close", "", "1"});
        arrayList.add(new String[]{"Return to Title", "Save before returning to the game title", "title-open", "", available("RETURN_TITLE")?"1":"0"});
        arrayList.add(new String[]{"Return to Launcher", "Save before leaving, or exit without saving", "tools-exit", "", "1"});
        String[][] strArr2 = new String[12][];
        String[] strArr3 = new String[3];
        strArr3[0] = "Fast-forward";
        strArr3[1] = this.speedPercent == 100 ? "OFF · Normal game speed" : "ON · " + (this.speedPercent / 100.0f) + "× game speed";
        strArr3[2] = "runtime-speed";
        strArr2[0] = strArr3;
        strArr2[1] = new String[]{"Fast-forward Speed", (this.boostPercent / 100.0f) + "× when fast-forward is on", "runtime-boost"};
        String[] strArr4 = new String[3];
        strArr4[0] = "Screen Size";
        strArr4[1] = this.fitMode == 1 ? "Fill display · stretched" : "Original proportions";
        strArr4[2] = "runtime-fit";
        strArr2[2] = strArr4;
        strArr2[3] = new String[]{"Menu Animation", UiMotion.label(getContext()), "runtime-motion"};
        String[] strArr5 = new String[3];
        strArr5[0] = "Button Sounds";
        strArr5[1] = TouchPrefs.get(getContext(), "sound") ? "ON" : "OFF";
        strArr5[2] = "runtime-sound";
        strArr2[4] = strArr5;
        String[] strArr6 = new String[3];
        strArr6[0] = "Touch Vibration";
        strArr6[1] = TouchPrefs.get(getContext(), "haptic") ? "ON" : "OFF";
        strArr6[2] = "runtime-haptic";
        strArr2[5] = strArr6;
        strArr2[6] = new String[]{"Volume Down", this.volume + " / " + this.maxVolume, "runtime-volume-down"};
        strArr2[7] = new String[]{"Volume Up", this.volume + " / " + this.maxVolume, "runtime-volume-up"};
        String[] strArr7 = new String[3];
        strArr7[0] = "Mute Audio";
        strArr7[1] = this.muted ? "MUTED" : "AUDIO ON";
        strArr7[2] = "runtime-mute";
        strArr2[8] = strArr7;
        String[] strArr8 = new String[3];
        strArr8[0] = "Keep Screen On";
        strArr8[1] = this.awake ? "ON · While playing" : "OFF · Android screen timeout";
        strArr8[2] = "runtime-awake";
        strArr2[9] = strArr8;
        strArr2[10] = new String[]{"Copy Error Report", "Copies diagnostics for troubleshooting", "runtime-diagnostics"};
        strArr2[11] = new String[]{"Controls", "How to navigate the bottom screen", "tools-guide"};
        for (int i3 = 0; i3 < 12; i3++) {
            String[] strArr9 = strArr2[i3];
            boolean z = !(strArr9[2].equals("runtime-speed") || strArr9[2].equals("runtime-boost")) || this.speedAvailable;
            String[] strArr10 = new String[5];
            strArr10[0] = strArr9[0];
            strArr10[1] = strArr9[1];
            strArr10[2] = strArr9[2];
            strArr10[3] = "";
            strArr10[4] = z ? "1" : "0";
            arrayList.add(strArr10);
        }
        int size = (arrayList.size() + 5) / 6;
        int iMin = Math.min(this.toolsPage, size - 1);
        this.toolsPage = iMin;
        int i4 = iMin * 6;
        int iMin2 = Math.min(6, arrayList.size() - i4);
        Object obj = "1";
        fitText(canvas, "PAGE " + (this.toolsPage + 1) + " OF " + size, f3, 70.0f, 10.0f, f - 45.0f, -10030374);
        float f5 = (f - 40.0f) / 2.0f;
        float fMax = (f2 - 139.0f) / Math.max(1, ((iMin2 + 2) - 1) / 2);
        int i5 = 0;
        while (i5 < iMin2) {
            String[] strArr11 = (String[]) arrayList.get(i4 + i5);
            int i6 = i5 % 2;
            int i7 = i5 / 2;
            Object obj2 = obj;
            toolCard(canvas, new RectF((i6 * f5) + 20.0f, (i7 * fMax) + 80.0f, ((i6 + 1) * f5) + 16.0f, ((i7 + 1) * fMax) + 76.0f), strArr11[0], strArr11[1], strArr11[2], strArr11[3], strArr11[4].equals(obj2));
            i5++;
            obj = obj2;
        }
        float f6 = f2 - 54.0f;
        float f7 = f2 - 30.0f;
        button(canvas, new RectF(20.0f, f6, 89.0f, f7), "PREV", "tools-page", "-1", this.toolsPage > 0, -1);
        button(canvas, new RectF(f - 89.0f, f6, f - 20.0f, f7), "NEXT", "tools-page", "1", this.toolsPage + 1 < size, -1);
    }

    private String known(String str) {
        return str.isEmpty() ? "—" : str;
    }

    private void orbButton(Canvas canvas, RectF rectF, String str, String str2, String str3, String str4, boolean z, int i, int i2) {
        int size = this.hits.size();
        this.hits.add(new Hit(rectF, str3, str4, z && (!this.busy || str3.equals("local-info")), true));
        this.chrome.orb(canvas, rectF, i2, active(size, i), z, this.pressed == size, this.frameTime);
        float fMin = Math.min(rectF.width(), rectF.height());
        Path path = new Path();
        path.addOval(rectF, Path.Direction.CW);
        int iSave = canvas.save();
        canvas.clipPath(path);
        this.chrome.artwork(canvas, str2, rectF.centerX(), rectF.centerY(), fMin * artScale(str2), z, this.frameTime, 195);
        canvas.restoreToCount(iSave);
        this.labels.label(canvas, str, new RectF(rectF.left + 5.0f, rectF.top + 7.0f, rectF.right - 5.0f, rectF.bottom - 7.0f), Math.min(str2.equals("FIGHT") ? 20.0f : 17.0f, fMin * 0.22f), z, true);
    }

    private float artScale(String str) {
        if (str.equals("POKEMON")) {
            return 1.32f;
        }
        if (str.equals("FIGHT")) {
            return 1.12f;
        }
        return str.equals("RUN") ? 1.0f : 1.14f;
    }

    private RectF circle(float f, float f2, float f3) {
        return new RectF(f - f3, f2 - f3, f + f3, f2 + f3);
    }

    private RingSegment ring(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        String str = f + ":" + f2 + ":" + f3 + ":" + f4 + ":" + f5 + ":" + f6 + ":" + f7;
        RingSegment ringSegment = this.ringCache.get(str);
        if (ringSegment != null) {
            return ringSegment;
        }
        RingSegment ringSegment2 = new RingSegment(f, f2, f3, f4, f5, f6, f7);
        if (this.ringCache.size() >= 64) {
            this.ringCache.clear();
        }
        this.ringCache.put(str, ringSegment2);
        return ringSegment2;
    }

    private int menuColor(String str) {
        str.hashCode();
        str.hashCode();
        switch (str) {
            case "PLAYER":
                return -12797971;
            case "OPTIONS":
                return -3905555;
            case "APP_OPTIONS":
                return -6982932;
            case "BAG":
                return -19154;
            case "RUN":
                return -15677222;
            case "MENU":
                return -1076147;
            case "SAVE":
                return -10255109;
            case "FIGHT":
                return -768149;
            case "POKEDEX":
                return -1224068;
            case "POKEMON":
                return -14561653;
            default:
                return -7639820;
        }
    }

    private void ringButton(Canvas canvas, RingSegment ringSegment, String str, String str2, String str3, String str4, boolean z, int i) {
        int size = this.hits.size();
        this.hits.add(new Hit(ringSegment, str3, str4, z && (!this.busy || str3.equals("local-info") || str3.equals("more-open"))));
        this.chrome.ring(canvas, ringSegment, menuColor(str2), active(size, i), z, this.pressed == size, this.frameTime);
        int iSave = canvas.save();
        canvas.clipPath(ringSegment.path);
        float fMin = Math.min(ringSegment.rx, ringSegment.ry) - ringSegment.inner;
        float fWidth = ringSegment.bounds.width();
        float fMin2 = Math.min(Math.max(2.3f * fMin, 47.0f), Math.max(62.0f, 0.9f * fWidth));
        if (str2.equals("RUN")) {
            fMin2 = Math.min(0.85f * fWidth, 2.6f * fMin);
        }
        this.chrome.artwork(canvas, str2, ringSegment.focusX, ringSegment.focusY, fMin2 * artScale(str2), z, this.frameTime, 182);
        canvas.restoreToCount(iSave);
        float fMax = Math.max(35.0f, Math.min(fWidth * 0.86f, ringSegment.sweep < 45.0f ? 78.0f : 100.0f)) / 2.0f;
        float f = fMin * 0.49f;
        this.labels.label(canvas, str, new RectF(ringSegment.focusX - fMax, ringSegment.focusY - f, ringSegment.focusX + fMax, ringSegment.focusY + f), ringSegment.sweep < 45.0f ? 10.5f : 14.0f, z, true);
    }

    private ArrayList<String[]> nativeItems() {
        ArrayList<String[]> arrayList = new ArrayList<>();
        if (!this.state.mode.equals("menu")) {
            return arrayList;
        }
        for (int i = 1; i < this.state.fields.length; i++) {
            String[] strArrSplit = this.state.fields[i].split("[|]", 2);
            if (!strArrSplit[0].equals("POKENAV")) {
                String[] strArr = new String[4];
                strArr[0] = strArrSplit[0];
                strArr[1] = strArrSplit.length > 1 ? strArrSplit[1] : strArrSplit[0];
                strArr[2] = "" + (i - 1);
                strArr[3] = "1";
                arrayList.add(strArr);
            }
        }
        return arrayList;
    }

    private boolean knownMenu(String str) {
        return Arrays.asList("POKEMON", "BAG", "POKEDEX", "PLAYER", "SAVE", "OPTIONS").contains(str);
    }

    private void home(Canvas c,float w,float h) {
        KantoMenu.Geometry layout=cards.layout(w,h);cards.base(c,layout,frameTime);
        String[][] actions={{"POKEMON","Pokémon"},{"POKEDEX","Pokédex"},{"BAG","Bag"},{"APP_OPTIONS","App Options"},
                {"MENU","Game Menu"},{"PLAYER","Trainer ID"},{"SAVE","Save"},{"OPTIONS","Game Options"},{"QUESTS","Quest Log"}};
        // Keep Pokémon first for controller focus; curved paths have disjoint hit regions.
        int centerIndex=hits.size();hits.add(new Hit(layout.field.get("POKEMON"),"open","POKEMON",available("POKEMON")&&!busy));
        for(int i=1;i<actions.length;i++) {
            String id=actions[i][0],op="open",arg=id;boolean enabled=available(id);
            if(id.equals("APP_OPTIONS")){op="game-menu";arg="";enabled=true;}
            if(id.equals("MENU")){op="native-menu";arg="";}
            menuCard(c,layout.field.get(id),id,actions[i][1],op,arg,enabled,-1);
        }
        cards.button(c,layout.field.get("POKEMON"),"POKEMON","Pokémon",available("POKEMON"),active(centerIndex,-1),pressed==centerIndex,frameTime);
        for(int i=1;i<actions.length;i++)cards.label(c,layout.field.get(actions[i][0]),actions[i][0],actions[i][1],hits.get(centerIndex+i).enabled,active(centerIndex+i,-1));
        cards.label(c,layout.field.get("POKEMON"),"POKEMON","Pokémon",available("POKEMON"),active(centerIndex,-1));
        circularFeedback(c,layout);
    }

    private void circularFeedback(Canvas c,KantoMenu.Geometry layout) {
        if(frameTime<=0)return;
        cards.opening(c,layout,frameTime-sceneStart);
        if(rippleSegment!=null)for(Hit hit:hits)if(hit.cardSegment==rippleSegment) {
            cards.feedback(c,rippleSegment,(frameTime-rippleStart)/300f);break;
        }
    }

    private void menuCard(Canvas c,KantoMenu.Segment shape,String id,String label,String op,String arg,boolean enabled,int selected) {
        int index=hits.size();hits.add(new Hit(shape,op,arg,enabled&&(!busy||op.equals("local-info"))));
        cards.button(c,shape,id,label,enabled,active(index,selected),pressed==index,frameTime);
    }

    private void titleDialog(Canvas c,float w,float h) {
        hits.clear();float width=Math.min(w-42,310),height=Math.min(h-36,206),left=(w-width)/2,top=(h-height)/2;
        cards.dialog(c,new RectF(left,top,left+width,top+height));
        labels.label(c,"Return to Title?",new RectF(left+10,top+9,left+width-10,top+34),19,true,false);
        String last=lastSavedAt>0?"Last saved: "+android.text.format.DateUtils.getRelativeTimeSpanString(lastSavedAt,System.currentTimeMillis(),60000):"Last saved: not recorded this session";
        fitText(c,last,w/2,top+48,9,width-22,KantoMenu.INK);
        fitText(c,available("SAVE_EXIT")?"Unsaved progress will be lost.":"Saving is unavailable here. Keep playing to save.",w/2,top+62,9,width-22,KantoMenu.INK);
        float row=(height-82)/3;
        String[] names={"Save & Return","Return Without Saving","Keep Playing"};
        String[] ops={"title-save","title-return","title-cancel"};
        int[] colors={0xffa6d274,0xffef8b7f,0xff9fc7ea};
        for(int i=0;i<3;i++) {
            RectF box=new RectF(left+13,top+72+i*row,left+width-13,top+68+(i+1)*row);
            boolean enabled=!busy&&(i!=0||available("SAVE_EXIT"));int index=hits.size();
            hits.add(new Hit(box,ops[i],"",enabled));cards.plaque(c,box,enabled?colors[i]:0xffd6d0c5,active(index,-1));
            labels.label(c,names[i],box,15,enabled,false);
        }
    }

    private void nativeMenu(Canvas canvas, float f, float f2) {
        int i;
        int length = this.state.fields.length - 1;
        int iMax = Math.max(1, (length + 5) / 6);
        String str = this.state.context + ":" + this.state.number(0, -1);
        if (!str.equals(this.nativePageFocus)) {
            this.nativePageFocus = str;
            this.page = Math.max(0, this.state.number(0, 0) / 6);
        }
        this.page = Math.min(this.page, iMax - 1);
        this.labels.label(canvas, "Game Menu", new RectF(25.0f, 39.0f, f - 25.0f, 62.0f), 17.0f, true, false);
        fitText(canvas, "PAGE " + (this.page + 1) + " OF " + iMax, f / 2.0f, 73.0f, 9.0f, f - 60.0f, -10030374);
        float f3 = (f2 - 141.0f) / 3.0f;
        float f4 = (f - 40.0f) / 2.0f;
        int i2 = 0;
        for (int i3 = 6; i2 < i3 && (i = (this.page * i3) + i2) < length; i3 = 6) {
            String[] strArrSplit = this.state.fields[i + 1].split("[|]", 2);
            int i4 = i2 % 2;
            int i5 = i2 / 2;
            toolCard(canvas, new RectF((i4 * f4) + 20.0f, (i5 * f3) + 82.0f, ((i4 + 1) * f4) + 16.0f, ((i5 + 1) * f3) + 78.0f), strArrSplit.length > 1 ? strArrSplit[1] : strArrSplit[0], "", "choose", "" + i, !this.busy, strArrSplit[0]);
            i2++;
        }
        float f5 = f2 - 54.0f;
        float f6 = f2 - 30.0f;
        button(canvas, new RectF(20.0f, f5, 89.0f, f6), "PREV", "localpage", "previous", this.page > 0, -1);
        button(canvas, new RectF(f - 89.0f, f5, f - 20.0f, f6), "NEXT", "localpage", "next", this.page + 1 < iMax, -1);
    }

    private void trainer(Canvas canvas, float f, float f2) {
        StringBuilder sbAppend;
        String strKnown;
        StringBuilder sbAppend2;
        String strKnown2;
        if (this.state.fields.length < 9) {
            return;
        }
        float f3 = f / 2.0f;
        fitText(canvas, "TRAINER ID", f3, 54.0f, 17.0f, f - 45.0f, -1181953);
        float f4 = f - 24.0f;
        this.chrome.panel(canvas, new RectF(24.0f, 66.0f, f4, f2 - 97.0f), false, true, false, -12007955, this.frameTime);
        icon(canvas, "PLAYER", 53.0f, 92.0f, 34.0f, true);
        float f5 = f3 + 10.0f;
        int i = 0;
        fitText(canvas, this.state.fields[0], f5, 86.0f, 17.0f, f - 125.0f, -1181953);
        fitText(canvas, "ID " + this.state.fields[1] + " · PAGE " + (this.state.number(2, 0) + 1) + "/" + this.state.number(3, 1), f5, 103.0f, 10.0f, f - 108.0f, -4271116);
        float fMin = Math.min(24.0f, Math.max(12.0f, (f2 - 229.0f) / 3.0f));
        String[] strArr = new String[3];
        if (this.state.number(2, 0) != 1 || this.state.fields.length < 12) {
            sbAppend = new StringBuilder().append("Money: ");
            strKnown = this.state.fields[4];
        } else {
            sbAppend = new StringBuilder().append("Glimmer Coins: ");
            strKnown = known(this.state.fields[9]);
        }
        strArr[0] = sbAppend.append(strKnown).toString();
        if (this.state.number(2, 0) != 1 || this.state.fields.length < 12) {
            sbAppend2 = new StringBuilder().append("Pokédex: ").append(this.state.fields[5]).append(" owned / ").append(this.state.fields[6]);
            strKnown2 = " seen";
        } else {
            sbAppend2 = new StringBuilder().append("Clothes / Hats: ").append(known(this.state.fields[10])).append(" / ");
            strKnown2 = known(this.state.fields[11]);
        }
        strArr[1] = sbAppend2.append(strKnown2).toString();
        strArr[2] = "Badges: " + this.state.fields[7] + "   Time: " + this.state.fields[8];
        float f6 = 116.0f;
        while (i < 3) {
            fitText(canvas, strArr[i], f3, f6, 11.0f, f - 68.0f, -1181953);
            f6 += fMin;
            i++;
            strArr = strArr;
        }
        float f7 = f2 - 87.0f;
        float f8 = f2 - 62.0f;
        button(canvas, new RectF(24.0f, f7, f3 - 4.0f, f8), "FLIP CARD", "trainer-page", "1", !this.busy, -1);
        button(canvas, new RectF(f3 + 4.0f, f7, f4, f8), "CARD ACTIONS", "trainer-actions", "", !this.busy, -1);
    }

    private void loadingPanel(Canvas canvas,float w,float h) {
        int save=canvas.save();canvas.translate(0,28);
        journey.draw(canvas,w,h-28,loadStage,loadElapsed,frameTime,!launching);
        canvas.restoreToCount(save);
    }

    private void pokedex(Canvas c,float w,float h) {
        if(state.mode.equals("dex-entry")) {
            labels.label(c,known(state.fields.length>3?state.fields[3]:"Pokédex"),new RectF(22,42,w-22,69),20,true,false);
            fitText(c,"No. "+state.number(4,0)+"   ·   "+(state.number(5,0)==1?"Caught":"Seen"),w/2,83,10,w-40,BLUE);
            chrome.artwork(c,"POKEDEX",w/2,Math.min(122,h-135),Math.min(64,Math.max(24,h-210)),true,frameTime,255);
            fitText(c,state.number(2,1)==3?"Sprites and forms":"Pokédex entry",w/2,Math.min(160,h-115),11,w-40,INK);
            fitText(c,(state.number(0,0)+1)+" / "+state.number(1,0),w/2,Math.min(174,h-100),9,w-40,EDGE);
            float y=h-94;
            button(c,new RectF(20,y,w/2-4,y+25),"Previous","dex-prev","",state.number(0,0)>0&&!busy,-1);
            button(c,new RectF(w/2+4,y,w-20,y+25),"Next","dex-next","",state.number(0,0)+1<state.number(1,0)&&!busy,-1);
            button(c,new RectF(20,y+30,w/2-4,y+54),"Entry / Sprites","dex-right","",!busy,-1);
            button(c,new RectF(w/2+4,y+30,w-20,y+54),state.number(2,1)==3?"Select Sprite":"Read More","dex-use","",!busy,-1);
            return;
        }
        labels.label(c,state.fields.length>3?state.fields[3]:"Pokédex",new RectF(20,42,w-20,65),19,true,false);
        int first=state.number(2,0),total=state.number(1,0),selected=state.number(0,0);
        float row=Math.max(15,(h-130)/7);
        for(int n=4;n<state.fields.length&&n<11;n++) {
            String[] item=state.fields[n].split("\t",-1);if(item.length<6)continue;
            int index=parse(item[0],-1);if(index<0)continue;
            RectF box=new RectF(20,72+(n-4)*row,w-20,69+(n-3)*row);int hit=hits.size();
            boolean enabled=item[5].equals("1")&&!busy;hits.add(new Hit(box,"choose",item[0],enabled));
            chrome.panel(c,box,active(hit,index==selected?hit:-1),enabled,pressed==hit,BLUE,frameTime);
            fitText(c,item[3],box.left+23,box.centerY()+3,9,38,BLUE);
            fitText(c,item[2],box.centerX()+5,box.centerY()+4,12,box.width()-102,INK);
            text(c,item[4].equals("1")?"●":"○",box.right-14,box.centerY()+4,12,item[4].equals("1")?KantoTheme.RED:EDGE,true);
        }
        if(total==0)fitText(c,"No entries available in this list",w/2,h/2,12,w-50,EDGE);
        fitText(c,total==0?"0 entries":(first+1)+"–"+Math.min(first+7,total)+" / "+total+"   ·   Swipe to scroll",w/2,h-52,8,w-40,EDGE);
        button(c,new RectF(20,h-46,w/2-4,h-29),"Previous 7","scroll","-7",selected>0&&!busy,-1);
        button(c,new RectF(w/2+4,h-46,w-20,h-29),"Next 7","scroll","7",selected+1<total&&!busy,-1);
    }

    private ArrayList<String> readableLines(String value,float width,float size) {
        ArrayList<String> lines=new ArrayList<>();p.setTypeface(font);p.setTextSize(size);
        for(String paragraph:value.replace("\\n","\n").split("\n",-1)) {
            String rest=paragraph.trim();if(rest.isEmpty()){lines.add("");continue;}
            while(!rest.isEmpty()) {
                int count=p.breakText(rest,true,width,null);count=Math.max(1,count);
                if(count<rest.length()){int space=rest.lastIndexOf(' ',count);if(space>0)count=space;}
                lines.add(rest.substring(0,count));rest=rest.substring(count).trim();
            }
        }
        return lines;
    }

    private void quests(Canvas c,float w,float h) {
        if(state.fields.length<5)return;
        boolean detail=state.number(0,0)==2;
        labels.label(c,detail&&state.fields.length>5?state.fields[5]:state.fields[4],new RectF(24,42,w-24,67),18,true,true);
        if(detail) {
            String description=state.fields.length>6?state.fields[6]:"",location=state.fields.length>7?state.fields[7]:"";
            ArrayList<String> lines=readableLines(description,w-62,11);int count=Math.max(1,(int)((h-153)/15));
            int pages=Math.max(1,(lines.size()+count-1)/count);page=Math.min(page,pages-1);
            chrome.panel(c,new RectF(22,76,w-22,h-76),false,true,false,0xffe2b65d,frameTime);
            for(int i=0;i<count&&page*count+i<lines.size();i++)text(c,lines.get(page*count+i),31,94+i*15,11,INK,false);
            fitText(c,location,w/2,h-61,9,w-50,BLUE);
            button(c,new RectF(22,h-52,98,h-30),"Previous","localpage","previous",page>0,-1);
            fitText(c,(page+1)+" / "+pages,w/2,h-37,9,w-215,EDGE);
            button(c,new RectF(w-98,h-52,w-22,h-30),"Next","localpage","next",page+1<pages,-1);
            return;
        }
        int selected=state.number(1,0),total=state.number(2,0),first=state.number(3,0);
        int visible=Math.max(1,Math.min(6,state.fields.length-5));float row=Math.min(53,(h-127)/visible);
        for(int n=5;n<state.fields.length&&n<11;n++) {
            String[] entry=state.fields[n].split("\t",-1);if(entry.length<3)continue;
            int index=parse(entry[0],-1);RectF box=new RectF(22,75+(n-5)*row,w-22,71+(n-4)*row);
            int hit=hits.size();hits.add(new Hit(box,"choose",entry[0],!busy));
            chrome.panel(c,box,active(hit,index==selected?hit:-1),true,pressed==hit,0xffdab36b,frameTime);
            chrome.artwork(c,"QUESTS",box.left+22,box.centerY(),Math.min(36,row*.78f),true,frameTime,255);
            fitText(c,entry[1],box.centerX()+17,box.centerY()-1,12,box.width()-72,INK);
            fitText(c,entry[2],box.centerX()+17,box.centerY()+12,8,box.width()-72,EDGE);
        }
        if(total==0)fitText(c,"No quests in this category",w/2,h/2,12,w-50,EDGE);
        fitText(c,total==0?"0 quests":(first+1)+"–"+Math.min(first+6,total)+" / "+total+"   ·   Swipe to scroll",w/2,h-53,8,w-40,EDGE);
        button(c,new RectF(22,h-47,w/2-4,h-29),"Previous","scroll","-6",selected>0&&!busy,-1);
        button(c,new RectF(w/2+4,h-47,w-22,h-29),"Next","scroll","6",selected+1<total&&!busy,-1);
    }

  private void keyboard(Canvas c,float w,float h) {
    if(state.fields.length<4)return;
    String value=state.fields[1];NamingKeyboard keys=state.keyboard;
    int length=value.codePointCount(0,value.length()),max=state.number(3,12),min=state.number(2,0);
    fitText(c,state.fields[0],w/2,46,11,w-40,INK);
    RectF nameBox=new RectF(18,52,w-18,80);chrome.panel(c,nameBox,false,true,false,KantoTheme.BLUE,frameTime);
    float nameWidth=w-100,nameSize=18;p.setTypeface(font);p.setTextSize(nameSize);
    float measured=p.measureText(value);if(measured>nameWidth)nameSize*=nameWidth/measured;
    text(c,value,26,72,nameSize,INK,false);text(c,length+"/"+max,w-43,73,9,BLUE,true);
    if(keys==null){fitText(c,"Waiting for the game's keyboard…",w/2,125,11,w-40,EDGE);return;}
    p.setTypeface(font);p.setTextSize(nameSize);float caret=26+p.measureText(value.substring(0,value.offsetByCodePoints(0,keys.caret)));
    rect(c,new RectF(caret,74,caret+1,78),BLUE,0);
    float tabWidth=(w-36)/keys.tabs();
    for(int tab=0;tab<keys.tabs();tab++){
      RectF box=new RectF(18+tab*tabWidth,86,16+(tab+1)*tabWidth,108);
      button(c,box,keys.label(tab),"name-tab",""+tab,!busy,-1);
      if(tab==keys.tab)rect(c,new RectF(box.left+6,box.bottom-3,box.right-6,box.bottom-1),KantoTheme.RED,1);
    }
    float keyWidth=(w-36)/keys.columns,keyHeight=(h-164)/keys.rows;
    for(int row=0;row<keys.rows;row++)for(int col=0;col<keys.columns;col++){
      int slot=row*keys.columns+col;if(keys.padding(slot))continue;
      button(c,new RectF(18+col*keyWidth,114+row*keyHeight,16+(col+1)*keyWidth,112+(row+1)*keyHeight),keys.key(slot),"name-key",keys.tab+":"+slot,!busy,-1);
    }
    button(c,new RectF(18,h-45,91,h-25),"Delete","delete","",length>0&&!busy,-1);
    button(c,new RectF(97,h-45,w-97,h-25),"Space","name-key",keys.tab+":"+keys.spaceSlot(),keys.spaceSlot()>=0&&!busy,-1);
    button(c,new RectF(w-91,h-45,w-18,h-25),"OK","done","",length>=min&&!busy,-1);
    if(min==0)button(c,new RectF(18,h-22,92,h-5),"Cancel","cancel","",!busy,-1);
    fitText(c,"Synchronized game keyboard",min==0?(w+100)/2:w/2,h-11,7,min==0?w-132:w-40,EDGE);
  }

    private void moveFrame(Canvas canvas, RectF rectF, String str, boolean z, boolean z2) {
        int iColor = BattleSymbols.color(str);
        this.chrome.panel(canvas,rectF,z,z2,this.pressed>=0&&this.pressed<this.hits.size()&&this.hits.get(this.pressed).r.equals(rectF),iColor,this.frameTime);
        // A strong cel-colored rail preserves type coding without washing over names or PP.
        this.p.setShader(null);this.p.setStyle(Paint.Style.FILL);this.p.setAlpha(255);
        this.p.setColor(z2?iColor:0xffa4aebd);
        canvas.drawRoundRect(rectF.left+7,rectF.top+6,rectF.right-7,rectF.top+9,1.5f,1.5f,this.p);
    }

    private static int shadeType(int i, float f) {
        float f2 = 1.0f - f;
        return Color.rgb((int) ((Color.red(i) * f) + (10.0f * f2)), (int) ((Color.green(i) * f) + (22.0f * f2)), (int) ((Color.blue(i) * f) + (f2 * 36.0f)));
    }

    private void battle(Canvas canvas, float f, float f2) {
        int i;
        boolean zActive;
        String str;
        if (this.state.mode.equals("battle_wait")) {
            text(canvas, "BATTLE IN PROGRESS", f / 2.0f, 53.0f, 14.0f, -10030374, true);
            battleCommands(canvas, f, f2, new String[]{"Fight", "Bag", "Pokémon", "Run"}, -1, false, false);
            return;
        }
        int r11 = 1;
        if (this.state.mode.equals("battle") && this.state.fields.length >= 4) {
            String strReplace = this.state.fields[1].replace('\n', ' ');
            if (strReplace.length() > 44) {
                strReplace = strReplace.substring(0, 43) + "…";
            }
            int i2 = 0;
            int i3 = 4;
            text(canvas, strReplace, f / 2.0f, 53.0f, 14.0f, -1181953, true);
            int iMin = Math.min(8, this.state.fields.length - 3);
            boolean regular = iMin == 4 && this.state.number(2, 0) <= 2;
            float f3 = this.state.number(2, 0) == 1 ? f2 - 60.0f : f2 - 34.0f;
            if (regular) {
                battleCommands(canvas, f, f2, (String[]) Arrays.copyOfRange(this.state.fields, 3, 7), this.state.number(0, -1), !this.busy, this.state.number(2, 0) == 1);
                if (this.state.number(2, 0) == 1) {
                    return;
                }
                return;
            }
            int i4 = 0;
            while (i4 < iMin) {
                float f4 = (f - 38.0f) / 2.0f;
                float f5 = (f3 - 64.0f) / ((iMin + 1) / 2);
                int i5 = i4 % 2;
                int i6 = i4 / 2;
                RectF rectF = new RectF((i5 * f4) + 19.0f, (i6 * f5) + 64.0f, ((i5 + r11) * f4) + 15.0f, ((i6 + r11) * f5) + 60.0f);
                int size = this.hits.size();
                this.hits.add(new Hit(rectF, "choose", "" + i4, !this.busy));
                frame(canvas, rectF, active(size, this.state.number(i2, -1)), true);
                int[] iArr = new int[i3];
                iArr[i2] = -40578;
                iArr[r11] = -4353986;
                iArr[2] = -13526920;
                iArr[3] = -10030374;
                int i7 = i4 % 4;
                int i8 = iArr[i7];
                gradient(canvas, new RectF(rectF.left + 6.0f, rectF.top + 4.0f, rectF.right - 6.0f, rectF.bottom - 7.0f), this.commandTints[i7], 6.0f);
                canvas.save();
                canvas.clipRect(rectF.left + 6.0f, rectF.top + 4.0f, rectF.right - 6.0f, rectF.bottom - 7.0f);
                float fMin = Math.min(rectF.width(), rectF.height()) * 0.45f;
                this.p.setColor((16777215 & i8) | 402653184);
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeWidth(1.4f);
                canvas.drawCircle(rectF.right - 8.0f, rectF.top + 8.0f, fMin, this.p);
                canvas.drawCircle(rectF.right - 8.0f, rectF.top + 8.0f, fMin * 0.7f, this.p);
                this.p.setStyle(Paint.Style.FILL);
                canvas.restore();
                float fMin2 = Math.min(regular ? 54.0f : 32.0f, rectF.height() * 0.48f);
                if (!regular) {
                    str = "MENU";
                } else if (i4 == 0) {
                    str = "FIGHT";
                } else if (i4 == r11) {
                    str = "BAG";
                } else {
                    str = i4 == 2 ? "POKEMON" : "RUN";
                }
                int i9 = i4;
                icon(canvas, str, rectF.centerX(), rectF.centerY() - 10.0f, fMin2, true);
                String str2 = this.state.fields[i9 + 3];
                text(canvas, str2, rectF.centerX(), rectF.bottom - 12.0f, Math.min(18.0f, ((rectF.width() - 12.0f) / Math.max((int) r11, str2.length())) * 1.65f), -1181953, true);
                rect(canvas, new RectF(rectF.left + 8.0f, rectF.bottom - 6.0f, rectF.right - 8.0f, rectF.bottom - 4.0f), i8, 0.0f);
                i4 = i9 + 1;
                iMin = iMin;
                r11 = 1;
                i2 = 0;
                i3 = 4;
            }
            if (this.state.number(2, 0) == 1) {
                return;
            }
            return;
        }
        if (this.state.mode.equals("moves") && this.state.fields.length >= 4) {
            this.matchupPage = Math.min(this.matchupPage, Math.max(0, this.state.battle.opponents.size() - 1));
            BattleDetails.Opponent opponent = this.state.battle.opponents.isEmpty() ? null : this.state.battle.opponents.get(this.matchupPage);
            fitText(canvas, opponent == null ? "TYPE MATCHUP · TARGET DATA UNAVAILABLE" : "TYPE MATCHUP vs " + opponent.field(1) + (this.state.battle.opponents.size() > 1 ? "  ›" : ""), f / 2.0f, 53.0f, 11.0f, f - 40.0f, -1181953);
            if (this.state.battle.opponents.size() > 1) {
                this.hits.add(new Hit(new RectF(25.0f, 39.0f, f - 25.0f, 59.0f), "matchup-page", "", true));
            }
            float f6 = f - 38.0f;
            float f7 = f6 / 2.0f;
            float f8 = (f2 - 124.0f) / 2.0f;
            int i10 = 4;
            int i11 = 0;
            while (i11 < i10) {
                int i12 = i11 + 4;
                String[] strArrSplit = i12 < this.state.fields.length ? this.state.fields[i12].split("\t", -1) : new String[0];
                if (strArrSplit.length < 5) {
                    i = 4;
                } else {
                    int i13 = i11 % 2;
                    int i14 = i11 / 2;
                    RectF rectF2 = new RectF((i13 * f7) + 19.0f, (i14 * f8) + 65.0f, ((i13 + 1) * f7) + 15.0f, ((i14 + 1) * f8) + 61.0f);
                    int size2 = this.hits.size();
                    i = 4;
                    boolean zEquals = strArrSplit[4].equals("1");
                    this.hits.add(new Hit(rectF2, "choose", "" + i11, zEquals && !this.busy));
                    if (this.pressed >= 0 || this.hover >= 0) {
                        zActive = active(size2, -1);
                    } else {
                        zActive = this.state.number(0, -1) == i11;
                    }
                    moveFrame(canvas, rectF2, strArrSplit[1], zActive, zEquals);
                    String[] strArr = strArrSplit;
                    this.labels.label(canvas, strArrSplit[0], new RectF(rectF2.left + 6.0f, rectF2.top + 5.0f, rectF2.right - 6.0f, rectF2.bottom - 27.0f), 14.0f, zEquals, false);
                    this.glyphs.type(canvas, strArr[1], rectF2.left + 20.0f, rectF2.bottom - 16.0f, 19.0f);
                    if (opponent != null) {
                        this.glyphs.effectiveness(canvas, this.state.battle.matchup(this.state.battle.actor, i11, opponent.field(0)), rectF2.left + 49.0f, rectF2.bottom - 16.0f, 9.0f);
                    } else {
                        this.glyphs.effectiveness(canvas, "?", rectF2.left + 49.0f, rectF2.bottom - 16.0f, 8.0f);
                    }
                    String str3 = "PP " + strArr[2] + "/" + strArr[3];
                    text(canvas, str3, (rectF2.right - 11.0f) - (str3.length() * 5), rectF2.bottom - 13.0f, 10.0f, zEquals ? -10030374 : -4271116, false);
                }
                i11++;
                i10 = i;
            }
            float f9 = f6 / 3.0f;
            float f10 = f2 - 54.0f;
            float f11 = f2 - 30.0f;
            float f12 = f9 + 19.0f;
            float f13 = f9 * 2.0f;
            button(canvas, new RectF(f12, f10, 15.0f + f13, f11), this.state.number(2, 0) == 2 ? "MEGA ON" : "MEGA", "mega", "", !this.busy && this.state.number(2, 0) > 0, -1);
            button(canvas, new RectF(f13 + 19.0f, f10, f - 19.0f, f11), "SHIFT", "shift", "", !this.busy && this.state.number(3, 0) == 1, -1);
            return;
        }
        if (!this.state.mode.equals("targets") || this.state.fields.length < 2) {
            return;
        }
        text(canvas, this.state.number(1, 0) == 0 ? "CHOOSE A TARGET" : "CONFIRM TARGETS", f / 2.0f, 54.0f, 14.0f, -1181953, true);
        float fMin3 = Math.min(38.0f, (f2 - 119.0f) / Math.max(1, this.state.fields.length - 2));
        for (int i15 = 2; i15 < this.state.fields.length; i15++) {
            String[] strArrSplit2 = this.state.fields[i15].split("\t", 2);
            if (strArrSplit2.length >= 2) {
                boolean z = this.state.number(1, 0) == 0 || parse(strArrSplit2[0], -2) == this.state.number(0, -1);
                RectF rectF3 = new RectF(23.0f, ((i15 - 2) * fMin3) + 66.0f, f - 23.0f, ((i15 - 1) * fMin3) + 63.0f);
                String str4 = strArrSplit2[1];
                String str5 = strArrSplit2[0];
                button(canvas, rectF3, str4, "choose", str5, z && !this.busy, parse(str5, -2) == this.state.number(0, -1) ? this.hits.size() : -1);
            }
        }
    }

    private void battleCommands(Canvas canvas, float f, float f2, String[] strArr, int i, boolean z, boolean z2) {
        KantoMenu.Geometry layout=cards.layout(f,z2?f2-24:f2);cards.base(canvas,layout,frameTime);
        int center=hits.size();hits.add(new Hit(layout.battle.get("FIGHT"),"choose","0",z&&!busy));
        String[] ids={"BAG","POKEMON","RUN","INFO"};
        for(int action=0;action<ids.length;action++) {
            String id=ids[action];int command=action+1,index=hits.size();
            menuCard(canvas,layout.battle.get(id),id,action==3?"INFO":strArr[command],action==3?"local-info":"choose",action==3?"":""+command,
                    action==3||z,i==command&&action<3?index:-1);
        }
        cards.button(canvas,layout.battle.get("FIGHT"),"FIGHT",strArr[0],z,active(center,i==0?center:-1),pressed==center,frameTime);
        for(int action=0;action<ids.length;action++) {
            String id=ids[action];int index=center+action+1,command=action+1;
            cards.label(canvas,layout.battle.get(id),id,action==3?"INFO":strArr[command],action==3||z,active(index,i==command&&action<3?index:-1));
        }
        cards.label(canvas,layout.battle.get("FIGHT"),"FIGHT",strArr[0],z,active(center,i==0?center:-1));
        circularFeedback(canvas,layout);
        if(z2)button(canvas,new RectF(20,f2-27,f-20,f2-9),"Back","back","",!busy,-1);
    }


    private void pathMark(Canvas canvas, float f, float f2) {
        this.selectionArrow.reset();
        this.selectionArrow.moveTo(f, f2 - 5.0f);
        this.selectionArrow.lineTo(f + 5.0f, f2);
        this.selectionArrow.lineTo(f, f2 + 5.0f);
        this.selectionArrow.close();
        canvas.drawPath(this.selectionArrow, this.p);
    }

    private void party(Canvas canvas, float f, float f2) {
        int i;
        String strSubstring;
        int r10 = 1;
        int i2 = 1;
        while (i2 < this.state.fields.length && i2 <= 6) {
            String[] strArrSplit = this.state.fields[i2].split("\t", -1);
            if (strArrSplit.length >= 8) {
                int i3 = i2 - 1;
                float f3 = (f - 36.0f) / 2.0f;
                float f4 = (f2 - 98.0f) / 3.0f;
                int i4 = i3 % 2;
                int i5 = i3 / 2;
                RectF rectF = new RectF((i4 * f3) + 18.0f, (i5 * f4) + 43.0f, (((float) (i4 + r10)) * f3) + 14.0f, (((float) (i5 + r10)) * f4) + 39.0f);
                int size = this.hits.size();
                this.hits.add(new Hit(rectF, "choose", "" + i3, !this.busy));
                frame(canvas, rectF, active(size, this.state.number(0, -1)), true);
                boolean compact = rectF.height() < 64.0f;
                icon(canvas, strArrSplit[7].isEmpty() ? "POKEMON" : strArrSplit[7], rectF.left + 21.0f, rectF.centerY(), 30.0f, true);
                text(canvas, strArrSplit[0].length() > 14 ? strArrSplit[0].substring(0, 13) + "…" : strArrSplit[0], 41.0f + rectF.left, rectF.top + (!compact ? 16 : 13), compact ? 11.0f : 12.0f, -1181953, false);
                if (strArrSplit[6].equals("1")) {
                    text(canvas, "EGG", rectF.left + 42.0f, rectF.bottom - 12.0f, 12.0f, -10030374, false);
                } else {
                    text(canvas, "Lv " + strArrSplit[r10], compact ? rectF.left + 42.0f : rectF.right - 28.0f, rectF.top + (compact ? 24 : 28), compact ? 9.0f : 10.0f, -10030374, !compact);
                    int i6 = parse(strArrSplit[2], 0);
                    int iMax = Math.max((int) r10, parse(strArrSplit[3], r10));
                    float fMax = Math.max(0.0f, Math.min(1.0f, (float) i6 / iMax));
                    float f5 = rectF.bottom - (compact ? 14 : 20);
                    float f6 = compact ? 4.0f : 6.0f;
                    float f7 = rectF.right - (compact ? 47 : 8);
                    float f8 = f6 + f5;
                    rect(canvas, new RectF(rectF.left + 42.0f, f5, f7, f8), -9733235, 2.0f);
                    RectF rectF2 = new RectF(rectF.left + 43.0f, f5 + 1.0f, rectF.left + 43.0f + (((f7 - rectF.left) - 44.0f) * fMax), f8 - 1.0f);
                    double d = fMax;
                    if (d > 0.5d) {
                        i = -10962559;
                    } else {
                        i = d > 0.2d ? -2116785 : -40578;
                    }
                    rect(canvas, rectF2, i, 1.0f);
                    text(canvas, i6 + "/" + iMax, compact ? rectF.right - 26.0f : rectF.left + 43.0f, compact ? f5 + 4.0f : rectF.bottom - 4.0f, compact ? 7.0f : 9.0f, -1181953, compact);
                    if (!strArrSplit[4].equals("NONE")) {
                        if (compact) {
                            String str = strArrSplit[4];
                            strSubstring = str.substring(0, Math.min(3, str.length()));
                        } else {
                            strSubstring = strArrSplit[4];
                        }
                        text(canvas, strSubstring, compact ? rectF.right - 14.0f : rectF.left + 42.0f, rectF.top + (!compact ? 29 : 24), 9.0f, -40578, compact);
                    }
                    if (!strArrSplit[5].isEmpty()) {
                        text(canvas, "◆", rectF.right - 11.0f, rectF.top + 13.0f, 10.0f, -10030374, true);
                    }
                }
            }
            i2++;
            r10 = 1;
        }
    }

    private void bag(Canvas canvas, float f, float f2) {
        int i = 6;
        if (this.state.fields.length < 6) {
            return;
        }
        float f3 = 18.0f;
        boolean z = true;
        button(canvas, new RectF(18.0f, 42.0f, 60.0f, 66.0f), "<", "pocket", "left", !this.busy, -1);
        float f4 = f / 2.0f;
        text(canvas, this.state.fields[1], f4, 59.0f, 15.0f, -10030374, true);
        float f5 = f - 18.0f;
        button(canvas, new RectF(f - 60.0f, 42.0f, f5, 66.0f), ">", "pocket", "right", !this.busy, -1);
        int iNumber = this.state.number(5, 0);
        float f6 = (f2 - 131.0f) / 6.0f;
        int i2 = 6;
        while (i2 < this.state.fields.length) {
            String[] strArrSplit = this.state.fields[i2].split("\t", -1);
            if (strArrSplit.length >= 2) {
                RectF rectF = new RectF(f3, ((i2 - 6) * f6) + 74.0f, f5, ((i2 - 5) * f6) + 71.0f);
                int size = this.hits.size();
                this.hits.add(new Hit(rectF, "choose", "" + ((iNumber + i2) - i), this.busy ^ z));
                frame(canvas, rectF, active(size, (this.state.number(0, -1) - iNumber) + 2), z);
                if (strArrSplit.length > 2) {
                    icon(canvas, strArrSplit[2], rectF.left + 17.0f, rectF.centerY(), Math.min(23.0f, f6 - 5.0f), true);
                }
                text(canvas, strArrSplit[0].length() > 30 ? strArrSplit[0].substring(0, 29) + "…" : strArrSplit[0], rectF.left + 34.0f, rectF.centerY() + 4.0f, 12.0f, -1181953, false);
                text(canvas, "×" + strArrSplit[1], rectF.right - 25.0f, rectF.centerY() + 4.0f, 12.0f, -10030374, true);
            }
            i2++;
            i = 6;
            f3 = 18.0f;
            z = true;
        }
        if (this.state.fields.length == 6) {
            text(canvas, "THIS POCKET IS EMPTY", f4, f2 / 2.0f, 14.0f, -4271116, true);
        }
        float f7 = (f - 36.0f) / 3.0f;
        float f8 = f2 - 54.0f;
        float f9 = f2 - 30.0f;
        button(canvas, new RectF(18.0f, f8, f7 + 15.0f, f9), "PREV", "page", "previous", !this.busy, -1);
        float f10 = f7 + 18.0f;
        float f11 = f7 * 2.0f;
        button(canvas, new RectF(f11 + 18.0f, f8, f5, f9), "NEXT", "page", "next", !this.busy, -1);
    }

    private void choices(Canvas canvas, float f, float f2) {
        choiceList(canvas,f,f2,0);
    }
    private void arrowButton(Canvas canvas,RectF box,String op,String arg,boolean enabled,int direction) {
        boolean prominent=op.equals("load-options");
        float amount=prominent&&enabled&&frameTime>0&&UiMotion.enabled()?UiMotion.amount():0;
        float wave=(float)Math.sin(frameTime*Math.PI*2/1100.0),bounce=wave*3*amount;
        if(prominent) {
            int index=hits.size();hits.add(new Hit(box,op,arg,enabled));
            p.setShader(null);p.setAlpha(255);
            rect(canvas,new RectF(box.left,box.top+2,box.right,box.bottom+2),INK,12);
            rect(canvas,box,active(index,-1)?0xffffffff:0xffffd728,12);
            rect(canvas,new RectF(box.left+3,box.top+3,box.right-3,box.bottom-3),INK,9);
        } else button(canvas,box,"",op,arg,enabled,-1);
        int save=canvas.save();canvas.translate(box.centerX(),box.centerY());
        canvas.rotate(direction==0?90:direction==1?-90:0);
        float radius=prominent?21:9,dy=prominent?13:6,top=prominent?-13:-6;
        selectionArrow.reset();
        for(int i=0;i<2;i++) {
            float y=top+i*dy+bounce;
            selectionArrow.moveTo(-radius,y);selectionArrow.lineTo(0,y+radius*.6f);selectionArrow.lineTo(radius,y);
        }
        p.setShader(null);p.setAlpha(255);p.setStyle(Paint.Style.STROKE);p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeCap(Paint.Cap.ROUND);
        if(prominent){p.setStrokeWidth(8);p.setColor(0xffffffff);canvas.drawPath(selectionArrow,p);}
        p.setStrokeWidth(prominent?5:3);
        float pulse=amount*(wave+1)/2;
        p.setColor(!enabled?0xff9299a3:prominent?Color.rgb(255,215+Math.round(25*pulse),40+Math.round(80*pulse)):INK);
        canvas.drawPath(selectionArrow,p);
        p.setStyle(Paint.Style.FILL);p.setStrokeCap(Paint.Cap.BUTT);canvas.restoreToCount(save);
    }
    private void choiceList(Canvas canvas,float w,float height,int firstCommand) {
        int offset=state.mode.equals("prompt")||state.mode.equals("load")?3:2;
        int length=state.fields.length-offset-firstCommand;if(length<1)return;
        int start=Math.min(page*6,((length-1)/6)*6),count=Math.min(6,length-start);
        String help=state.mode.equals("load")?"Game options":state.fields[1];
        float top=help.isEmpty()?35:58;
        if(!help.isEmpty())labels.label(canvas,help,new RectF(22,30,w-22,53),14,true,true);
        boolean footer=!(state.mode.equals("prompt")&&!MenuNavigation.canBack(state));
        float bottom=height-(footer?32:8)-(length>6?23:0);
        float gap=5,row=Math.min(38,(bottom-top-gap*(count-1))/count);
        String[] palette={"POKEMON","POKEDEX","APP_OPTIONS","INFO","PLAYER","BAG"};
        for(int i=0;i<count;i++) {
            int actual=firstCommand+start+i,index=hits.size();String label=state.fields[offset+actual];
            RectF box=new RectF(22,top+i*(row+gap),w-22,top+i*(row+gap)+row);
            hits.add(new Hit(box,"choose",""+actual,!busy));
            boolean selected=active(index,actual==state.number(0,-1)?index:-1);
            chrome.panel(canvas,box,selected,!busy,pressed==index,KantoMenu.color(palette[actual%palette.length]),frameTime);
            float size=Math.min(31,row-5);RectF art=new RectF(box.left+4,box.centerY()-size/2,box.left+4+size,box.centerY()+size/2);
            int save=canvas.save();canvas.clipRect(art);chrome.artwork(canvas,choiceArtwork(label),art.centerX(),art.centerY(),size*.9f,!busy,frameTime,255);canvas.restoreToCount(save);
            labels.label(canvas,label,new RectF(art.right+9,box.top+3,box.right-13,box.bottom-3),Math.min(14,row*.45f),!busy,true);
        }
        if(length>6) {
            float y=height-(footer?30:6);
            if(state.mode.equals("load")) {
                arrowButton(canvas,new RectF(23,y-23,83,y),"localpage","previous",start>0&&!busy,0);
                int pages=(length+5)/6;
                for(int i=0;i<pages;i++){p.setColor(i==start/6?INK:0xffadb6c5);canvas.drawCircle(w/2+(i-(pages-1)/2f)*10,y-10,2.5f,p);}
                arrowButton(canvas,new RectF(w-83,y-23,w-23,y),"localpage","next",start+6<length&&!busy,1);
            } else {
                button(canvas,new RectF(23,y-19,100,y),"Previous","localpage","previous",start>0&&!busy,-1);
                fitText(canvas,(start/6+1)+" / "+((length+5)/6),w/2,y-5,10,w-210,INK);
                button(canvas,new RectF(w-100,y-19,w-23,y),"Next","localpage","next",start+6<length&&!busy,-1);
            }
        }
    }

    private void loadMenu(Canvas c,float w,float h) {
        cards.background(c,w,h);if(state.fields.length<4)return;
        if(!loadOptions) {
            float height=h-(state.fields.length>4?78:34);KantoMenu.Segment shape=continuation.layout(w,height);
            int index=hits.size();hits.add(new Hit(shape,"choose","0",!busy));
            continuation.draw(c,w,height,state.fields[3],!busy,active(index,index),pressed==index,frameTime);
            if(state.fields.length>4) {
                arrowButton(c,new RectF(w/2-64,h-64,w/2+64,h-10),"load-options","1",!busy,2);
            }
        } else {
            int start=hits.size(),save=c.save();c.translate(0,-28);choiceList(c,w,h+28,1);c.restoreToCount(save);
            for(int i=start;i<hits.size();i++){Hit hit=hits.get(i);hit.r.offset(0,-28);hit.focusY-=28;hit.offsetY-=28;}
            button(c,new RectF(16,h-25,w*.59f,h-6),"‹ Continue","load-options","0",!busy,-1);
            button(c,new RectF(w*.59f+5,h-25,w-16,h-6),"App Options","game-menu","",!busy,-1);
        }
    }

    private void showLoadOptions(boolean options) {
        if(busy||loading||launching||!state.mode.equals("load"))return;
        if(options&&state.fields.length<5)return;
        loadOptions=options;page=0;keyFocus=0;localController=false;pressed=hover=-1;hits.clear();
        updateMenuDescription();
        if(listener!=null)listener.command("load-page",options?"1":"0");invalidate();
    }

    private String choiceArtwork(String label) {
        String text=label.toLowerCase(Locale.ROOT);
        if(text.contains("continue"))return "POKEMON";
        if(text.contains("new game"))return "PLAYER";
        if(text.contains("option"))return "GAME_OPTIONS";
        if(text.contains("language"))return "INFO";
        return "MENU";
    }

    private void settings(Canvas canvas, float f, float f2) {
        int i;
        boolean z;
        char c;
        char c2 = 5;
        if (this.state.fields.length < 5) {
            return;
        }
        float f3 = f / 2.0f;
        boolean z2 = true;
        text(canvas, this.state.fields[1], f3, 51.0f, 14.0f, -10030374, true);
        int iMin = Math.min(4, this.state.fields.length - 5);
        float fMin = Math.min(31.0f, (f2 - 132.0f) / Math.max(1, iMin));
        char c3 = 0;
        int i2 = 0;
        while (i2 < iMin) {
            String[] strArrSplit = this.state.fields[i2 + 5].split("\t", -1);
            if (strArrSplit.length < 6) {
                i = i2;
                c = c2;
                z = z2;
            } else {
                int i3 = parse(strArrSplit[c3], -1);
                int size = this.hits.size();
                boolean zEquals = strArrSplit[3].equals("value");
                boolean zEquals2 = strArrSplit[3].equals("locked") ^ z2;
                RectF rectF = new RectF(20.0f, (i2 * fMin) + 60.0f, f - (zEquals ? 82 : 20), ((i2 + 1) * fMin) + 57.0f);
                this.hits.add(new Hit(rectF, zEquals ? "option-select" : "option-open", strArrSplit[c3], zEquals2 && !this.busy));
                frame(canvas, rectF, active(size, this.state.number(0, -1) == i3 ? size : -1), zEquals2);
                i = i2;
                text(canvas, strArrSplit[1], rectF.left + 8.0f, rectF.centerY() + 4.0f, Math.min(12.0f, 195.0f / Math.max(1, strArrSplit[1].length())), -1181953, false);
                if (zEquals) {
                    z = true;
                    text(canvas, strArrSplit[2], rectF.right - 40.0f, rectF.centerY() + 4.0f, Math.min(12.0f, 100.0f / Math.max(1, strArrSplit[2].length())), -10030374, true);
                    optionArrow(canvas, new RectF(f - 78.0f, rectF.top, f - 51.0f, rectF.bottom), "‹", "option-left", strArrSplit[0], strArrSplit[4].equals("1"));
                    c = 5;
                    optionArrow(canvas, new RectF(f - 47.0f, rectF.top, f - 20.0f, rectF.bottom), "›", "option-right", strArrSplit[0], strArrSplit[5].equals("1"));
                } else {
                    z = true;
                    c = 5;
                }
            }
            i2 = i + 1;
            z2 = z;
            c2 = c;
            c3 = 0;
        }
        boolean z3 = z2;
        String str = this.state.fields[4];
        if (str.length() > 58) {
            str = str.substring(0, 57) + "…";
        }
        text(canvas, str, f3, f2 - 63.0f, 10.0f, -1181953, true);
        int iNumber = this.state.number(3, 0);
        int iNumber2 = this.state.number(2, 0);
        float f4 = f2 - 54.0f;
        float f5 = f2 - 30.0f;
        optionArrow(canvas, new RectF(20.0f, f4, 86.0f, f5), "PREV", "option-page", "previous", iNumber > 0 ? z3 : false);
        optionArrow(canvas, new RectF(f - 86.0f, f4, f - 20.0f, f5), "NEXT", "option-page", "next", iNumber + 4 < iNumber2 ? z3 : false);
    }

    private void optionArrow(Canvas canvas, RectF rectF, String str, String str2, String str3, boolean z) {
        int size = this.hits.size();
        this.hits.add(new Hit(rectF, str2, str3, z && !this.busy));
        frame(canvas, rectF, active(size, -1), z);
        text(canvas, str, rectF.centerX(), rectF.centerY() + 4.0f, 12.0f, z ? -10030374 : -4271116, true);
    }

    private int parse(String str, int i) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException unused) {
            return i;
        }
    }

    private int hit(float f, float f2) {
        for (int i = 0; i < this.hits.size(); i++) {
            if (this.hits.get(i).enabled) {
                Hit hit = this.hits.get(i);
                float f3 = this.scale;
                if (hit.contains(f / f3, f2 / f3)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private void activate(int i) {
        Listener listener;
        if (i < 0 || i >= this.hits.size() || !this.hits.get(i).enabled) {
            return;
        }
        Hit hit = this.hits.get(i);
        this.rippleBounds.set(hit.r);
        this.rippleStart = SystemClock.uptimeMillis();
        this.rippleSegment=hit.cardSegment;
        if (TouchPrefs.get(getContext(), "sound")) {
            playSoundEffect(0);
        }
        if (TouchPrefs.get(getContext(), "haptic")) {
            performHapticFeedback(3);
        }
        if (hit.op.equals("load-options")) {
            showLoadOptions(hit.arg.equals("1"));
        } else if (hit.op.equals("native-menu")) {
            this.nativeMenuOpen = true;
            this.page = 0;
            this.nativePageFocus = "";
            this.infoOpen = false;
            this.gameMenu = false;
            if (this.state.mode.equals("field") && (listener = this.listener) != null) {
                listener.command("open", "MENU");
            }
        } else if (hit.op.equals("title-open")) {
            titleConfirm=true;gameMenu=false;pressed=hover=-1;keyFocus=2;localController=true;hits.clear();
        } else if (hit.op.equals("title-cancel")) {
            titleConfirm=false;pressed=hover=-1;localController=false;hits.clear();
        } else if (hit.op.equals("title-save") || hit.op.equals("title-return")) {
            titleConfirm=false;hits.clear();
            if(this.listener!=null)this.listener.command(hit.op.equals("title-save")?"runtime-save-title":"runtime-return-title","");
        } else if (hit.op.equals("game-menu")) {
            this.gameMenu = !this.gameMenu;
            this.moreOpen = false;
            this.infoOpen = false;
            this.toolsPage = 0;
            Listener listener2 = this.listener;
            if (listener2 != null) {
                listener2.command("runtime-refresh", "");
            }
        } else if (hit.op.equals("companion-open")) {
            this.moreOpen = false;
            this.gameMenu = false;
            Listener listener3 = this.listener;
            if (listener3 != null) {
                listener3.command(hit.op, hit.arg);
            }
        } else if (hit.op.equals("more-open")) {
            this.moreOpen = true;
            this.gameMenu = false;
            this.toolsPage = 0;
        } else if (hit.op.equals("more-close")) {
            this.moreOpen = false;
            this.toolsPage = 0;
        } else if (hit.op.equals("tools-close")) {
            this.exitConfirm = false;
            this.guide = false;
            this.moreOpen = false;
            this.gameMenu = false;
        } else if (hit.op.equals("tools-page")) {
            this.toolsPage = Math.max(0, this.toolsPage + parse(hit.arg, 0));
        } else if (hit.op.equals("tools-guide")) {
            this.guide = true;
        } else if (hit.op.equals("guide-close")) {
            this.guide = false;
        } else if (hit.op.equals("tools-exit")) {
            this.exitConfirm = true;
        } else if (hit.op.equals("exit-cancel")) {
            this.exitConfirm = false;
        } else if (hit.op.equals("save-exit")) {
            this.gameMenu = false;
            this.exitConfirm = false;
            Listener listener4 = this.listener;
            if (listener4 != null) {
                listener4.command("runtime-save-exit", "");
            }
        } else if (hit.op.equals("exit-confirm")) {
            Listener listener5 = this.listener;
            if (listener5 != null) {
                listener5.command("runtime-exit", "");
            }
        } else if (hit.op.equals("tools-info")) {
            this.gameMenu = false;
            this.infoOpen = true;
        } else if (hit.op.equals("tools-game")) {
            this.gameMenu = false;
            Listener listener6 = this.listener;
            if (listener6 != null) {
                listener6.command("open", hit.arg);
            }
        } else if (hit.op.equals("tools-back")) {
            this.gameMenu = false;
            Listener listener7 = this.listener;
            if (listener7 != null) {
                listener7.command("back", "");
            }
        } else if (hit.op.equals("info-tab")) {
            this.infoTab = parse(hit.arg, 0);
            this.moveDetail = -1;
        } else if (hit.op.equals("move-detail")) {
            this.moveDetail = parse(hit.arg, -1);
        } else if (hit.op.equals("move-list")) {
            this.moveDetail = -1;
        } else if (hit.op.equals("local-info")) {
            this.infoOpen = !this.infoOpen;
            this.pressed = -1;
            this.hover = -1;
            this.hits.clear();
        } else if (hit.op.equals("local-close")) {
            this.infoOpen = false;
            this.pressed = -1;
            this.hover = -1;
            this.hits.clear();
        } else if (hit.op.equals("info-page")) {
            this.opponentPage = (this.opponentPage + 1) % Math.max(1, battleData().opponents.size());
            this.moveDetail = -1;
        } else if (hit.op.equals("ally-page")) {
            this.allyPage = (this.allyPage + 1) % Math.max(1, battleData().allies.size());
            this.moveDetail = -1;
        } else if (hit.op.equals("matchup-page")) {
            this.matchupPage = (this.matchupPage + 1) % Math.max(1, this.state.battle.opponents.size());
        } else if (hit.op.equals("info-move")) {
            String[] strArrSplit = hit.arg.split(":");
            this.detailSide = parse(strArrSplit[0], 0);
            this.moveDetail = parse(strArrSplit[1], -1);
        } else if (hit.op.equals("home")) {
            this.exitConfirm = false;
            this.guide = false;
            this.moreOpen = false;
            this.gameMenu = false;
            this.infoOpen = false;
            Listener listener8 = this.listener;
            if (listener8 != null) {
                listener8.command("home", "");
            }
        } else if (hit.op.equals("keytab")) {
            this.keyboardTab = parse(hit.arg, 0);
            this.extraPage = 0;
            this.pressed = -1;
            this.hover = -1;
            this.hits.clear();
        } else if (hit.op.equals("keyboard-pad")) {
            this.keyboardController = !this.keyboardController;
        } else if (hit.op.equals("extra")) {
            this.extraPage++;
            this.pressed = -1;
            this.hover = -1;
            this.hits.clear();
        } else if (hit.op.equals("case")) {
            this.upper = !this.upper;
        } else if (hit.op.equals("symbols")) {
            this.symbols = !this.symbols;
        } else if (hit.op.equals("localpage")) {
            this.page = Math.max(0, this.page + (hit.arg.equals("next") ? 1 : -1));
            this.pressed = -1;
            this.hover = -1;
            this.hits.clear();
        } else {
            Listener listener9 = this.listener;
            if (listener9 != null) {
                listener9.command(hit.op, hit.arg);
            }
        }
        if (hit.op.startsWith("more-") || hit.op.startsWith("tools-") || hit.op.equals("game-menu") || hit.op.equals("native-menu") || hit.op.equals("ally-page") || hit.op.equals("matchup-page") || hit.op.startsWith("info-") || hit.op.startsWith("move-") || hit.op.startsWith("exit-")) {
            this.hits.clear();
            this.hover = -1;
            this.pressed = -1;
            this.keyFocus = 0;
        }
        invalidate();
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if(actionMasked==MotionEvent.ACTION_DOWN) {
            listTouch=(state.mode.equals("pokedex")||state.mode.equals("quests"))&&!gameMenu&&motionEvent.getY()/scale>=42&&motionEvent.getY()/scale<getHeight()/scale-60;
            swiping=false;swipeStartX=motionEvent.getX();swipeStartY=motionEvent.getY();swipeContext=state.context;
        }
        if(listTouch&&actionMasked==MotionEvent.ACTION_MOVE&&Math.abs(motionEvent.getY()-swipeStartY)>18*scale&&Math.abs(motionEvent.getY()-swipeStartY)>Math.abs(motionEvent.getX()-swipeStartX)) {
            swiping=true;pressed=-1;invalidate();return true;
        }
        if(listTouch&&actionMasked==MotionEvent.ACTION_UP&&swiping) {
            if(swipeContext.equals(state.context)&&!busy&&this.listener!=null) {
                int delta=Math.max(-12,Math.min(12,Math.round((swipeStartY-motionEvent.getY())/(18*scale))));
                if(state.mode.equals("quests")&&state.number(0,0)==2)page=Math.max(0,page+(delta>0?1:-1));
                else if(delta!=0)this.listener.command("scroll",""+delta);
            }
            listTouch=swiping=false;pressed=pointer=-1;invalidate();return true;
        }
        if(actionMasked==MotionEvent.ACTION_CANCEL)listTouch=swiping=false;
        boolean z = false;
        if (actionMasked == 0) {
            this.localController = false;
            this.pointer = motionEvent.getPointerId(0);
            this.pressed = hit(motionEvent.getX(), motionEvent.getY());
            if(this.pressed>=0) {
                this.rippleSegment=this.hits.get(this.pressed).cardSegment;
                this.rippleStart=SystemClock.uptimeMillis();
            }
            this.hover = -1;
            invalidate();
            return true;
        }
        if (actionMasked == 1) {
            int i = this.pressed;
            if (this.pointer == motionEvent.getPointerId(0) && i == hit(motionEvent.getX(), motionEvent.getY())) {
                z = true;
            }
            this.pointer = -1;
            this.pressed = -1;
            if (z) {
                performClick();
                activate(i);
            }
            invalidate();
            return true;
        }
        if (actionMasked != 2) {
            if (actionMasked != 3) {
                return true;
            }
            this.pressed = -1;
            this.pointer = -1;
            invalidate();
            return true;
        }
        int i2 = this.pressed;
        if (i2 >= 0 && (i2 >= this.hits.size() || !this.hits.get(this.pressed).contains(motionEvent.getX() / this.scale, motionEvent.getY() / this.scale))) {
            this.pressed = -1;
            invalidate();
        }
        return true;
    }

    @Override
    public boolean onHoverEvent(MotionEvent motionEvent) {
        this.localController = false;
        this.hover = motionEvent.getActionMasked() == 10 ? -1 : hit(motionEvent.getX(), motionEvent.getY());
        invalidate();
        return true;
    }


    public boolean controller(int i, int i2) {
        Listener listener;
        Listener listener2;
        float fAbs;
        Listener listener3;
        Listener listener4;
        Listener listener5;
        int i3 = i;
        if(state.mode.equals("load")&&!gameMenu) {
            if(i3==108||i3==82||i3==102||i3==103){if(i2==0)showLoadOptions(!loadOptions);return true;}
            if(loadOptions&&(i3==97||i3==4||i3==52)){if(i2==0)showLoadOptions(false);return true;}
            if(!loadOptions&&(i3==96||i3==31||i3==66)){if(i2==0&&!busy&&!loading&&!launching&&this.listener!=null)this.listener.command("choose","0");return true;}
            return false; // The native window owns option highlighting and physical selection.
        }
        // Physical naming stays in the native game; its cursor is mirrored below.
        if(naming()&&!gameMenu)return false;
        if (i3 == 24 || i3 == 25 || i3 == 164 || i3 == 79) {
            return false;
        }
        if (this.nativeMenuOpen && this.state.mode.equals("menu") && !this.gameMenu && !this.infoOpen && !titleConfirm) {
            if (i3 != 45 && i3 != 51 && i3 != 102 && i3 != 103) {
                return false;
            }
            if (i2 == 0) {
                this.page = Math.max(0, this.page + ((i3 == 51 || i3 == 103) ? 1 : -1));
                this.hits.clear();
                invalidate();
            }
            return true;
        }
        boolean z = (!radialBattle() || this.gameMenu || this.moreOpen || this.infoOpen || this.hits.isEmpty() || this.loading || this.launching) ? false : true;
        if (z) {
            if (i3 == 97 || i3 == 52 || i3 == 4) {
                if (!MenuNavigation.canBack(this.state)) {
                    return false;
                }
                if (i2 == 0 && (listener5 = this.listener) != null) {
                    listener5.command("back", "");
                }
                return true;
            }
            if ((i3 < 19 || i3 > 22) && i3 != 96 && i3 != 31 && i3 != 66) {
                return false;
            }
            if (!this.localController) {
                for (int i4 = 0; i4 < this.hits.size(); i4++) {
                    if (this.hits.get(i4).op.equals("choose") && this.hits.get(i4).arg.equals("" + this.state.number(0, 0))) {
                        this.keyFocus = i4;
                    }
                }
            }
            this.localController = true;
        }
        if (this.state.mode.equals("companion") && !this.gameMenu && !this.moreOpen && !this.infoOpen) {
            this.localController = true;
            if (i3 == 52 || i3 == 4 || i3 == 97) {
                if (i2 == 0 && (listener3 = this.listener) != null) {
                    listener3.command("back", "");
                }
                return true;
            }
            if (i3 == 45 || i3 == 102 || i3 == 51 || i3 == 103) {
                if (i2 == 0 && (listener4 = this.listener) != null) {
                    listener4.command("companion-page", (i3 == 45 || i3 == 102) ? "-1" : "1");
                }
                return true;
            }
        }
        boolean z2 = this.gameMenu || titleConfirm;
        if (z2 || this.moreOpen || this.infoOpen) {
            if (i3 == 52 || i3 == 67 || i3 == 4) {
                i3 = 97;
            }
            if (i3 == 45) {
                i3 = 102;
            }
            if (i3 == 51) {
                i3 = 103;
            }
            this.localController = true;
            if (i3 == 97) {
                if (i2 == 0) {
                    if (titleConfirm) {
                        titleConfirm=false;localController=false;
                    } else if (this.guide || this.exitConfirm) {
                        this.exitConfirm = false;
                        this.guide = false;
                    } else if (this.moveDetail < 0 || !this.infoOpen) {
                        this.infoOpen = false;
                        this.moreOpen = false;
                        this.gameMenu = false;
                    } else {
                        this.moveDetail = -1;
                    }
                    this.hits.clear();
                    invalidate();
                }
                return true;
            }
            if (i3 == 102 || i3 == 103) {
                if (i2 == 0) {
                    if (this.moreOpen) {
                        this.toolsPage = Math.max(0, this.toolsPage + (i3 == 103 ? 1 : -1));
                    } else if (titleConfirm) {
                        return true;
                    } else if (z2) {
                        this.toolsPage = Math.max(0, this.toolsPage + (i3 == 103 ? 1 : -1));
                        this.keyFocus = 0;
                        this.exitConfirm = false;
                        this.guide = false;
                    } else {
                        int i5 = (this.infoTab + (i3 == 103 ? 1 : 3)) % 4;
                        this.infoTab = i5;
                        this.moveDetail = -1;
                        this.keyFocus = i5;
                    }
                    this.hits.clear();
                    invalidate();
                }
                return true;
            }
        } else if (!z && !this.state.mode.equals("companion") && (!naming() || !this.keyboardController)) {
            return false;
        }
        if (i3 < 19 || i3 > 22) {
            if (i3 != 96 && i3 != 31 && i3 != 66) {
                if (this.gameMenu || this.moreOpen || this.infoOpen || this.state.mode.equals("companion")) {
                    return true;
                }
                if (i3 == 97 || i3 == 67 || i3 == 52) {
                    if (i2 == 0 && (listener = this.listener) != null) {
                        listener.command("delete", "");
                    }
                } else if (i3 != 108) {
                    if (i3 != 102 && i3 != 103) {
                        return false;
                    }
                    if (i2 == 0) {
                        this.keyboardTab = this.keyboardTab == 0 ? 1 : 0;
                    }
                } else if (i2 == 0 && (listener2 = this.listener) != null) {
                    listener2.command("done", "");
                }
            } else if (i2 == 0) {
                activate(this.keyFocus);
            }
        } else if (!this.hits.isEmpty()) {
            int iMin = Math.min(this.keyFocus, this.hits.size() - 1);
            float f = Float.MAX_VALUE;
            Hit hit = this.hits.get(iMin);
            for (int i6 = 0; i6 < this.hits.size(); i6++) {
                Hit hit2 = this.hits.get(i6);
                if (hit2.enabled) {
                    float f2 = hit2.focusX - hit.focusX;
                    float f3 = hit2.focusY - hit.focusY;
                    boolean z3 = i3 == 21 || i3 == 22;
                    float f4 = z3 ? f2 : f3;
                    if (z3) {
                        f2 = f3;
                    }
                    if (i3 == 21 || i3 == 19) {
                        if (f4 < -1.0f) {
                            fAbs = Math.abs(f4) + (Math.abs(f2) * 2.5f);
                            if (fAbs < f) {
                                iMin = i6;
                                f = fAbs;
                            }
                        }
                    } else if (f4 > 1.0f) {
                        fAbs = Math.abs(f4) + (Math.abs(f2) * 2.5f);
                        if (fAbs < f) {
                            iMin = i6;
                            f = fAbs;
                        }
                    }
                }
            }
            this.keyFocus = iMin;
        }
        invalidate();
        return true;
    }
}
