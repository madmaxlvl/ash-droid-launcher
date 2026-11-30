package io.github.afsenovilla.ashdroid.launcher;

import java.io.IOException;

/** Only small, uniquely matching anchors are patched. All larger Ruby logic is an asset. */
public final class GameScriptHooks {
  private GameScriptHooks() {}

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
    return s + "\nmodule PFDField026\n  def update(*args)\n    result = super\n"
        + "    PFDScene.field(self) if defined?(PFDScene)\n    result\n  end\nend\n"
        + "Scene_Map.prepend(PFDField026)\n";
  }

  public static String naming(String s) throws IOException {
    s = s.replace("\r\n", "\n").replace("\r", "\n");
    if (!s.contains("class PokemonEntryScene2\n"))
      throw new IOException("Unsupported naming scene");
    return once(
        s,
        "  if ($PokemonSystem.textinput==1 rescue false)   # Keyboard",
        "  if ($PokemonSystem.textinput==1 rescue false) && !(defined?(PFDScene) &&"
            + " PFDScene.ready?)   # Keyboard");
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

}
