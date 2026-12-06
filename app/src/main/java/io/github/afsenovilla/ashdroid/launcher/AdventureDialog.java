package io.github.afsenovilla.ashdroid.launcher;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import io.github.afsenovilla.ashdroid.ui.*;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;

/** Touch-menu enamel and lettering; native dialog buttons keep their normal semantics. */
public final class AdventureDialog {
    private AdventureDialog() {}
    private static final class Caption extends View {
        private final String title;
        private final KantoTheme theme=new KantoTheme();
        private final AnimeIcons art=new AnimeIcons();
        private final PokemonTypography type;
        Caption(Context c,CharSequence title){super(c);this.title=title.toString();type=new PokemonTypography(c);KantoArt.load(c);setContentDescription(title);if(android.os.Build.VERSION.SDK_INT>=28)setAccessibilityHeading(true);}
        @Override protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),(int)(76*getResources().getDisplayMetrics().density));}
        @Override protected void onDraw(Canvas canvas) {
            float d=getResources().getDisplayMetrics().density;int save=canvas.save();canvas.scale(d,d);float w=getWidth()/d,h=getHeight()/d;
            theme.panel(canvas,new RectF(5,6,w-5,h-5),KantoMenu.color("INFO"),false,true,false);
            art.draw(canvas,"POKEMON",34,h/2,43,true,UiMotion.enabled()?SystemClock.uptimeMillis():0,255);
            type.label(canvas,title,new RectF(64,12,w-17,h-12),21,true,true);canvas.restoreToCount(save);
            if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());
        }
    }
    public static class Builder extends AlertDialog.Builder {
        private final Context context;
        public Builder(Context context){super(context);this.context=context;}
        @Override public Builder setTitle(int title){return setTitle(context.getText(title));}
        @Override public Builder setTitle(CharSequence title) {
            setCustomTitle(new Caption(context,title));return this;
        }
        @Override public AlertDialog create() {
            AlertDialog dialog=super.create();
            dialog.setOnShowListener(ignored->style(dialog));return dialog;
        }
        private void style(AlertDialog dialog) {
                if(dialog.getWindow()!=null)dialog.getWindow().setBackgroundDrawable(new FusionChrome.Surface(context,KantoMenu.color("INFO"),false));
                float d=context.getResources().getDisplayMetrics().density;
                for(int which:new int[]{AlertDialog.BUTTON_POSITIVE,AlertDialog.BUTTON_NEGATIVE,AlertDialog.BUTTON_NEUTRAL}) {
                    android.widget.Button button=dialog.getButton(which);if(button==null)continue;
                    button.setAllCaps(false);button.setTextColor(KantoTheme.INK);button.setTextSize(14);
                    button.setBackground(new FusionChrome.Surface(context,KantoMenu.color(which==AlertDialog.BUTTON_POSITIVE?"POKEMON":"BAG"),false));
                    button.setBackgroundTintList(null);button.setPadding((int)(13*d),(int)(9*d),(int)(13*d),(int)(9*d));
                    button.setMinHeight((int)(44*d));
                }
        }
        @Override public AlertDialog show(){
            AlertDialog dialog=create();dialog.show();style(dialog);return dialog;
        }
    }
}
