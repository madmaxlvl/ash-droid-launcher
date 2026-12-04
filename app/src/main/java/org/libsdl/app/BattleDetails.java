package org.libsdl.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

public final class BattleDetails {
    public static final String MARKER = "@PFD030_STATS";
    public static final String[] STATS = {"ATK", "DEF", "SP. ATK", "SP. DEF", "SPE", "ACC", "EVA"};
    public final String actor;
    public final List<Opponent> allies;
    private final Map<String, String> matchups = new HashMap();
    public final List<Opponent> opponents;

    public static final class Move {
        private final String[] values;

        private Move(String[] strArr) {
            this.values = (String[]) strArr.clone();
        }

        public String field(int i) {
            return this.values[i];
        }
    }

    public static final class Opponent {
        private String active;
        private String conditions;
        private String description;
        private final String[] fields;
        private String item;
        private final ArrayList<Move> list;
        public final List<Move> moves;
        public final String side;
        private String sprite;
        private final String[] stages;

        private Opponent(String[] strArr, String str) {
            this.description = "";
            this.item = "";
            this.active = "";
            this.sprite = "";
            this.conditions = "";
            this.stages = new String[]{"", "", "", "", "", "", ""};
            ArrayList<Move> arrayList = new ArrayList<>();
            this.list = arrayList;
            this.moves = Collections.unmodifiableList(arrayList);
            this.fields = (String[]) strArr.clone();
            this.side = str;
        }

        public String field(int i) {
            return this.fields[i];
        }

        public String stage(int i) {
            return this.stages[i];
        }

        public String[] types() {
            return this.fields[11].isEmpty() ? new String[0] : this.fields[11].split("\\s*/\\s*", 3);
        }

        public String abilityDescription() {
            return this.description;
        }

        public String heldItem() {
            return this.item;
        }

        public String abilityActive() {
            return this.active;
        }

        public String sprite() {
            return this.sprite;
        }

        public String conditions() {
            return this.conditions;
        }

        public String status() {
            return this.conditions.contains("TOXIC") ? "TOXIC" : this.fields[5];
        }
    }

    public String matchup(String str, int i, String str2) {
        return this.matchups.getOrDefault(str + ":" + i + ":" + str2, "?");
    }

