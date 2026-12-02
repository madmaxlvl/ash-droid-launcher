package org.libsdl.app;

import java.util.*;

/** Immutable snapshot of actions and data supplied by the running game. */
public final class DsMenuState {
  public final String mode, context;
  public final String[] fields;
  public final BattleDetails battle;
  private final String[] raw;

  public DsMenuState(String mode, String context, String[] fields) {
    this.mode = mode;
    this.context = context;
    this.raw = fields.clone();
    int marker=-1;
    if(MenuNavigation.battle(mode))for(int i=0;i<fields.length;i++)if(fields[i].equals(BattleDetails.MARKER)){marker=i;break;}
    this.fields = marker<0 ? fields.clone() : Arrays.copyOf(fields,marker);
    this.battle = new BattleDetails(fields,marker<0?fields.length:marker+1);
  }

  public static DsMenuState idle() {
    return new DsMenuState("idle", "", new String[0]);
  }

  public static DsMenuState parse(String[] lines, String session, long now) {
    if (lines.length < 5
        || lines.length > 256
        || !session.equals(lines[0])
        || !lines[1].equals("2")
        || !lines[3].matches("[0-9]+-[0-9]+")) return null;
    long time;
    try {
      time = Long.parseLong(lines[4]);
    } catch (NumberFormatException e) {
      return null;
    }
    if (Math.abs(now - time) > 3000
        || !Arrays.asList("idle", "field", "menu", "name", "party", "bag", "choices", "prompt", "settings", "battle", "moves", "targets", "battle_wait")
            .contains(lines[2])) return null;
    return new DsMenuState(lines[2], lines[3], Arrays.copyOfRange(lines, 5, lines.length));
  }

  public boolean same(DsMenuState b) {
    return mode.equals(b.mode) && context.equals(b.context) && Arrays.equals(raw, b.raw);
  }

  public int number(int position, int fallback) {
    try {
      return Integer.parseInt(fields[position]);
    } catch (RuntimeException e) {
      return fallback;
    }
  }
}
