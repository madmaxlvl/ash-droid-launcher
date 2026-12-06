package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.widget.Button;

/** Native focus/click/accessibility behavior with a comic sticker face. */
public final class ComicButton extends Button {
    private final KantoTheme theme=new KantoTheme();
    private final PokemonTypography type;
    public ComicButton(Context context) {
        super(context);type=new PokemonTypography(context);setAllCaps(false);setBackgroundColor(Color.TRANSPARENT);
        setMinHeight((int)(46*getResources().getDisplayMetrics().density));
    }
    @Override protected void onDraw(Canvas c) {
        float d=getResources().getDisplayMetrics().density;int save=c.save();c.scale(d,d);
        float w=getWidth()/d,h=getHeight()/d;
        theme.panel(c,new RectF(2,2,w-2,h-3),KantoMenu.color("BAG"),isFocused(),isEnabled(),isPressed());
        type.label(c,getText().toString(),new RectF(11,7,w-11,h-9),18,isEnabled(),true);c.restoreToCount(save);
    }
}
