package org.libsdl.app;

import java.util.Arrays;

public final class DsMenuState {
    public final BattleDetails battle;
    public final NamingKeyboard keyboard;
    public final String context;
    public final String[] fields;
    public final String mode;
    private final String[] raw;

    public DsMenuState(String str, String str2, String[] strArr) {
        this.mode=str;this.context=str2;this.raw=strArr.clone();
        this.keyboard=str.equals("name")?NamingKeyboard.parse(strArr):null;
        int i=-1;
        if(MenuNavigation.battle(str))for(int n=0;n<strArr.length;n++)if(strArr[n].equals(BattleDetails.MARKER)){i=n;break;}
        this.fields = (String[]) (i < 0 ? strArr.clone() : Arrays.copyOf(strArr, i));
        this.battle = new BattleDetails(strArr, i < 0 ? strArr.length : i + 1);
    }

    public static DsMenuState idle() {
        return new DsMenuState("idle", "", new String[0]);
    }

    public static DsMenuState parse(String[] strArr, String str, long j) {
        if (strArr.length < 5 || strArr.length > 256 || !str.equals(strArr[0]) || !strArr[1].equals("2") || !strArr[3].matches("[0-9]+-[0-9]+")) {
            return null;
        }
        try {
            if (Math.abs(j - Long.parseLong(strArr[4])) > 3000 || !Arrays.asList("idle", "field", "menu", "name", "party", "bag", "choices", "prompt", "load", "settings", "battle", "moves", "targets", "battle_wait", "companion", "trainer", "pokedex", "dex-entry", "quests").contains(strArr[2])) {
                return null;
            }
            return new DsMenuState(strArr[2], strArr[3], (String[]) Arrays.copyOfRange(strArr, 5, strArr.length));
        } catch (NumberFormatException unused) {
            return null;
        }
    }

    public boolean same(DsMenuState dsMenuState) {
        return this.mode.equals(dsMenuState.mode) && this.context.equals(dsMenuState.context) && Arrays.equals(this.raw, dsMenuState.raw);
    }

    public int number(int i, int i2) {
        try {
            return Integer.parseInt(this.fields[i]);
        } catch (RuntimeException unused) {
            return i2;
        }
    }
}
