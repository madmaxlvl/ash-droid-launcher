package org.libsdl.app;
import java.util.*;
/** Optional snapshots of active opponents, read from the game, never calculated in Android. */
public final class BattleDetails {
  public static final String MARKER="@PFD030_STATS";
  public static final class Opponent {
    private final String[] fields;
    private Opponent(String[] fields){this.fields=fields.clone();}
    public String field(int index){return fields[index];}
  }
  public final List<Opponent> opponents;
  public BattleDetails(String[] raw,int start) {
    ArrayList<Opponent> list=new ArrayList<>();
    for(int i=start;i<raw.length&&list.size()<3;i++) {
      String[] row=raw[i].split("\t",-1);
      if(row.length!=13 || !row[0].matches("[0-9]{1,2}") || row[1].isEmpty())continue;
      boolean bounded=true;for(String value:row)if(value.length()>120)bounded=false;
      if(bounded)list.add(new Opponent(row));
    }
    opponents=Collections.unmodifiableList(list);
  }
}
