package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Installs only known, guarded script hooks. No game files or saves are bundled. */
public final class FusionSceneBridge {
    private static final String MARK = "# PFD_SCENE_021";
    private static final String[] PATHS = {
        "Data/Scripts/003_Game processing/002_Scene_Map.rb",
        "Data/Scripts/016_UI/001_UI_PauseMenu.rb",
        "Data/Scripts/016_UI/024_UI_TextEntry.rb"
    };
    private FusionSceneBridge() {}
    public static boolean enabled(Context c) { return !new File(GameInstaller.gameDir(c),".pfd-disable").exists(); }
    public static void setEnabled(Context c,boolean on) throws IOException {
        File f=new File(GameInstaller.gameDir(c),".pfd-disable");
        if(on){if(f.exists()&&!f.delete())throw new IOException("Cannot enable DS integration");}
        else if(!f.exists()&&!f.createNewFile())throw new IOException("Cannot disable DS integration");
    }
    private static String once(String src,String before,String after) throws IOException {
        int i=src.indexOf(before);if(i<0||src.indexOf(before,i+before.length())>=0)throw new IOException("Game script has changed; unsupported adapter anchor: "+before.trim());
        return src.substring(0,i)+after+src.substring(i+before.length());
    }
    private static void write(File f,String s) throws IOException {
        AtomicFile atomic=new AtomicFile(f);FileOutputStream out=atomic.startWrite();
        try {out.write(s.getBytes(StandardCharsets.UTF_8));atomic.finishWrite(out);}catch(IOException e){atomic.failWrite(out);throw e;}
    }
    private static File backup(File root,int i){return new File(new File(root,".pfd-original"),i+".txt");}
    public static void prepare(Context c) throws IOException {
        File root=GameInstaller.gameDir(c);String title=GameInstaller.gameTitle(c).toLowerCase(Locale.ROOT).replace(" ","");
        if(!title.contains("infinitefusion"))return;
        String[] originals=new String[3],current=new String[3];boolean on=enabled(c);
        for(int i=0;i<3;i++){
            File f=new File(root,PATHS[i]);if(!f.isFile()){Log.w("PokeFusionDS","Scene adapter not supported: missing "+PATHS[i]);return;}
            current[i]=Util.readText(f);
            if(current[i].contains(MARK)){
                File b=backup(root,i);if(!b.isFile())throw new IOException("Missing original DS adapter backup; repair this game before playing");
                originals[i]=Util.readText(b);
                if(originals[i].contains(MARK))throw new IOException("Invalid adapter backup");
            }else originals[i]=current[i];
        }
        String[] patched=originals.clone();
        if(on){
            try {
                String bridge;try(InputStream in=c.getAssets().open("pfd_bridge.rb")){bridge=Util.readText(in);}
                patched[0]=once(originals[0],"    return if $game_temp.message_window_showing\n    if !pbMapInterpreterRunning?", "    PFDScene.field(self) if defined?(PFDScene)\n    return if $game_temp.message_window_showing\n    if !pbMapInterpreterRunning?");
                patched[1]=once(originals[1],"    cmdwindow.visible = true\n    loop do\n      cmdwindow.update", "    cmdwindow.visible = true\n    pfd_ctx = PFDScene.context\n    pfd_items = PFDScene.menu_fields(commands)\n    pfd_pending = PFDScene.pending\n    PFDScene.pending = nil\n    loop do\n      if PFDScene.publish('menu',pfd_ctx,cmdwindow.index,*pfd_items)\n        cmdwindow.visible = false\n        if pfd_pending\n          found = pfd_items.index { |item| item.split('|',2)[0] == pfd_pending }\n          pfd_pending = nil\n          if found\n            ret = found\n            $PokemonTemp.menuLastChoice = ret\n            break\n          end\n        end\n        action = PFDScene.actions(pfd_ctx).find { |op,arg| op == 'choose' || op == 'back' }\n        if action\n          if action[0] == 'back'\n            ret = -1\n            break\n          elsif action[1].to_s.match?(/\\A[0-9]+\\z/) && action[1].to_i < commands.length\n            ret = action[1].to_i\n            $PokemonTemp.menuLastChoice = ret\n            break\n          end\n        end\n      else\n        cmdwindow.visible = true\n      end\n      cmdwindow.update");
                patched[1]=once(patched[1],"    return ret\n  end\n\n  def pbEndScene", "    cmdwindow.visible = true\n    PFDScene.publish('idle', PFDScene.context)\n    return ret\n  end\n\n  def pbEndScene");
                patched[1]+="\n"+bridge+"\n";
                int start=originals[2].indexOf("class PokemonEntryScene2\n");if(start<0)throw new IOException("Naming scene not found");
                String tail=originals[2].substring(start);
                tail=once(tail,"  def pbEntry\n    ret = \"\"\n    loop do\n      Graphics.update\n      Input.update\n      pbUpdate\n      next if pbMoveCursor", "  def pbEntry\n    ret = \"\"\n    pfd_ctx = PFDScene.context\n    pfd_hidden = false\n    pfd_controller = false\n    loop do\n      Graphics.update\n      Input.update\n      pbUpdate\n      pfd_controller = true if Input.trigger?(Input::LEFT) || Input.trigger?(Input::RIGHT) || Input.trigger?(Input::UP) || Input.trigger?(Input::DOWN)\n      if !pfd_controller && PFDScene.publish('name',pfd_ctx,@helptext,@helper.text,@minlength,@maxlength)\n        unless pfd_hidden\n          ['bottomtab','toptab','controls','overlay','cursor'].each { |k| @sprites[k].visible = false if @sprites[k] }\n          pfd_hidden = true\n        end\n        done = false\n        PFDScene.actions(pfd_ctx).each do |op,arg|\n          if op == 'char' && arg && arg.scan(/./m).length == 1 && @@Characters.any? { |tab| tab[0].include?(arg) } && @helper.length < @maxlength\n            @helper.insert(arg)\n            pbPlayCursorSE\n            pbUpdateOverlay\n          elsif op == 'delete'\n            @helper.delete\n            pbPlayCancelSE\n            pbUpdateOverlay\n          elsif op == 'done' && @helper.length >= @minlength\n            done = true\n            break\n          end\n        end\n        if done\n          pbSEPlay(\"GUI naming confirm\")\n          ret = @helper.text\n          break\n        end\n        next\n      elsif pfd_hidden\n        ['bottomtab','toptab','controls','overlay','cursor'].each { |k| @sprites[k].visible = true if @sprites[k] }\n        pfd_hidden = false\n        PFDScene.publish('idle', PFDScene.context)\n      end\n      next if pbMoveCursor");
                tail=once(tail,"    Input.update\n    return ret\n  end\n\n  def pbEndScene", "    PFDScene.publish('idle', PFDScene.context)\n    Input.update\n    return ret\n  end\n\n  def pbEndScene");
                tail=once(tail,"  if ($PokemonSystem.textinput==1 rescue false)   # Keyboard", "  if ($PokemonSystem.textinput==1 rescue false) && !(defined?(PFDScene) && PFDScene.ready?)   # Keyboard");
                patched[2]=originals[2].substring(0,start)+tail;
                for(int i=0;i<3;i++)patched[i]+="\n"+MARK+"\n";
            }catch(IOException e){Log.w("PokeFusionDS","DS integration unavailable for this game revision; launching original scripts",e);patched=originals.clone();}
        }
        // All anchors validated before writing; retain independent original copies for rollback.
        File dir=new File(root,".pfd-original");if(on&&!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create DS adapter backups");
        try{
            for(int i=0;i<3;i++){
                if(patched[i].equals(current[i]))continue;
                if(patched[i].contains(MARK)&&!current[i].contains(MARK))write(backup(root,i),originals[i]);
                write(new File(root,PATHS[i]),patched[i]);
            }
        }catch(IOException e){for(int i=0;i<3;i++)try{write(new File(root,PATHS[i]),current[i]);}catch(IOException ignored){}throw e;}
        Log.i("PokeFusionDS","Game scene adapter: "+(patched[0].contains(MARK)?"installed":"original scripts"));
    }
}
