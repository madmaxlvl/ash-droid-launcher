package io.github.afsenovilla.ashdroid.launcher;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import io.github.afsenovilla.ashdroid.ui.KantoTheme;

/** Shared game-style dialog title; native buttons keep accessibility and keyboard behavior. */
public final class AdventureDialog {
    private AdventureDialog() {}
    public static class Builder extends AlertDialog.Builder {
        private final Context context;
        public Builder(Context context){super(context);this.context=context;}
        @Override public Builder setTitle(int title){return setTitle(context.getText(title));}
        @Override public Builder setTitle(CharSequence title) {
            float d=context.getResources().getDisplayMetrics().density;
            LinearLayout header=new LinearLayout(context);header.setOrientation(LinearLayout.VERTICAL);header.setPadding((int)(22*d),(int)(16*d),(int)(22*d),(int)(14*d));
            GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xff142d50,0xff2c6095});bg.setCornerRadii(new float[]{14*d,14*d,14*d,14*d,0,0,0,0});header.setBackground(bg);
            TextView brand=new TextView(context);brand.setText("POKÉFUSION DS");brand.setTextSize(10);brand.setTextColor(0xff8cdde9);brand.setLetterSpacing(.14f);header.addView(brand);
            TextView text=new TextView(context);text.setText(title);text.setTextSize(20);text.setTextColor(Color.WHITE);text.setTypeface(Typeface.DEFAULT_BOLD);text.setPadding(0,(int)(5*d),0,0);header.addView(text);
            View accent=new View(context);accent.setBackgroundColor(KantoTheme.SELECTED);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams((int)(36*d),(int)(3*d));lp.topMargin=(int)(9*d);header.addView(accent,lp);
            setCustomTitle(header);return this;
        }
    }
}
