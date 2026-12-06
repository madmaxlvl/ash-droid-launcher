package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.widget.FrameLayout;

/** The launcher landing page contains one game action, separate from game management. */
public final class ContinueScreen extends FrameLayout {
    private final CircularContinueButton button;
    private final PokemonTypography type;
    private final KantoTheme theme=new KantoTheme();
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String edition;
    public ContinueScreen(Context c,String edition,OnClickListener action){super(c);this.edition=edition;setWillNotDraw(false);type=new PokemonTypography(c);button=new CircularContinueButton(c);button.setOnClickListener(action);addView(button);}
    public CircularContinueButton button(){return button;}
    @Override protected void onMeasure(int w,int h){float d=getResources().getDisplayMetrics().density;int width=MeasureSpec.getSize(w),height=resolveSize((int)Math.min(440*d,getResources().getDisplayMetrics().heightPixels*.78f),h);setMeasuredDimension(width,height);int side=(int)Math.min(width*.8f,height*.76f);button.measure(MeasureSpec.makeMeasureSpec(side,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(side,MeasureSpec.EXACTLY));}
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){int side=button.getMeasuredWidth(),x=(getWidth()-side)/2,y=(getHeight()-side)/2;button.layout(x,y,x+side,y+side);}
    @Override protected void onDraw(Canvas canvas){float d=getResources().getDisplayMetrics().density;int save=canvas.save();canvas.scale(d,d);float w=getWidth()/d,h=getHeight()/d;theme.background(canvas,w,h);type.label(canvas,edition,new RectF(20,9,w-20,42),23,true,false);p.setTypeface(Typeface.DEFAULT);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(13);p.setColor(KantoTheme.MUTED);canvas.drawText("Your adventure is ready",w/2,h-17,p);canvas.restoreToCount(save);}
}