    public BattleDetails(String[] strArr, int i) {
        int i2;
        char c;
        String[] strArr2;
        ArrayList<Opponent> arrayList = new ArrayList();
        int i3 = i;
        int iMin = Math.min(strArr.length, i3 + 192);
        String str = "";
        int i4 = i3;
        while (true) {
            i2 = -1;
            c = 0;
            if (i4 >= iMin) {
                break;
            }
            String[] strArrSplit = strArr[i4].split("\t", -1);
            if (bounded(strArrSplit)) {
                if (strArrSplit.length == 2 && strArrSplit[0].equals("U") && id(strArrSplit[1])) {
                    str = strArrSplit[1];
                } else {
                    String str2 = "foe";
                    if (strArrSplit.length == 16 && strArrSplit[0].equals("B") && id(strArrSplit[1]) && (strArrSplit[2].equals("foe") || strArrSplit[2].equals("ally"))) {
                        strArr2 = new String[13];
                        strArr2[0] = strArrSplit[1];
                        System.arraycopy(strArrSplit, 3, strArr2, 1, 12);
                        str2 = strArrSplit[2];
                    } else {
                        strArr2 = (strArrSplit.length == 13 && id(strArrSplit[0])) ? strArrSplit : null;
                    }
                    if (strArr2 != null && !strArr2[1].isEmpty() && find(arrayList, strArr2[0]) == null && arrayList.size() < 6) {
                        Opponent opponent = new Opponent(strArr2, str2);
                        if (strArrSplit.length == 16) {
                            opponent.sprite = strArrSplit[15];
                        }
                        arrayList.add(opponent);
                    }
                }
            }
            i4++;
        }
        while (i3 < iMin) {
            String[] strArrSplit2 = strArr[i3].split("\t", i2);
            if (strArrSplit2.length >= 2 && bounded(strArrSplit2)) {
                if (strArrSplit2.length == 5 && strArrSplit2[c].equals("E") && id(strArrSplit2[1]) && strArrSplit2[2].matches("[0-3]") && id(strArrSplit2[3]) && validRatio(strArrSplit2[4])) {
                    if (this.matchups.size() < 24) {
                        this.matchups.putIfAbsent(strArrSplit2[1] + ":" + strArrSplit2[2] + ":" + strArrSplit2[3], strArrSplit2[4]);
                    }
                } else {
                    Opponent opponentFind = find(arrayList, strArrSplit2[1]);
                    if (opponentFind != null) {
                        if (strArrSplit2.length == 5 && strArrSplit2[0].equals("A")) {
                            opponentFind.description = strArrSplit2[2];
                            opponentFind.item = strArrSplit2[3];
                            opponentFind.active = strArrSplit2[4];
                        } else if (strArrSplit2.length == 9 && strArrSplit2[0].equals("S")) {
                            for (int i5 = 0; i5 < 7; i5++) {
                                int i6 = i5 + 2;
                                if (strArrSplit2[i6].matches("-?[0-6]")) {
                                    opponentFind.stages[i5] = strArrSplit2[i6];
                                }
                            }
                        } else if (strArrSplit2.length == 3 && strArrSplit2[0].equals("V") && strArrSplit2[2].matches("[A-Z,]*")) {
                            opponentFind.conditions = strArrSplit2[2];
                        } else if (strArrSplit2.length == 12 && strArrSplit2[0].equals("M") && strArrSplit2[2].matches("[0-3]") && !strArrSplit2[3].isEmpty() && opponentFind.list.size() < 4) {
                            Iterator it = opponentFind.list.iterator();
                            boolean z = false;
                            while (it.hasNext()) {
                                if (((Move) it.next()).field(2).equals(strArrSplit2[2])) {
                                    z = true;
                                }
                            }
                            if (!z) {
                                opponentFind.list.add(new Move(strArrSplit2));
                            }
                        }
                    }
                }
            }
            i3++;
            i2 = -1;
            c = 0;
        }
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        for (Opponent opponent2 : arrayList) {
            (opponent2.side.equals("ally") ? arrayList2 : arrayList3).add(opponent2);
            opponent2.list.sort(Comparator.comparing(new Function() {
                @Override
                public final Object apply(Object obj) {
                    return ((BattleDetails.Move) obj).field(2);
                }
            }));
        }
        final String actorId=str;
        arrayList2.sort(Comparator.comparingInt(new ToIntFunction() {
            @Override
            public final int applyAsInt(Object obj) {
                return BattleDetails.lambda$new$1(actorId, (BattleDetails.Opponent) obj);
            }
        }));
        this.actor = str;
        this.allies = Collections.unmodifiableList(arrayList2);
        this.opponents = Collections.unmodifiableList(arrayList3);
    }

    static int lambda$new$1(String str, Opponent opponent) {
        return !opponent.field(0).equals(str) ? 1 : 0;
    }

    private static boolean validRatio(String str) {
        if (str.equals("?") || str.equals("-")) {
            return true;
        }
        try {
            double d = Double.parseDouble(str);
            return Double.isFinite(d) && d >= 0.0d && d <= 64.0d;
        } catch (NumberFormatException unused) {
            return false;
        }
    }

    private static boolean id(String str) {
        return str.matches("[0-5]");
    }

    private static Opponent find(List<Opponent> list, String str) {
        for (Opponent opponent : list) {
            if (opponent.field(0).equals(str)) {
                return opponent;
            }
        }
        return null;
    }

    private static boolean bounded(String[] strArr) {
        for (String str : strArr) {
            if (str.length() > 240) {
                return false;
            }
        }
        return true;
    }
}
