package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

/** Resolution-independent menu artwork: all paths, no character or background images. */
public final class FusionChrome {
    public static final int INK=0xffedf6ff, MINT=0xff66f2da, RED=0xffff617e, GOLD=0xffffd078, EDGE=0xff7f99b8;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path(), segment=new Path();
    private final PathMeasure measure=new PathMeasure();
    private final Matrix matrix=new Matrix();
    private final RectF rect=new RectF();
    private final LinearGradient face=new LinearGradient(0,0,0,1,new int[]{0xff2b3e5c,0xff15243d},null,Shader.TileMode.CLAMP);
    private final LinearGradient focus=new LinearGradient(0,0,0,1,new int[]{0xff2b6172,0xff1a334f},null,Shader.TileMode.CLAMP);
    private final LinearGradient muted=new LinearGradient(0,0,0,1,new int[]{0xff1a273d,0xff142037},null,Shader.TileMode.CLAMP);
    private final LinearGradient space=new LinearGradient(0,0,1,1,new int[]{0xff091223,0xff142c43,0xff101729},null,Shader.TileMode.CLAMP);
    private final RadialGradient glow=new RadialGradient(0,0,1,new int[]{0x3651cbbc,0x0051cbbc},null,Shader.TileMode.CLAMP);
    private final LinearGradient[] battleFaces={
        new LinearGradient(0,0,0,1,new int[]{0xffff7441,0xffe52c58,0xff9d165e},null,Shader.TileMode.CLAMP),
        new LinearGradient(0,0,0,1,new int[]{0xffffd34b,0xffdf921a,0xff885015},null,Shader.TileMode.CLAMP),
        new LinearGradient(0,0,0,1,new int[]{0xff8bdd58,0xff2ca763,0xff12625a},null,Shader.TileMode.CLAMP),
        new LinearGradient(0,0,0,1,new int[]{0xff4de1dd,0xff1598bd,0xff254d91},null,Shader.TileMode.CLAMP)
    };

