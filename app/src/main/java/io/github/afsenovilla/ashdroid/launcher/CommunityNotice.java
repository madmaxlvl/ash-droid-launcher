package io.github.afsenovilla.ashdroid.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import io.github.afsenovilla.ashdroid.ui.KantoTheme;

/** Optional community link and explicit, per-edition acknowledgement before setup/first play. */
public final class CommunityNotice {
    public static final String PREFS="pfd-community-notices";
    // Verified against infinitefusion/pif-downloadables Settings.rb, not a third-party download site.
    public static final String DISCORD_URL="https://discord.com/invite/infinitefusion";
    public static final int LINK_RED=0xffc41430;
    private final Activity activity;
    private AlertDialog current;
    public CommunityNotice(Activity activity){this.activity=activity;}
    private static boolean fusion(String profile){return "kanto".equals(profile)||"hoenn".equals(profile);}
    static String key(String profile,boolean firstPlay){return "v1-"+(firstPlay?"play-":"setup-")+profile;}

    /** True means the caller must wait; acknowledging invokes only the captured operation. */
    public boolean intercept(String profile,boolean firstPlay,Runnable next) {
        if(current!=null&&current.isShowing())return true;
        if("legacy".equals(profile)&&firstPlay&&"legacy".equals(GameLibrary.active(activity))) {
            java.io.File ini=GameInstaller.findIni(GameLibrary.activeGame(activity));
            if(ini!=null)try{for(String line:Util.readText(ini).split("\\r?\\n"))for(GameLibrary.Game game:GameLibrary.Game.values())
                if(line.trim().equalsIgnoreCase("Title="+game.iniTitle))profile=game.id;
            }catch(java.io.IOException ignored){}
        }
        if(!fusion(profile))return false;
        SharedPreferences prefs=activity.getSharedPreferences(PREFS,0);String noticeKey=key(profile,firstPlay);
        if(prefs.getBoolean(noticeKey,false))return false;
        show(profile,firstPlay,()->{prefs.edit().putBoolean(noticeKey,true).apply();next.run();});
        return true;
    }
    public void guide(){if(current==null||!current.isShowing())show(null,true,null);}
    private int dp(int value){return (int)(value*activity.getResources().getDisplayMetrics().density+.5f);}
    private TextView paragraph(LinearLayout body,String text) {
        TextView view=new TextView(activity);view.setText(text);view.setTextColor(KantoTheme.INK);
        view.setTextSize(15);view.setLineSpacing(dp(3),1);view.setPadding(0,0,0,dp(12));
        body.addView(view,new LinearLayout.LayoutParams(-1,-2));return view;
    }
    private void show(String profile,boolean firstPlay,Runnable acknowledged) {
        LinearLayout body=new LinearLayout(activity);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(20),dp(8),dp(20),dp(5));
        paragraph(body,"PokéFusionDS is an unofficial, fan-made dual-screen mod/player for Pokémon Infinite Fusion. It is not affiliated with, endorsed by, or supported by the Pokémon Infinite Fusion development team.");
        paragraph(body,"Join the official Pokémon Infinite Fusion Discord for the game's community, official downloads and announcements. Joining is optional. For PokéFusionDS app issues, use this app's project page.");
        TextView link=paragraph(body,"Official Infinite Fusion Discord\n"+DISCORD_URL);
        link.setTag("pfd-official-discord");link.setTextColor(LINK_RED);link.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        link.setPaintFlags(link.getPaintFlags()|Paint.UNDERLINE_TEXT_FLAG);link.setMinHeight(dp(48));
        link.setFocusable(true);link.setClickable(true);link.setContentDescription("Open official Pokémon Infinite Fusion Discord. "+DISCORD_URL);
        link.setOnClickListener(v->{
            try{activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(DISCORD_URL)));}
            catch(ActivityNotFoundException e){Toast.makeText(activity,"No app can open the link. "+DISCORD_URL,Toast.LENGTH_LONG).show();}
        });
        if(firstPlay)paragraph(body,"When you start a new adventure, the game may ask where you downloaded it. Answer using the original source of your game files. PokéFusionDS is the player, not the game's official download source. This notice does not answer that question for you.");
        ScrollView scroll=new ScrollView(activity);scroll.setFillViewport(false);scroll.addView(body);
        AlertDialog.Builder builder=new AdventureDialog.Builder(activity).setTitle(acknowledged==null?"Official community & guide":firstPlay?"Before your first adventure":"Before setting up Infinite Fusion").setView(scroll);
        if(acknowledged==null)builder.setPositiveButton("Back",null);
        else { final java.util.concurrent.atomic.AtomicBoolean accepted=new java.util.concurrent.atomic.AtomicBoolean();
        builder.setPositiveButton(firstPlay?"Start game":"Continue setup",(d,w)->{
            if(!accepted.compareAndSet(false,true))return;
            // Dismiss before continuing so a later wizard/notice never stacks on this dialog.
            d.dismiss();current=null;
            if(!activity.isFinishing()&&!activity.isDestroyed())acknowledged.run();
        }).setNegativeButton("Not now",null); }
        current=builder.show();current.setOnDismissListener(d->{if(current==d)current=null;});
    }
    public boolean showing(){return current!=null&&current.isShowing();}
    public void dismiss(){if(current!=null)current.dismiss();current=null;}
}
