package org.libsdl.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import io.github.afsenovilla.ashdroid.launcher.GameInstaller;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Game-scene-driven DS-style surface. Only commands reported by Ruby are interactive. */
final class FusionSceneSurface {
    private final File game,dir; private final Context context; private final Runnable changed;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Map<String,Bitmap> icons=new HashMap<>();
    private final String token=UUID.randomUUID().toString();
    private boolean running,upper=true,symbols; private long heartbeat,lastStamp; private int sequence;
    private String raw="",mode="idle",scene=""; private String[] data=new String[0];
    private static final int INK=0xff263c48, CREAM=0xfff5fff6, GREEN=0xffa7d9a6, DARK=0xff245e54;
    FusionSceneSurface(Activity activity,Context context,Runnable changed){this.context=context;this.changed=changed;game=GameInstaller.gameDir(activity);dir=new File(game,".pfd-ui");}
    private final Runnable task=new Runnable(){public void run(){if(!running)return;tick();handler.postDelayed(this,140);}};
    void start(){if(running)return;running=true;if(!dir.isDirectory()&&!dir.mkdirs()){running=false;return;}File[] files=dir.listFiles();for(File f:files==null?new File[0]:files){if(f.getName().endsWith(".cmd")||f.getName().endsWith(".tmp"))f.delete();}handler.post(task);}
    void stop(){running=false;handler.removeCallbacks(task);new File(dir,"ready").delete();mode="idle";raw="";}
    private static String read(File f,int max)throws IOException{
        try(InputStream in=new FileInputStream(f);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(out.size()+n>max)throw new IOException("Scene message too large");out.write(buf,0,n);}return new String(out.toByteArray(),StandardCharsets.UTF_8);}
    }
    private static void atomic(File dest,String value)throws IOException{
        File tmp=new File(dest.getPath()+".tmp");try(FileOutputStream out=new FileOutputStream(tmp)){out.write(value.getBytes(StandardCharsets.UTF_8));}if(!tmp.renameTo(dest)){tmp.delete();throw new IOException("Cannot write scene bridge");}
    }
    private void tick(){
        try{
            long now=System.currentTimeMillis();if(now-heartbeat>400){atomic(new File(dir,"ready"),token);heartbeat=now;}
            File f=new File(dir,"state");long stamp=f.lastModified();
            if(stamp==0||Math.abs(now-stamp)>1700){clear();return;}
            if(stamp==lastStamp)return;lastStamp=stamp;
            String s=read(f,65536);if(s.equals(raw))return;
            String[] lines=s.split("\n");if(lines.length<3){clear();return;}
            for(int i=0;i<lines.length;i++)lines[i]=new String(Base64.decode(lines[i],Base64.DEFAULT),StandardCharsets.UTF_8);
            if(!token.equals(lines[0])){clear();return;}
            if(!scene.equals(lines[2])&&lines[1].equals("name")){upper=true;symbols=false;}
            raw=s;mode=lines[1];scene=lines[2];data=Arrays.copyOfRange(lines,3,lines.length);changed.run();
        }catch(Exception e){clear();}
    }
    private void clear(){if(!raw.isEmpty()||!mode.equals("idle")){raw="";mode="idle";scene="";data=new String[0];changed.run();}}
    private void send(String op,String arg){if(!running||scene.isEmpty()||System.currentTimeMillis()-lastStamp>1700)return;try{
        StringBuilder msg=new StringBuilder();for(String field:new String[]{token,scene,op,arg})msg.append(Base64.encodeToString(field.getBytes(StandardCharsets.UTF_8),Base64.NO_WRAP)).append('\n');
        atomic(new File(dir,String.format(Locale.ROOT,"%020d-%06d.cmd",System.nanoTime(),sequence++)),msg.toString());
    }catch(IOException e){android.util.Log.w("PokeFusionDS","Scene command failed",e);}}
    private int dp(float n){return Math.round(context.getResources().getDisplayMetrics().density*n);}
    private GradientDrawable bg(int fill,int outline,float radius){GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadius(dp(radius));g.setStroke(dp(2),outline);return g;}
    private TextView text(String s,int color,float size,boolean bold){TextView t=new TextView(context);t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setIncludeFontPadding(false);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setMaxLines(2);return t;}
    private LinearLayout row(LinearLayout root,float weight){LinearLayout r=new LinearLayout(context);r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER);root.addView(r,new LinearLayout.LayoutParams(-1,0,weight));return r;}
    private void key(LinearLayout row,String label,int fill,Runnable action){TextView v=text(label,INK,18,true);v.setBackground(bg(fill,0xff83aa9e,5));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.setMargins(dp(2),dp(2),dp(2),dp(2));row.addView(v,p);v.setOnClickListener(w->action.run());v.setFocusable(false);}
    private void title(LinearLayout root,String label){TextView t=text(label,Color.WHITE,17,true);t.setBackground(bg(DARK,0xff193f39,6));t.setPadding(dp(5),dp(5),dp(5),dp(5));root.addView(t,new LinearLayout.LayoutParams(-1,-2));}
    private Bitmap icon(String id){if(!id.matches("[A-Z]+"))return null;if(!icons.containsKey(id)){Bitmap b=BitmapFactory.decodeFile(new File(game,"Graphics/Icons/menuIcons/"+id+".png").getPath());icons.put(id,b);}return icons.get(id);}
    private void tile(LinearLayout row,String item,boolean selected,Runnable action){String[] parts=item.split("\\|",2);String id=parts[0],label=parts.length>1?parts[1]:id;LinearLayout v=new LinearLayout(context);v.setOrientation(LinearLayout.VERTICAL);v.setGravity(Gravity.CENTER);v.setPadding(dp(3),dp(3),dp(3),dp(3));v.setBackground(bg(selected?0xffffe5a3:CREAM,selected?0xffda8c30:0xff7cae9b,8));Bitmap b=icon(id);if(b!=null){ImageView im=new ImageView(context);im.setImageBitmap(b);im.setScaleType(ImageView.ScaleType.FIT_CENTER);v.addView(im,new LinearLayout.LayoutParams(-1,0,1.7f));}TextView t=text(label,INK,15,true);v.addView(t,new LinearLayout.LayoutParams(-1,0,1));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(v,p);v.setOnClickListener(w->action.run());v.setFocusable(false);}
    boolean render(LinearLayout root){
        if(!mode.equals("field")&&!mode.equals("menu")&&!mode.equals("name"))return false;
        root.removeAllViews();root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xffc7e6d9,0xff87b9a4}));
        if(mode.equals("name")){
            if(data.length<4)return false;title(root,data[0]);TextView value=text(data[1]+"  •  "+data[1].codePointCount(0,data[1].length())+"/"+data[3],INK,22,true);value.setBackground(bg(CREAM,0xff7cae9b,6));root.addView(value,new LinearLayout.LayoutParams(-1,0,0.8f));
            String[] letters=symbols?new String[]{"1234567890",".,!?'\":;()","@#&$%+-/♂♀"}:new String[]{"QWERTYUIOP","ASDFGHJKL","ZXCVBNM"};
            for(String line:letters){LinearLayout r=row(root,1);for(char c:line.toCharArray()){String s=String.valueOf(upper||symbols?c:Character.toLowerCase(c));key(r,s,CREAM,()->send("char",s));}}
            LinearLayout r=row(root,0.9f);key(r,upper?"lower":"UPPER",GREEN,()->{upper=!upper;changed.run();});key(r,symbols?"ABC":"123",GREEN,()->{symbols=!symbols;changed.run();});key(r,"Space",CREAM,()->send("char"," "));key(r,"Delete",0xffffdfc6,()->send("delete",""));key(r,"OK",0xffffe5a3,()->send("done",""));return true;
        }
        boolean menu=mode.equals("menu");int start=menu?1:0,selected=-1;if(menu&&data.length>0)try{selected=Integer.parseInt(data[0]);}catch(NumberFormatException ignored){}
        title(root,menu?"MENU":"POKéNAV  •  FIELD MENU");int count=data.length-start;
        int cols=count>9?4:3;LinearLayout r=null;
        for(int i=0;i<count;i++){if(i%cols==0)r=row(root,1);final int index=i;String item=data[i+start];String id=item.split("\\|",2)[0];tile(r,item,menu&&selected==i,()->{if(menu)send("choose",String.valueOf(index));else send("open",id);});}
        if(menu){LinearLayout back=row(root,0.46f);key(back,"Close menu",0xffffdfc6,()->send("back",""));}
        return true;
    }
}
