package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import io.github.afsenovilla.ashdroid.ui.*;
import java.io.File;
import java.util.regex.*;

/** Live installation UI; percentages and transfer details come from the actual worker. */
public final class InstallationProgress extends LinearLayout {
    private static final Pattern PERCENT=Pattern.compile("^(?:Downloading|Download|Installing): (~?[0-9]{1,3})%");
    private final TextView heading,percent,detail;
    private final ProgressBar bar;
    private final View scene;
    private int phase;
    public InstallationProgress(Context c,String edition,File destination) {
        super(c);setBackgroundColor(KantoTheme.PAPER);float d=getResources().getDisplayMetrics().density;setOrientation(VERTICAL);setPadding((int)(22*d),(int)(10*d),(int)(22*d),(int)(16*d));
        KantoArt.load(c);
        scene=new View(c) {
            final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final AnimeIcons art=new AnimeIcons();
            @Override protected void onDraw(Canvas c) {
                super.onDraw(c);int save=c.save();c.scale(d,d);float w=getWidth()/d,h=getHeight()/d;
                long time=UiMotion.enabled()?SystemClock.uptimeMillis():0;
                p.setColor(0xffe6f1ff);c.drawRoundRect(0,0,w,h,12,12,p);
                float x=w*.25f;art.draw(c,"POKEMON",x,h*.47f,48,true,time,255);
                p.setColor(0xff80b4dc);
                for(int i=0;i<5;i++) {
                    float pulse=time>0?(float)(.5+.5*Math.sin(time/220.0-i)):1;
                    p.setAlpha((int)(80+150*pulse));c.drawCircle(w*.40f+i*w*.055f,h*.45f,2.2f,p);
                }
                p.setAlpha(255);art.draw(c,phase==3?"SAVE":"BAG",w*.79f,h*.46f,48,true,time,255);
                p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(9);
                String[] stages={"TRANSFER","UNPACK","CHECK","READY"};
                for(int i=0;i<4;i++){p.setColor(i<=phase?KantoTheme.BLUE:KantoTheme.MUTED);c.drawText(stages[i],w*(i+.5f)/4,h-7,p);}
                c.restoreToCount(save);
                if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());
            }
        };
        addView(scene,new LayoutParams(-1,(int)(84*d)));
        heading=text(edition+" · Preparing installation",19,true);addView(heading);
        percent=text("Preparing…",24,true);percent.setTextColor(KantoTheme.BLUE);addView(percent);
        bar=new ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setIndeterminate(true);bar.setProgressTintList(ColorStateList.valueOf(KantoTheme.BLUE));bar.setIndeterminateTintList(ColorStateList.valueOf(KantoTheme.BLUE));addView(bar,new LayoutParams(-1,(int)(12*d)));
        detail=text("Checking the selected destination…",14,false);detail.setMinLines(2);addView(detail);
        TextView target=text("INSTALLING TO\n"+destination.getAbsolutePath(),11,false);target.setTextColor(KantoTheme.MUTED);target.setTextIsSelectable(true);addView(target);
    }
    private TextView text(String value,int size,boolean bold) {
        TextView t=new TextView(getContext());t.setText(value);t.setTextSize(size);t.setTextColor(KantoTheme.INK);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);int pad=(int)(5*getResources().getDisplayMetrics().density);t.setPadding(0,pad,0,pad);return t;
    }
    public void update(String message) {
        detail.setText(message);Matcher match=PERCENT.matcher(message);
        if(match.find()){bar.setIndeterminate(false);bar.setProgress(Math.min(100,Integer.parseInt(match.group(1).replace("~",""))));percent.setText(match.group(1)+"%");}
        else{bar.setIndeterminate(true);percent.setText("Working…");}
        if(message.startsWith("Installed")||message.startsWith("Imported")){phase=3;heading.setText("Your adventure is ready");bar.setIndeterminate(false);bar.setProgress(100);percent.setText("100%");}
        else if(message.startsWith("Installing")||message.startsWith("Importing")){phase=1;heading.setText("Unpacking your adventure");}
        else if(message.contains("Checking archive")||message.contains("Validating")){phase=2;heading.setText("Checking game files");}
        else{phase=0;heading.setText("Preparing your adventure");}
        scene.invalidate();
    }
    public void stopping(){heading.setText("Stopping installation…");percent.setText("Please wait");detail.setText("Finishing the current file operation and clearing temporary files. Your existing game and saves are kept.");}
}
