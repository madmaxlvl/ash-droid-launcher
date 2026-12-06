package io.github.afsenovilla.ashdroid.launcher;

import java.io.IOException;

/** Only small, uniquely matching anchors are patched. All larger Ruby logic is an asset. */
public final class GameScriptHooks {
  private GameScriptHooks() {}

  public static String textContrast(String source)throws IOException {
    source=once(source,"def getDefaultTextColors(windowskin)","def pfd_default_text_colors_0313(windowskin)");
    source=once(source,"def getSkinColor(windowskin,color,isDarkSkin)","def pfd_skin_color_0313(windowskin,color,isDarkSkin)");
    for(String font:new String[]{"System","Small","Narrow"})source=once(source,
        "def pbSet"+font+"Font(bitmap)\n","def pbSet"+font+"Font(bitmap)\n  PFDReadability0313.clean_font(bitmap) if defined?(PFDReadability0313)\n");
    return source;
  }
  public static String textWindows(String source)throws IOException {
    source=once(source,"  def __setWindowskin(skin)\n","  def __setWindowskin(skin)\n    skin=PFDReadability0313.skin_for(self,skin) if defined?(PFDReadability0313)\n");
    source=once(source,"    self.windowskin=skin\n  end\n\n  def __resolveSystemFrame",
        "    self.windowskin=skin\n    PFDReadability0313.assigned(self) if defined?(PFDReadability0313)\n  end\n\n  def __resolveSystemFrame");
    source=once(source,"    if @width>trimWidth && @height>trimHeight\n",
        "    if defined?(PFDReadability0313)\n      trimStartX+=PFDReadability0313.padding_x(self)\n      trimStartY+=PFDReadability0313.padding_y(self)\n      trimWidth+=PFDReadability0313.padding_x(self)*2\n      trimHeight+=PFDReadability0313.padding_y(self)*2\n    end\n    if @width>trimWidth && @height>trimHeight\n");
    source=once(source,"    @customskin.dispose if @customskin\n    super\n  end\nend",
        "    @customskin.dispose if @customskin\n    super\n  ensure\n    PFDReadability0313.release(self) if defined?(PFDReadability0313)\n  end\nend");
    return source+"\nSpriteWindow_Base.prepend(PFDReadability0313::Insets) if defined?(PFDReadability0313::Insets) && !SpriteWindow_Base.ancestors.include?(PFDReadability0313::Insets)\n";
  }
  public static String textWindowColors(String source)throws IOException {
    String anchor="    @baseColor = value\n";
    if(source.split(java.util.regex.Pattern.quote(anchor),-1).length!=4)throw new IOException("Unsupported text window color setters");
    source=source.replace(anchor,"    @baseColor = defined?(PFDReadability0313) ? PFDReadability0313.readable_color(self.windowskin,value) : value\n");
    String shadow="shadowctag(@baseColor, @shadowColor)";
    if(source.split(java.util.regex.Pattern.quote(shadow),-1).length!=3)throw new IOException("Unsupported formatted text color prefixes");
    source=source.replace(shadow,"shadowc3tag(@baseColor, @shadowColor)");
    source=once(source,"        @commands[index], rect.height, true, true)\n",
        "        shadowc3tag(self.baseColor,self.shadowColor)+@commands[index], rect.height, true, true)\n");
    // Explicit native rectangles keep their vertical row capacity; automatic sizes include the new inset.
    String fixed="    ret.x = x\n";
    if(source.split(java.util.regex.Pattern.quote(fixed),-1).length!=7)throw new IOException("Unsupported fixed text-window constructors");
    source=source.replace(fixed,"    ret.instance_variable_set(:@pfd_fixed_readable_size,true)\n"+fixed);
    for(String signature:new String[]{"  def resizeToFit(text, maxwidth = -1)\n","  def resizeToFit(commands, width = nil)\n",
        "  def resizeToFit2(text, maxwidth, maxheight)\n","  def resizeHeightToFit(text, width = -1)\n"}) {
      if(!source.contains(signature))throw new IOException("Unsupported text sizing method");
      source=source.replace(signature,signature+"    @pfd_fixed_readable_size=false\n");
    }
    return source;
  }

  public static String once(String source, String before, String after) throws IOException {
    source = source.replace("\r\n", "\n").replace("\r", "\n");
    int i = source.indexOf(before);
    if (i < 0 || source.indexOf(before, i + before.length()) >= 0)
      throw new IOException("Unsupported script anchor: " + before.trim());
    return source.substring(0, i) + after + source.substring(i + before.length());
  }

