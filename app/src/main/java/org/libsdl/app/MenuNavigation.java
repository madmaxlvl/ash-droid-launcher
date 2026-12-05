package org.libsdl.app;

public final class MenuNavigation {
    private MenuNavigation() {
    }

    public static boolean battle(String str) {
        return str.equals("battle") || str.equals("moves") || str.equals("targets") || str.equals("battle_wait");
    }

    public static boolean root(DsMenuState dsMenuState) {
        return dsMenuState.mode.equals("field") || dsMenuState.mode.equals("battle");
    }

    public static boolean canBack(DsMenuState dsMenuState) {
        String str = dsMenuState.mode;
        str.hashCode();
        str.hashCode();
        switch (str) {
            case "targets":
            case "companion":
            case "trainer":
            case "pokedex":
            case "dex-entry":
            case "quests":
            case "bag":
            case "menu":
            case "moves":
            case "party":
            case "choices":
            case "settings":
                return true;
            case "battle":
                return dsMenuState.number(2, 0) == 1;
            case "prompt":
                return dsMenuState.number(2, 0) == 1;
            case "name":
                return dsMenuState.number(2, 1) == 0;
            default:
                return false;
        }
    }
}
