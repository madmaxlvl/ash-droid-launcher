package io.github.afsenovilla.ashdroid.ui;

import android.graphics.*;

/** Cel-shaded icon rigs: independent parts move, while the icon's bounds stay fixed. */
public final class CartoonIcons {
    private static final int INK=0xff172b49,WHITE=0xfffffff6,RED=0xffff5263,GOLD=0xffffce3d,
            TEAL=0xff35d4bd,BLUE=0xff459aef,DEEP=0xff3165ad;
    private static final int[] TILE_COLORS={RED,GOLD,TEAL,BLUE};
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final ToonEffects fx=new ToonEffects();
    private int alpha=255;
    public static boolean contains(String id) {
        switch(id){case "POKEMON":case "FIGHT":case "RUN":case "BAG":case "POKEDEX":case "PLAYER":
            case "SAVE":case "MENU":case "QUESTS":case "INFO":case "OPTIONS":case "APP_OPTIONS":case "GAME_OPTIONS":return true;default:return false;}
    }
    private void fill(Canvas c,int color){p.setStyle(Paint.Style.FILL);p.setColor(color);p.setAlpha(alpha);c.drawPath(path,p);}
    private void face(Canvas c,int color,float width){fill(c,color);p.setStyle(Paint.Style.STROKE);p.setColor(INK);p.setAlpha(alpha);p.setStrokeWidth(width);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
    private void round(Canvas c,float l,float t,float r,float b,float radius,int color,float stroke){path.reset();path.addRoundRect(l,t,r,b,radius,radius,Path.Direction.CW);face(c,color,stroke);}
    private void oval(Canvas c,float l,float t,float r,float b,int color,float stroke){path.reset();path.addOval(l,t,r,b,Path.Direction.CW);face(c,color,stroke);}
    private void line(Canvas c,float x,float y,float xx,float yy,int color,float width){p.setColor(color);p.setAlpha(alpha);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);c.drawLine(x,y,xx,yy,p);p.setStyle(Paint.Style.FILL);}
    private void polygon(Canvas c,int color,float stroke,float... points){path.reset();path.moveTo(points[0],points[1]);for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);path.close();face(c,color,stroke);}
    public boolean draw(Canvas c,String id,float x,float y,float size,boolean enabled,long time,int opacity) {
        if(!contains(id)||size<=0)return false;
        int save=c.save();c.translate(x-size/2,y-size/2);c.scale(size/100,size/100);c.clipRect(0,0,100,100);
        alpha=enabled?Math.max(0,Math.min(255,opacity)):Math.max(0,Math.min(255,opacity))*145/255;
        p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);p.setShader(null);
        float a=enabled&&time>0&&UiMotion.enabled()?UiMotion.amount():0;
        double t=time/1000.0;float wave=(float)Math.sin(t*3.1);
        // Disabled icons remain distinct and stationary, even if other icons are animated.
        int layer=alpha<255?c.saveLayerAlpha(0,0,100,100,alpha):c.save();alpha=255;
        switch(id) {
            case "POKEMON":ball(c,t,a);break;
            case "FIGHT":swords(c,t,a);break;
            case "RUN":shoe(c,t,a);break;
            case "BAG":bag(c,t,a);break;
            case "POKEDEX":dex(c,t,a);break;
            case "PLAYER":trainer(c,wave*a);break;
            case "SAVE":save(c,t,a);break;
            case "QUESTS":book(c,t,a,false);break;
            case "INFO":book(c,t,a,true);break;
            case "OPTIONS":case "APP_OPTIONS":gear(c,t,a);break;
            case "GAME_OPTIONS":tools(c,wave*a);break;
            default:menu(c,t,a);
        }
        c.restoreToCount(layer);c.restoreToCount(save);return true;
    }
    private void ball(Canvas c,double t,float a) {
        float phase=(float)(t%3.8)/1.6f;
        float wobble=phase<1?(float)(Math.sin(phase*Math.PI*4)*Math.sin(phase*Math.PI))*a:0;
        oval(c,24,84,78,92,0xffb3c7d7,0);
        int save=c.save();c.rotate(wobble*18,50,78);c.translate(0,-Math.abs(wobble)*3);
        oval(c,15,12,85,82,WHITE,4);
        path.reset();path.moveTo(16,47);path.cubicTo(16,2,84,2,84,47);path.close();face(c,RED,3.2f);
        path.reset();path.moveTo(72,23);path.quadTo(85,41,80,59);path.quadTo(71,76,53,80);path.lineTo(54,71);path.quadTo(76,61,72,23);path.close();fill(c,0xffe2c9a9);
        path.reset();path.moveTo(70,23);path.quadTo(82,34,84,46);path.lineTo(70,46);path.quadTo(75,32,65,24);path.close();fill(c,0xffd82e4e);
        line(c,16,47,84,47,INK,7);oval(c,35,32,65,62,INK,0);oval(c,40,37,60,57,WHITE,2);oval(c,46,43,54,51,0xffd0e7f0,0);
        line(c,27,31,30,26,WHITE,5);line(c,34,23,43,20,WHITE,4);
        c.restoreToCount(save);fx.star(c,84,18,5+Math.abs(wobble)*2,GOLD,15+wobble*15);
    }
    private void sword(Canvas c,float turn,boolean right) {
        int s=c.save();c.rotate(turn,50,53);if(right)c.scale(-1,1,50,50);
        polygon(c,WHITE,3,20,13,33,17,66,53,55,64,22,29);
        polygon(c,0xff9be5ef,0,25,23,32,24,62,55,57,59);
        line(c,24,16,55,51,WHITE,2.2f);
        round(c,49,54,73,63,2,GOLD,2.8f);c.rotate(-42,65,67);round(c,60,61,70,83,2,RED,2.5f);
        line(c,61,67,69,67,GOLD,1.5f);line(c,61,74,69,74,GOLD,1.5f);oval(c,59,81,72,90,GOLD,2.3f);c.restoreToCount(s);
    }
    private void swords(Canvas c,double t,float a) {
        float phase=(float)(t%2.4)/2.4f,clash=(float)Math.pow(Math.max(0,Math.sin(phase*Math.PI*2)),6)*a;
        fx.burst(c,50,48,25+clash*15,GOLD,-12+clash*12);
        sword(c,(-14+clash*14)*a,false);sword(c,(14-clash*14)*a,true);
        if(clash>.10f)fx.star(c,50,44,5+clash*10,WHITE,clash*45);
        line(c,8,37,14,39,INK,2);line(c,86,39,93,36,INK,2);
    }
    private void shoe(Canvas c,double t,float a) {
        float hop=Math.max(0,(float)Math.sin(t*7.2f))*a;
        int s=c.save();c.translate(0,-hop*8);c.rotate(hop*13-3*a,50,75);c.scale(-1,1,50,50);
        polygon(c,RED,3.6f,19,63,26,29,39,25,49,39,58,49,83,54,92,64,91,78,23,80,16,74);
        polygon(c,BLUE,2.5f,28,32,39,31,45,41,39,57,22,61);
        path.reset();path.moveTo(19,68);path.quadTo(48,78,91,67);path.lineTo(92,80);path.quadTo(58,90,20,82);path.close();face(c,WHITE,3.2f);
        line(c,25,77,83,77,0xffa4c6d4,1.7f);
        polygon(c,WHITE,2,38,25,45,29,51,40,45,43,35,34);
        for(int i=0;i<3;i++){float x=46+i*7,y=42+i*5;line(c,x-4,y,x+6,y+3,INK,4);line(c,x-4,y,x+6,y+3,WHITE,2);}
        polygon(c,GOLD,1.8f,56,56,63,60,74,57,70,64,60,65);
        for(int i=0;i<5;i++)line(c,28+i*12,81,30+i*12,85,INK,1.2f);
        c.restoreToCount(s);
        for(int i=0;i<3;i++){float xx=83+i*4;oval(c,xx,79+i*2,xx+7+hop*3,84+i*2,WHITE,1.3f);}
        line(c,78,32,91,28,TEAL,3);line(c,85,42,96,42,TEAL,2.5f);
    }
    private void bag(Canvas c,double t,float a) {
        float hop=Math.max(0,(float)Math.sin(t*3.8f))*a,flap=(.5f+.5f*(float)Math.sin(t*3.8f))*a;
        oval(c,22,86,78,94,0xffbfd0d9,0);int save=c.save();c.translate(0,-hop*4);c.rotate((float)Math.sin(t*3.8f)*a*3,50,75);
        round(c,35,9,65,29,9,INK,0);round(c,41,15,59,28,5,TEAL,2);
        round(c,9,43,28,80,5,TEAL,3);round(c,72,43,91,80,5,TEAL,3);
        round(c,21,25,79,89,11,GOLD,3.8f);round(c,29,57,71,81,5,0xffffed9a,2.7f);
        line(c,36,65,64,65,INK,2);round(c,45,63,52,71,1,RED,1.7f);
        int hinge=c.save();c.scale(1,1-flap*.32f,50,25);
        path.reset();path.moveTo(22,29);path.quadTo(50,17,78,29);path.lineTo(76,49);path.quadTo(50,62,24,49);path.close();face(c,0xffffa93c,3.2f);
        line(c,31,31,59,27,WHITE,2.5f);round(c,44,41,56,58,3,INK,1);round(c,47,44,53,52,1,TEAL,0);c.restoreToCount(hinge);
        line(c,14,52,21,52,WHITE,2);line(c,79,52,86,52,WHITE,2);c.restoreToCount(save);
        fx.star(c,85,22,4+flap*2,WHITE,-12);
    }
    private void dex(Canvas c,double t,float a) {
        float fold=(float)Math.sin(t*2.5f)*a;int save=c.save();c.rotate(fold*3,50,65);
        int left=c.save();c.scale(1-fold*.06f,1,49,50);
        round(c,7,17,49,86,5,RED,3.3f);round(c,11,38,44,72,3,WHITE,2.2f);round(c,16,43,39,66,1,INK,1.6f);
        line(c,19,48,31,46,0xff77dfdf,2);line(c,19,54,35,51,TEAL,1.4f);
        oval(c,12,21,28,37,WHITE,2);oval(c,16,25,24,33,BLUE,1.3f);oval(c,17,25,20,28,WHITE,0);
        oval(c,33,24,37,28,GOLD,1);oval(c,40,24,44,28,TEAL,1);round(c,17,77,25,81,1,GOLD,1);line(c,33,78,41,78,INK,2);c.restoreToCount(left);
        int right=c.save();c.scale(1+fold*.06f,1,49,50);round(c,50,13,92,86,5,RED,3.3f);
        round(c,55,20,87,47,2,INK,2);line(c,59,25,78,25,0xff5ce8ee,1.5f);line(c,59,31,83,31,DEEP,1.8f);
        for(int row=0;row<3;row++)for(int col=0;col<4;col++)round(c,56+col*7.8f,52+row*7.5f,62+col*7.8f,57.5f+row*7.5f,1,BLUE,1);
        oval(c,77,75,86,83,GOLD,1.7f);line(c,57,78,68,78,INK,2);c.restoreToCount(right);
        line(c,49,23,49,79,INK,3);c.restoreToCount(save);fx.star(c,89,12,4+Math.max(0,fold)*2,GOLD,fold*12);
    }
    private void trainer(Canvas c,float wave) {
        int s=c.save();c.rotate(wave*5,50,65);round(c,10,23,89,80,7,WHITE,3.5f);round(c,12,25,87,39,5,TEAL,0);line(c,12,39,87,39,INK,2);
        round(c,17,46,46,73,3,0xffb5dcec,1.4f);oval(c,25,47,38,61,0xffffd49e,2);
        path.reset();path.moveTo(21,72);path.quadTo(31,54,42,72);path.close();face(c,DEEP,1.5f);polygon(c,RED,1.6f,23,49,26,44,37,44,42,50);
        line(c,55,49,78,49,INK,2.3f);line(c,55,57,73,57,INK,2.3f);line(c,55,65,65,65,INK,2.3f);oval(c,72,64,82,74,GOLD,1.8f);c.restoreToCount(s);fx.star(c,83,16,4+Math.abs(wave)*2,GOLD,12);
    }
    private void save(Canvas c,double t,float a) {
        float hop=Math.max(0,(float)Math.sin(t*3.6f))*a;int s=c.save();c.translate(0,-hop*4);
        polygon(c,DEEP,3.5f,18,13,72,13,85,26,85,88,17,88,17,18);round(c,29,14,65,37,2,WHITE,2);round(c,51,17,59,33,1,INK,0);
        round(c,27,49,74,87,3,WHITE,2.5f);line(c,35,73,65,73,0xff8eb5cf,2);line(c,35,80,61,80,0xff8eb5cf,2);
        polygon(c,TEAL,2.2f,45,41,57,41,57,53,66,53,51,68,36,53,45,53);c.restoreToCount(s);fx.star(c,82,13,4+hop*4,GOLD,hop*30);
    }
    private void book(Canvas c,double t,float a,boolean opened) {
        float wave=(float)Math.sin(t*3)*a;
        if(opened) {
            polygon(c,RED,3,9,26,47,18,51,25,88,19,91,83,52,88,10,81);
            path.reset();path.moveTo(14,24);path.quadTo(31,16,50,28);path.quadTo(68,16,85,24);path.lineTo(85,76);path.quadTo(68,69,50,81);path.quadTo(32,69,14,76);path.close();face(c,WHITE,2.7f);
            line(c,50,28,50,81,INK,2);for(int i=0;i<5;i++){line(c,22,34+i*7,41,37+i*7,0xff829fb7,1.6f);line(c,59,37+i*7,78,34+i*7,0xff829fb7,1.6f);}
            int s=c.save();c.scale(.8f+wave*.15f,1,50,28);polygon(c,0xffffe49b,1.5f,50,28,65,24,64,73,50,81);c.restoreToCount(s);fx.star(c,89,15,4+Math.abs(wave)*2,GOLD,20);
        } else {
            int s=c.save();c.rotate(wave*4,50,65);round(c,19,15,79,88,6,0xffab5a35,3.5f);round(c,27,18,78,84,3,WHITE,2);round(c,18,12,72,83,5,0xffd7803d,3);
            line(c,26,17,26,76,0xffffcc66,2.5f);round(c,58,23,82,35,3,GOLD,2);round(c,58,62,82,74,3,GOLD,2);
            oval(c,34,32,60,59,GOLD,2);line(c,47,37,47,46,INK,3);oval(c,45.5f,50,48.5f,53,INK,0);
            polygon(c,RED,1.5f,39,82,39,94,45,89,51,94,51,82);c.restoreToCount(s);fx.star(c,83,15,5+Math.abs(wave)*2,WHITE,12);
        }
    }
    private void gear(Canvas c,double t,float a) {
        int s=c.save();c.rotate(a<1?(float)Math.sin(t*2)*12*a:(float)(t%8)*45,50,50);path.reset();
        for(int i=0;i<32;i++){double angle=i*Math.PI/16;float r=i%4<2?39:31;float x=50+(float)Math.cos(angle)*r,y=50+(float)Math.sin(angle)*r;if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}path.close();face(c,GOLD,3.2f);
        oval(c,24,24,76,76,0xffffe79b,2.3f);oval(c,32,32,68,68,WHITE,2.4f);oval(c,40,40,60,60,TEAL,2.4f);c.restoreToCount(s);
        line(c,28,28,34,23,WHITE,3);fx.star(c,86,15,4,WHITE,12);
    }
    private void tools(Canvas c,float wave) {
        int s=c.save();c.rotate(wave*8,50,50);line(c,28,78,72,30,INK,12);line(c,28,78,72,30,0xffb9dce7,7);oval(c,23,73,34,84,TEAL,2);
        polygon(c,WHITE,2.8f,62,32,60,19,69,25,80,17,83,30,72,41);line(c,25,24,78,77,INK,10);line(c,25,24,78,77,WHITE,5);line(c,61,62,79,80,RED,11);line(c,66,65,81,80,GOLD,2);c.restoreToCount(s);fx.star(c,17,20,4,GOLD,12);
    }
    private void menu(Canvas c,double t,float a) {
        round(c,13,16,87,86,9,WHITE,3.5f);round(c,15,18,85,30,7,DEEP,0);line(c,17,30,83,30,INK,2);
        for(int i=0;i<4;i++){float pulse=Math.max(0,(float)Math.sin(t*4-i*1.4f))*a;int s=c.save();float x=34+(i%2)*31,y=46+(i/2)*26;c.scale(1+pulse*.08f,1-pulse*.04f,x,y);round(c,x-11,y-9,x+11,y+9,3,TILE_COLORS[i],2.2f);line(c,x-6,y-4,x+2,y-4,WHITE,2);c.restoreToCount(s);}
    }
}