  public static String map(String s) throws IOException {
    if (!s.matches("(?s).*class\\s+Scene_Map\\b.*") || !s.matches("(?s).*def\\s+update\\b.*"))
      throw new IOException("Unsupported map scene");
    if (s.indexOf("class Scene_Map") != s.lastIndexOf("class Scene_Map")) throw new IOException("Ambiguous map scene");
    // Later scripts (including UnrealTime) alias this method. Prepending here
    // makes their saved alias point back through the wrapper and recurse.
    // Keep the original method owner and insert only the bridge notification.
    return once(s, "  def update\n", "  def update\n"
        + "    PFDScene.field(self) if defined?(PFDScene) # PFD map notification\n");
  }

  public static String naming(String s) throws IOException {
    s = s.replace("\r\n", "\n").replace("\r", "\n");
    if (!s.contains("class PokemonEntryScene2\n"))
      throw new IOException("Unsupported naming scene");
    s = once(
        s,
        "  if ($PokemonSystem.textinput==1 rescue false)   # Keyboard",
        "  if ($PokemonSystem.textinput==1 rescue false) && !(defined?(PFDScene) &&"
            + " PFDScene.ready?)   # Keyboard");
    int begin = s.indexOf("class PokemonEntryScene2\n");
    return s.substring(0, begin) + method(s.substring(begin), "  def pbEntry\n", "  def pbEndScene\n", new String[][] {
      {"      pbUpdate\n", "      pbUpdate\n      pfd_entry = PFDNaming028.input(self)\n"
          + "      if pfd_entry && pfd_entry[0] == :done\n        ret = pfd_entry[1]\n        break\n      end\n"
          + "      next if pfd_entry\n"},
      {"    return ret\n", "    PFDScene.idle if defined?(PFDScene)\n    return ret\n"}
    });
  }

  public static String party(String s) throws IOException {
    return once(
        s,
        "      self.update\n      oldsel = @activecmd",
        "      self.update\n"
            + "      pfd_choice = pfd_party_input\n"
            + "      return pfd_choice[0] if pfd_choice\n"
            + "      oldsel = @activecmd");
  }

  public static String bag(String s) throws IOException {
    s =
        once(
            s,
            "        pbUpdate\n"
                + "        if itemwindow.sorting && itemwindow.index>=thispocket.length",
            "        pbUpdate\n"
                + "        pfd_pocket = nil\n"
                + "        pfd_choice = pfd_bag_input(itemwindow, thispocket)\n"
                + "        if pfd_choice\n"
                + "          return nil if pfd_choice[0] == 'back'\n"
                + "          return pfd_choice[1] if pfd_choice[0] == 'choose'\n"
                + "          pfd_pocket = pfd_choice[1] if pfd_choice[0] == 'pocket'\n"
                + "        end\n"
                + "        if itemwindow.sorting && itemwindow.index>=thispocket.length");
    s =
        once(
            s,
            "          if Input.trigger?(Input::LEFT)\n            newpocket = itemwindow.pocket",
            "          if Input.trigger?(Input::LEFT) || pfd_pocket == 'left'\n"
                + "            newpocket = itemwindow.pocket");
    return once(
        s,
        "          elsif Input.trigger?(Input::RIGHT)\n            newpocket = itemwindow.pocket",
        "          elsif Input.trigger?(Input::RIGHT) || pfd_pocket == 'right'\n"
            + "            newpocket = itemwindow.pocket");
  }

  public static String messages(String s) throws IOException {
    s = once(s, "def pbCreateMessageWindow(viewport = nil, skin = nil)\n"
        + "  msgwindow = Window_AdvancedTextPokemon.new(\"\")\n",
        "def pbCreateMessageWindow(viewport = nil, skin = nil)\n"
        + "  msgwindow = Window_AdvancedTextPokemon.new(\"\")\n"
        + "  msgwindow.instance_variable_set(:@pfd_dialogue_window, true)\n");
    s = method(s, "def pbShowCommands(", "def pbShowCommandsWithHelp(", new String[][] {
      {"    yield if block_given?\n", "    yield if block_given?\n"
          + "    pfd_choice = PFDScene.command_input(cmdwindow, commands, cmdIfCancel, msgwindow ? msgwindow.text : '') if defined?(PFDScene)\n"
          + "    if pfd_choice\n      command = pfd_choice[0]\n      break\n    end\n"},
      {"  cmdwindow.dispose\n", "  cmdwindow.dispose\n  PFDScene.idle if defined?(PFDScene)\n"}
    });
    return method(s, "def pbShowCommandsWithHelp(", "def pbMessageWaitForInput(", new String[][] {
      {"      yield if block_given?\n", "      yield if block_given?\n"
          + "      pfd_choice = PFDScene.command_input(cmdwindow, commands, cmdIfCancel, help[cmdwindow.index]) if defined?(PFDScene)\n"
          + "      if pfd_choice\n        command = pfd_choice[0]\n        break\n      end\n"},
      {"    cmdwindow.dispose\n", "    cmdwindow.dispose\n    PFDScene.idle if defined?(PFDScene)\n"}
    });
  }

