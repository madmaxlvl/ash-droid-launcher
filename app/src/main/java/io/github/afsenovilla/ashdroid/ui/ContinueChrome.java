package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;

/** A single circular action. No surrounding menu sectors or placeholder choices. */
public final class ContinueChrome {
    private final KantoMenu menu;
    private final OrbitChrome orbit=new OrbitChrome();
    private KantoMenu.Segment circle;
    private float width,height;
    public ContinueChrome(Context c){KantoArt.load(c);menu=new KantoMenu(c);}
    public KantoMenu.Segment layout(float w,float h) {
        if(circle==null||width!=w||height!=h) {
            width=w;height=h;float r=Math.min(w,h)*.43f;Path shape=new Path();shape.addCircle(w/2,h/2,r,Path.Direction.CW);
            circle=new KantoMenu.Segment(shape,w/2,h/2,r*1.42f,r*1.42f);
        }
        return circle;
    }
    public void draw(Canvas c,float w,float h,String label,boolean enabled,boolean focus,boolean pressed,long time) {
        KantoMenu.Segment s=layout(w,h);float r=s.bounds.width()/2;
        orbit.draw(c,w/2,h/2,r+5,time);
        menu.button(c,s,"POKEMON",label,enabled,focus,pressed,time);menu.label(c,s,"POKEMON",label,enabled,focus);
    }
}