    private void shape(RectF r,float cut) {
        cut=Math.min(cut,Math.min(r.width(),r.height())*.25f);path.reset();
        path.moveTo(r.left+cut,r.top);path.lineTo(r.right-cut,r.top);path.lineTo(r.right,r.top+cut);
        path.lineTo(r.right,r.bottom-cut);path.lineTo(r.right-cut,r.bottom);path.lineTo(r.left+cut,r.bottom);
        path.lineTo(r.left,r.bottom-cut);path.lineTo(r.left,r.top+cut);path.close();
    }
    private void fill(Canvas c,int color) {p.setStyle(Paint.Style.FILL);p.setColor(color);p.setShader(null);c.drawPath(path,p);}
    private void stroke(Canvas c,int color,float width) {p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setColor(color);p.setShader(null);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
    private void shader(Canvas c,RectF r,LinearGradient gradient) {
        matrix.setScale(r.width(),r.height());matrix.postTranslate(r.left,r.top);gradient.setLocalMatrix(matrix);
        p.setShader(gradient);p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);c.drawPath(path,p);p.setShader(null);
    }
    public void panel(Canvas c,RectF r,boolean active,boolean enabled,boolean down,int accent,long time) {
        c.save();c.translate(0,3);shape(r,7);fill(c,0x88020712);c.restore();
        shape(r,7);fill(c,enabled?0xff071324:0xff101a2c);
        stroke(c,active?accent:0xff506684,active?1.5f:.8f);
        rect.set(r);rect.inset(2,2);if(down)rect.top+=1.5f;shape(rect,5);shader(c,rect,!enabled?muted:active?focus:face);
        stroke(c,active?0x774de8d3:0x274f749e,.7f);
        p.setColor(enabled?0x587fa3cc:0x286080a0);p.setStrokeWidth(.7f);
        c.drawLine(r.left+8,r.top+3,r.right-8,r.top+3,p);
        // An inset corner and separate lower lip give a tactile, shaped face.
        p.setColor(active?accent:0xff526b90);p.setStrokeWidth(1.2f);
        c.drawLine(r.right-17,r.bottom-3,r.right-8,r.bottom-3,p);
        c.drawLine(r.right-8,r.bottom-3,r.right-3,r.bottom-8,p);
        if(active && enabled) {
            p.setColor(accent);c.drawRoundRect(r.left+4,r.top+8,r.left+6,r.bottom-8,1,1,p);
            if(UiMotion.enabled()) {
                shape(r,7);measure.setPath(path,true);float length=measure.getLength();
                float start=(time%2400)/2400f*length;segment.reset();measure.getSegment(start,Math.min(length,start+length*.16f),segment,true);
                if(start+length*.16f>length)measure.getSegment(0,start+length*.16f-length,segment,true);
                p.setColor(0xffd6fff7);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);c.drawPath(segment,p);p.setStyle(Paint.Style.FILL);
            }
        }
    }
    private void battleShape(RectF r,String id) {
        float cut=Math.min(10,r.height()*.22f),bend=Math.min(9,r.width()*.10f);
        path.reset();path.moveTo(r.left+cut,r.top);path.lineTo(r.right-cut,r.top);
        path.quadTo(r.right,r.top,r.right,r.top+cut);
        path.quadTo(r.right-bend,r.centerY(),r.right,r.bottom-cut);
        path.quadTo(r.right,r.bottom,r.right-cut,r.bottom);path.lineTo(r.left+cut,r.bottom);
        path.quadTo(r.left,r.bottom,r.left,r.bottom-cut);
        if(id.equals("FIGHT"))path.quadTo(r.left+bend*2,r.centerY(),r.left,r.top+cut);
        else path.quadTo(r.left+bend*.4f,r.centerY(),r.left,r.top+cut);
        path.quadTo(r.left,r.top,r.left+cut,r.top);path.close();
    }
    public void battlePanel(Canvas c,RectF r,int color,boolean active,boolean enabled,boolean down,String crest,long time) {
        c.save();c.translate(0,3);battleShape(r,crest);fill(c,0xaa020916);c.restore();
        battleShape(r,crest);fill(c,0xff091324);stroke(c,enabled?color:EDGE,active?2.1f:1.0f);
        rect.set(r);rect.inset(3,3);if(down)rect.top+=1.5f;battleShape(rect,crest);
        int index=crest.equals("FIGHT")?0:crest.equals("BAG")?1:crest.equals("POKEMON")?2:3;
        shader(c,rect,enabled?battleFaces[index]:muted);stroke(c,enabled?0xaaffffff:0x336d87a3,.6f);
        c.save();c.clipPath(path);
        float tilt=UiMotion.enabled()?(float)Math.sin(time/2100.0)*4*UiMotion.amount():0;
        p.setColor(enabled?0x23ffffff:0x0affffff);path.reset();path.moveTo(r.left-20,r.bottom);path.lineTo(r.right-18+tilt,r.top);path.lineTo(r.right+10,r.top);path.lineTo(r.left+8+tilt,r.bottom);path.close();c.drawPath(path,p);
        p.setColor(enabled?0x32ffffff:0x127f99b8);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);
        c.drawCircle(r.right-8,r.top+8,Math.min(r.width(),r.height())*.72f,p);p.setStyle(Paint.Style.FILL);c.restore();
        if(active&&enabled){
            battleShape(r,crest);stroke(c,0xfff2fff8,.9f);
            if(UiMotion.enabled()){
                measure.setPath(path,true);float length=measure.getLength(),start=(time%2200)/2200f*length;
                segment.reset();measure.getSegment(start,Math.min(length,start+length*.2f),segment,true);
                if(start+length*.2f>length)measure.getSegment(0,start+length*.2f-length,segment,true);
                p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);c.drawPath(segment,p);p.setStyle(Paint.Style.FILL);
            }
        }
    }
    public void background(Canvas c,float w,float h,long time) {
        rect.set(0,0,w,h);shape(rect,0);shader(c,rect,space);
        float drift=UiMotion.enabled()?(float)Math.sin(time/5000.0)*8*UiMotion.amount():0;
        matrix.setScale(w*.75f,w*.75f);matrix.postTranslate(w*.75f+drift,h*.23f);glow.setLocalMatrix(matrix);
        p.setColor(Color.WHITE);p.setShader(glow);c.drawRect(0,0,w,h,p);p.setShader(null);
        // Broken orbital arcs and offset rails, never a flashing screen overlay.
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.6f);p.setColor(0x124cb4ca);
        for(float x=-h;x<w;x+=28)c.drawLine(x,0,x+h,h,p);
        float radius=Math.min(w,h)*.58f;rect.set(w*.78f-radius,h*.50f-radius,w*.78f+radius,h*.50f+radius);
        p.setStrokeWidth(.9f);p.setColor(0x2355bdc7);c.drawArc(rect,-40+drift,210,false,p);
        rect.inset(10,10);p.setColor(0x21496995);c.drawArc(rect,160-drift,155,false,p);
        p.setStyle(Paint.Style.FILL);p.setColor(0x304acec7);
        for(int i=0;i<7;i++) {
            float x=(i*67+31)%(int)Math.max(1,w), y=(i*41+53)%(int)Math.max(1,h);
            float offset=UiMotion.enabled()?(float)Math.sin(time/1800.0+i)*3*UiMotion.amount():0;
            c.drawCircle(x,y+offset,i%3==0?1.1f:.65f,p);
        }
    }
    /** Abstract, code-drawn crests. Real game sprites can still be used by the caller. */
    public void crest(Canvas c,String id,float x,float y,float size,int color) {
        c.save();c.translate(x,y);c.scale(size/50,size/50);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.4f);p.setStrokeCap(Paint.Cap.ROUND);
        if(id.equals("FIGHT")) {
            path.reset();path.moveTo(-6,21);path.cubicTo(-30,10,-16,-8,-8,-15);path.cubicTo(-10,-5,-4,0,-1,-2);
            path.cubicTo(9,-9,7,-17,5,-23);path.cubicTo(26,-9,27,8,12,20);path.lineTo(8,7);path.lineTo(-1,14);path.close();
            c.drawPath(path,p);path.reset();path.moveTo(-4,7);path.lineTo(6,-8);path.lineTo(3,2);path.lineTo(12,0);c.drawPath(path,p);
        } else if(id.equals("BAG")) {
            rect.set(-16,-12,16,21);c.drawRoundRect(rect,5,5,p);rect.set(-9,-22,9,-7);c.drawArc(rect,180,180,false,p);
            c.drawLine(-16,-2,16,-2,p);rect.set(-8,3,8,15);c.drawRoundRect(rect,2,2,p);c.drawLine(-3,2,-3,7,p);c.drawLine(3,2,3,7,p);
        } else if(id.equals("POKEMON")||id.equals("POKEDEX")) {
            if(id.equals("POKEDEX")){rect.set(-17,-22,17,22);c.drawRoundRect(rect,3,3,p);c.drawCircle(-9,-15,2,p);c.drawLine(-8,15,8,15,p);}
            c.drawCircle(0,0,id.equals("POKEMON")?20:11,p);c.drawCircle(0,0,id.equals("POKEMON")?6:4,p);
            c.drawLine(id.equals("POKEMON")?-20:-11,0,-6,0,p);c.drawLine(6,0,id.equals("POKEMON")?20:11,0,p);
            if(id.equals("POKEMON")){rect.set(-25,-25,25,25);c.drawArc(rect,210,70,false,p);c.drawArc(rect,30,70,false,p);}
        } else if(id.equals("RUN")) {
            c.save();c.rotate(-24);rect.set(-15,-19,-4,2);c.drawOval(rect,p);rect.set(4,-7,15,14);c.drawOval(rect,p);
            c.drawCircle(-9,-25,3,p);c.drawCircle(9,-13,3,p);c.restore();
        } else if(id.equals("PLAYER")) {
            rect.set(-22,-15,22,16);c.drawRoundRect(rect,3,3,p);c.drawCircle(-10,-4,5,p);c.drawArc(-18,2,-2,14,180,180,false,p);
            c.drawLine(2,-6,14,-6,p);c.drawLine(2,2,14,2,p);c.drawLine(2,9,10,9,p);
        } else if(id.equals("SAVE")) {
            path.reset();path.moveTo(-15,-22);path.lineTo(16,-22);path.lineTo(21,-16);path.lineTo(21,21);path.lineTo(-15,21);path.close();c.drawPath(path,p);
            c.drawLine(-8,-14,11,-14,p);c.drawLine(-8,-7,11,-7,p);c.drawLine(-8,2,8,2,p);c.drawLine(-8,11,5,11,p);c.drawLine(-20,-17,-20,15,p);
        } else if(id.equals("OPTIONS")) {
            for(int i=0;i<8;i++){c.save();c.rotate(i*45);c.drawLine(0,-17,0,-23,p);c.restore();}c.drawCircle(0,0,16,p);c.drawCircle(0,0,7,p);
        } else if(id.equals("POKENAV")) {
            rect.set(-16,-23,16,23);c.drawRoundRect(rect,5,5,p);rect.set(-11,-16,11,9);c.drawRoundRect(rect,2,2,p);
            path.reset();path.moveTo(-7,4);path.lineTo(-2,-7);path.lineTo(3,-1);path.lineTo(7,-11);c.drawPath(path,p);c.drawCircle(0,16,2,p);
        } else {
            for(int i=0;i<4;i++){rect.set(-17+(i%2)*19,-17+(i/2)*19,-4+(i%2)*19,-4+(i/2)*19);c.drawRoundRect(rect,2,2,p);}
        }
        p.setStyle(Paint.Style.FILL);p.setStrokeCap(Paint.Cap.BUTT);c.restore();
    }

    /** Android controls share the same bevels and focus tracing as Canvas menus. */
    public static final class Surface extends Drawable implements Runnable {
        private final FusionChrome chrome=new FusionChrome();private final RectF bounds=new RectF();
        private final int accent;private final float density;private final boolean backdrop;
        private boolean focused,pressed;private int alpha=255;
        public Surface(Context c,int accent,boolean backdrop) {this.accent=accent;this.backdrop=backdrop;density=c.getResources().getDisplayMetrics().density;UiMotion.read(c);}
        @Override public void draw(Canvas canvas) {
            Rect b=getBounds();if(alpha<255)canvas.saveLayerAlpha(b.left,b.top,b.right,b.bottom,alpha);else canvas.save();canvas.translate(b.left,b.top);canvas.scale(density,density);
            float w=b.width()/density,h=b.height()/density;long t=SystemClock.uptimeMillis();
            if(backdrop)chrome.background(canvas,w,h,t);else{bounds.set(0,0,w,h);chrome.panel(canvas,bounds,focused,isEnabled(),pressed,accent,t);}
            canvas.restore();if((backdrop||focused)&&UiMotion.enabled()&&visibleHost())scheduleSelf(this,SystemClock.uptimeMillis()+UiMotion.interval());
        }
        private boolean isEnabled(){for(int i:getState())if(i==android.R.attr.state_enabled)return true;return getState().length==0;}
        private boolean visibleHost(){Drawable.Callback cb=getCallback();for(int i=0;i<6&&cb instanceof Drawable;i++)cb=((Drawable)cb).getCallback();return isVisible()&&cb instanceof View&&((View)cb).isAttachedToWindow()&&((View)cb).isShown()&&((View)cb).getWindowVisibility()==View.VISIBLE;}
        @Override public boolean isStateful(){return true;}
        @Override protected boolean onStateChange(int[] state){focused=pressed=false;for(int i:state){if(i==android.R.attr.state_focused||i==android.R.attr.state_selected)focused=true;if(i==android.R.attr.state_pressed){focused=true;pressed=true;}}invalidateSelf();return true;}
        @Override public boolean setVisible(boolean visible,boolean restart){if(!visible)unscheduleSelf(this);return super.setVisible(visible,restart);}
        @Override public void run(){if(visibleHost()&&UiMotion.enabled())invalidateSelf();else unscheduleSelf(this);}
        @Override public void setAlpha(int value){alpha=value;invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