  public static String options(String s) throws IOException {
    s = once(s, "    if self.active && self.index < @options.length\n",
        "    pfd_action = PFDOptions027.input(self, @options)\n"
        + "    if pfd_action\n      @selected_position = self[self.index]\n"
        + "      @mustUpdateDescription = true\n    end\n"
        + "    if self.active && self.index < @options.length\n");
    s = once(s, "        if Input.trigger?(Input::USE) || Input.trigger?(Input::LEFT) || Input.trigger?(Input::RIGHT)\n",
        "        if (!pfd_action && (Input.trigger?(Input::USE) || Input.trigger?(Input::LEFT) || Input.trigger?(Input::RIGHT))) || pfd_action == :open\n");
    s = once(s, "        if Input.repeat?(Input::LEFT)\n", "        if (!pfd_action && Input.repeat?(Input::LEFT)) || pfd_action == :left\n");
    s = once(s, "        if Input.repeat?(Input::RIGHT)\n", "        if (!pfd_action && Input.repeat?(Input::RIGHT)) || pfd_action == :right\n");
    return method(s, "  def pbOptions\n", "  def isConfirmedOnKeyPress\n", new String[][] {
      {"        if Input.trigger?(Input::BACK)\n", "        if Input.trigger?(Input::BACK) || PFDOptions027.close?(@sprites[\"option\"])\n"},
      {"    }\n  end\n", "    }\n    PFDScene.idle if defined?(PFDScene)\n    Input.update\n  end\n"}
    });
  }

  public static String loadMenu(String s) throws IOException {
    return method(s, "  def pbChoose(commands)\n", "  def pbEndScene\n", new String[][] {
      {"      pbUpdate\n", "      pbUpdate\n"
          + "      pfd_choice = PFDScene.command_input(@sprites[\"cmdwindow\"], commands, 0, \"\", \"load\") if defined?(PFDScene)\n"
          + "      if pfd_choice\n        PFDScene.idle\n        return pfd_choice[0]\n      end\n"},
      {"        return @sprites[\"cmdwindow\"].index\n", "        PFDScene.idle if defined?(PFDScene)\n        return @sprites[\"cmdwindow\"].index\n"}
    });
  }
  private static String method(String source, String signature, String next, String[][] edits) throws IOException {
    source = source.replace("\r\n", "\n").replace("\r", "\n");
    int begin = source.indexOf(signature), end = source.indexOf(next, begin + signature.length());
    if (begin < 0 || end < 0 || source.indexOf(signature, begin + 1) >= 0)
      throw new IOException("Unsupported battle scene: " + signature);
    String body = source.substring(begin, end);
    for (String[] edit : edits) body = once(body, edit[0], edit[1]);
    return source.substring(0, begin) + body + source.substring(end);
  }

  public static String battle(String s) throws IOException {
    s = method(s, "  def pbCommandMenuEx(", "  def pbFightMenu(", new String[][] {
      {"      pbUpdate(cw)", "      pbUpdate(cw)\n      pfd_action = pfd_command_input(idxBattler, cw, texts, mode)\n      cw.index = pfd_action if pfd_action && pfd_action >= 0"},
      {"      # Update selected command\n", "      # Update selected command\n      unless pfd_action\n"},
      {"      pbPlayCursorSE if cw.index!=oldIndex", "      end\n      pbPlayCursorSE if cw.index!=oldIndex"},
      {"if Input.trigger?(Input::USE)", "if Input.trigger?(Input::USE) || (pfd_action && pfd_action >= 0)"},
      {"elsif Input.trigger?(Input::BACK) && mode==1", "elsif (Input.trigger?(Input::BACK) || pfd_action == -1) && mode==1"}
    });
    s = method(s, "  def pbFightMenu(", "  def pbPartyScreen(", new String[][] {
      {"      pbUpdate(cw)", "      pbUpdate(cw)\n      pfd_action = pfd_fight_input(idxBattler, cw, battler, megaEvoPossible)\n      cw.index = pfd_action if pfd_action && pfd_action >= 0\n      if pfd_action == -2 || pfd_action == -3\n        pbPlayDecisionSE\n        break if yield pfd_action\n        needRefresh = true\n        next\n      end"},
      {"      # Update selected command\n", "      # Update selected command\n      unless pfd_action\n"},
      {"      pbPlayCursorSE if cw.index!=oldIndex", "      end\n      pbPlayCursorSE if cw.index!=oldIndex"},
      {"if Input.trigger?(Input::USE)", "if Input.trigger?(Input::USE) || (pfd_action && pfd_action >= 0)"},
      {"elsif Input.trigger?(Input::BACK) || Input.trigger?(Input::ACTION)", "elsif Input.trigger?(Input::BACK) || Input.trigger?(Input::ACTION) || pfd_action == -1"}
    });
    return method(s, "  def pbChooseTarget(", "  def pbForgetMove(", new String[][] {
      {"      pbUpdate(cw)", "      pbUpdate(cw)\n      pfd_action = pfd_target_input(idxBattler, cw, texts, mode)\n      cw.index = pfd_action if pfd_action && pfd_action >= 0"},
      {"      if mode==0", "      if mode==0 && pfd_action.nil?"},
      {"if Input.trigger?(Input::USE)", "if Input.trigger?(Input::USE) || (pfd_action && pfd_action >= 0)"},
      {"elsif Input.trigger?(Input::BACK)", "elsif Input.trigger?(Input::BACK) || pfd_action == -1"}
    });
  }


