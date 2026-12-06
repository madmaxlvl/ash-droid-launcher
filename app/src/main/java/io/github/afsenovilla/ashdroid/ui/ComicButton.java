package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.widget.Button;

/** Native focus/click/accessibility behavior with a comic sticker face. */
public final class ComicButton extends Button {
    private final KantoTheme theme=new KantoTheme();
    private final PokemonTypography type;
    private int tint=KantoMenu.color("BAG");
    public void accent(int color){tint=color;invalidate();}
    public ComicButton(Context context) {
        super(context);type=new PokemonTypography(context);setAllCaps(false);setBackgroundColor(Color.TRANSPARENT);
        setMinHeight((int)(46*getResources().getDisplayMetrics().density));
    }
    @Override protected void onDraw(Canvas c) {
        float d=getResources().getDisplayMetrics().density;int save=c.save();c.scale(d,d);
        float w=getWidth()/d,h=getHeight()/d;
        theme.panel(c,new RectF(2,2,w-2,h-3),tint,isFocused(),isEnabled(),isPressed());
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(isEnabled()?KantoTheme.mix(tint,isPressed()?KantoTheme.INK:Color.WHITE,isPressed()?.18f:.03f):0xffb8c5d3);
        c.drawRoundRect(6,6,w-6,h-9,4,4,p);
        type.label(c,getText().toString(),new RectF(11,7,w-11,h-9),18,isEnabled(),true);c.restoreToCount(save);
    }
}
