package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.widget.Button;

/** Native Button semantics with the same enamel, artwork and lettering as the touch wheel. */
public final class MenuActionButton extends Button {
    private final KantoTheme theme=new KantoTheme();
    private final AnimeIcons art=new AnimeIcons();
    private final PokemonTypography type;
    public MenuActionButton(Context context){super(context);KantoArt.load(context);type=new PokemonTypography(context);setBackgroundColor(Color.TRANSPARENT);setAllCaps(false);setMinHeight((int)(64*getResources().getDisplayMetrics().density));}
    @Override protected void onDraw(Canvas canvas) {
        float d=getResources().getDisplayMetrics().density;int save=canvas.save();canvas.scale(d,d);
        float w=getWidth()/d,h=getHeight()/d;RectF box=new RectF(2,3,w-2,h-4);
        theme.panel(canvas,box,KantoMenu.color("POKEMON"),isFocused(),isEnabled(),isPressed());
        long time=UiMotion.enabled()?SystemClock.uptimeMillis():0;
        art.draw(canvas,"POKEMON",h*.49f,h*.48f,Math.min(46,h-14),isEnabled(),time,255);
        type.label(canvas,getText().toString(),new RectF(h-2,8,w-15,h-9),23,isEnabled(),true);
        canvas.restoreToCount(save);
        if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());
    }
}