    public static String trainerCard(String str) throws IOException {
        return method(str, "  def pbTrainerCard\n", "  def pbEndScene\n", new String[][]{new String[]{"      pbUpdate\n", "      pbUpdate\n      pfd_action = pfd_trainer_input\n"}, new String[]{"      if Input.trigger?(Input::LEFT)", "      if pfd_action == 'page' || Input.trigger?(Input::LEFT)"}, new String[]{"      if Input.trigger?(Input::USE)", "      if Input.trigger?(Input::USE) || pfd_action == 'actions'"}, new String[]{"      if Input.trigger?(Input::BACK)", "      if Input.trigger?(Input::BACK) || pfd_action == 'back'"}});
    }

    public static String safeSave(String str) throws IOException {
        if (!str.contains("class PokemonSaveScreen\n") || !str.contains("  def pbSaveScreen\n") || !str.contains("    return ret\n")) {
            throw new IOException("Unsupported save screen");
        }
        return once(once(str, "      if Game.save\n", "      if Game.save\n        PFDScene.saved_now if defined?(PFDScene)\n"), "        ret = true\n      else\n", "        ret = true\n      else\n");
    }

    public static String pokedex(String source)throws IOException {
        if(!source.contains("class PokemonPokedex_Scene")||!source.contains("  def pbPokedex()"))throw new IOException("Unsupported Pokédex list");
        source=once(source,"        pbUpdate\n        if oldindex", "        pbUpdate\n        pfd_dex = PFDPokedex0312.list_input(self)\n        if oldindex");
        source=once(source,"        elsif Input.trigger?(Input::BACK)\n", "        elsif Input.trigger?(Input::BACK) || pfd_dex == :back\n");
        source=once(source,"        elsif Input.trigger?(Input::USE)\n", "        elsif Input.trigger?(Input::USE) || pfd_dex == :open\n");
        source=once(source,"          pokedexQuickSearch\n", "          PFDScene.idle if defined?(PFDScene)\n          pokedexQuickSearch\n");
        return once(source,"          pbDexSearch\n", "          PFDScene.idle if defined?(PFDScene)\n          pbDexSearch\n");
    }

    public static String pokedexEntry(String source)throws IOException {
        int first=source.indexOf("  def pbScene\n"),last=first<0?-1:source.indexOf("\n  def ",first+8);
        if(first<0||last<0||!source.contains("def pbGoToPrevious")||!source.contains("def pbGoToNext"))throw new IOException("Unsupported Pokédex entry");
        String body=source.substring(first,last);
        body=once(body,"      pbUpdate\n", "      pbUpdate\n      pfd_dex = PFDPokedex0312.entry_input(self)\n");
        String[][] keys={{"BACK","back"},{"USE","use"},{"UP","up"},{"DOWN","down"}};
        for(String[] key:keys)body=once(body,"Input.trigger?(Input::"+key[0]+")", "(Input.trigger?(Input::"+key[0]+") || pfd_dex == :"+key[1]+")");
        body=once(body,"elsif Input.trigger?(Input::LEFT) || Input.trigger?(Input::RIGHT)","elsif Input.trigger?(Input::LEFT) || Input.trigger?(Input::RIGHT) || pfd_dex == :left || pfd_dex == :right");
        body=once(body,"@page += (Input.trigger?(Input::RIGHT) ? 2 : -2)","@page += ((Input.trigger?(Input::RIGHT) || pfd_dex == :right) ? 2 : -2)");
        return source.substring(0,first)+body+source.substring(last);
    }

    public static String quests(String source)throws IOException {
        if(!source.contains("class Questlog\n")||!source.contains("  def handle_input\n")||!source.contains("  def move_selection(dir)\n"))throw new IOException("Unsupported Quest Log");
        return source;
    }
}
