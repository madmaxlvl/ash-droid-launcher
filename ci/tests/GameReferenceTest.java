import io.github.afsenovilla.ashdroid.launcher.GameScriptHooks;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/** Exercises every hook against pinned, separately downloaded game source. */
public final class GameReferenceTest {
  public static void main(String[] args) throws Exception {
    Path reference = Paths.get(args[0]);
    Path output = Paths.get(args[1]);
    String[] names = {
      "002_Scene_Map.rb",
      "001_UI_PauseMenu.rb",
      "024_UI_TextEntry.rb",
      "005_UI_Party.rb",
      "007_UI_Bag.rb",
      "008_Scene_Commands.rb",
      "Spped Up.rb",
      "011_Messages.rb",
      "015_UI_Options.rb",
      "013_UI_Load.rb",
      "012_UI_TrainerCard.rb",
      "014_UI_Save.rb",
      "003_UI_Pokedex_Main.rb",
      "004_UI_Pokedex_Entry.rb",
      "QuestsLogUI.rb",
      "002_MessageConfig.rb",
      "004_SpriteWindow.rb",
      "005_SpriteWindow_text.rb"
    };
    for (String edition : new String[] {"kanto", "hoenn"}) {
      Files.createDirectories(output.resolve(edition));
      String battler=Files.readString(reference.resolve(edition).resolve("001_PokeBattle_Battler.rb"));
      for(String getter:new String[]{"def opposes?(i = 0)","def defense","def spdef","def pbTypes(","def abilityName","attr_accessor :attack","attr_accessor :spatk","attr_accessor :speed"})
        if(!battler.contains(getter))throw new AssertionError(edition+" opponent API changed: "+getter);
      String move=Files.readString(reference.resolve(edition).resolve("001_PokeBattle_Move.rb"));
      for(String getter:new String[]{"attr_reader   :baseDamage","attr_reader   :accuracy","attr_reader   :category","attr_reader   :priority","attr_accessor :pp"})
        if(!move.contains(getter))throw new AssertionError(edition+" move API changed: "+getter);
      for(String name:new String[]{"004_Ability.rb","005_Move.rb"})
        if(!Files.readString(reference.resolve(edition).resolve(name)).contains("def description"))throw new AssertionError(edition+" description API missing: "+name);
      for (int i = 0; i < names.length; i++) {
        String source = Files.readString(reference.resolve(edition).resolve(names[i]));
        String next;
        switch (i) {
          case 0:
            next = GameScriptHooks.map(source);
            break;
          case 1:
            if (!source.contains("class PokemonPauseMenu_Scene")
                || !source.contains("def pbShowCommands(commands)"))
              throw new AssertionError("Unsupported pause menu");
            next = source + Files.readString(Paths.get("app/src/main/assets/pfd_bridge.rb"));
            break;
          case 2:
            next =
                GameScriptHooks.naming(source)
                    + Files.readString(Paths.get("app/src/main/assets/adapters/naming.rb"));
            break;
          case 3:
            next =
                GameScriptHooks.party(source)
                    + Files.readString(Paths.get("app/src/main/assets/adapters/party.rb"));
            break;
          case 4:
            next =
                GameScriptHooks.bag(source)
                    + Files.readString(Paths.get("app/src/main/assets/adapters/bag.rb"));
            break;
          case 5:
            next = GameScriptHooks.battle(source) + Files.readString(Paths.get("app/src/main/assets/adapters/battle.rb"));
            break;
          case 7: next = GameScriptHooks.messages(source); break;
          case 8: next = GameScriptHooks.options(source) + Files.readString(Paths.get("app/src/main/assets/adapters/options.rb")); break;
          case 9: next = GameScriptHooks.loadMenu(source)+Files.readString(Paths.get("app/src/main/assets/adapters/load_ui.rb")); break;
          case 10: next = GameScriptHooks.trainerCard(source) + Files.readString(Paths.get("app/src/main/assets/adapters/trainer.rb")); break;
          case 11: next = GameScriptHooks.safeSave(source) + Files.readString(Paths.get("app/src/main/assets/adapters/save_exit.rb")); break;
          case 12: next=GameScriptHooks.pokedex(source)+Files.readString(Paths.get("app/src/main/assets/adapters/pokedex.rb")); break;
          case 13: next=GameScriptHooks.pokedexEntry(source)+Files.readString(Paths.get("app/src/main/assets/adapters/pokedex.rb")); break;
          case 14: next=GameScriptHooks.quests(source)+Files.readString(Paths.get("app/src/main/assets/adapters/quests.rb")); break;
          case 15: next=GameScriptHooks.textContrast(source)+Files.readString(Paths.get("app/src/main/assets/adapters/readability.rb")); break;
          case 16: next=GameScriptHooks.textWindows(source); break;
          case 17: next=GameScriptHooks.textWindowColors(source); break;
          default:
            next = source + Files.readString(Paths.get("app/src/main/assets/adapters/speed.rb"));
            break;
        }
        Files.writeString(output.resolve(edition).resolve(names[i]), next, StandardCharsets.UTF_8);
      }
    }
    System.out.println("36 pinned Kanto/Hoenn script transformations and opponent API checks passed");
  }
}
