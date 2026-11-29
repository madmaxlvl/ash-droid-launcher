package io.github.afsenovilla.ashdroid.launcher;

import java.io.IOException;

/** Only small, uniquely matching anchors are patched. All larger Ruby logic is an asset. */
public final class GameScriptHooks {
  private GameScriptHooks() {}

  public static String once(String source, String before, String after) throws IOException {
    int i = source.indexOf(before);
    if (i < 0 || source.indexOf(before, i + before.length()) >= 0)
      throw new IOException("Unsupported script anchor: " + before.trim());
    return source.substring(0, i) + after + source.substring(i + before.length());
  }

  public static String map(String s) throws IOException {
    return once(
        s,
        "    return if $game_temp.message_window_showing\n    if !pbMapInterpreterRunning?",
        "    PFDScene.field(self) if defined?(PFDScene)\n"
            + "    return if $game_temp.message_window_showing\n"
            + "    if !pbMapInterpreterRunning?");
  }

  public static String naming(String s) throws IOException {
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
}
