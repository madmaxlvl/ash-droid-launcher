package org.libsdl.app;
import java.util.*;
/** Read-only snapshots of active battlers. Unsupported values remain unavailable. */
public final class BattleDetails {
  public static final String MARKER="@PFD030_STATS";
  public static final class Move {
    private final String[] values;
    private Move(String[] row){values=row.clone();}
    public String field(int i){return values[i];}
  }
  public static final class Opponent {
    private final String[] fields;
    private String description="", item="", active="";
    private final ArrayList<Move> list=new ArrayList<>();
    public final List<Move> moves=Collections.unmodifiableList(list);
    private Opponent(String[] fields){this.fields=fields.clone();}
    public String field(int index){return fields[index];}
    public String abilityDescription(){return description;}
    public String heldItem(){return item;}
    public String abilityActive(){return active;}
  }
  public final List<Opponent> opponents;
  public BattleDetails(String[] raw,int start) {
    ArrayList<Opponent> list=new ArrayList<>();
    for(int i=start;i<raw.length&&list.size()<3;i++) {
      String[] row=raw[i].split("\t",-1);
      if(row.length!=13 || !row[0].matches("[0-9]{1,2}") || row[1].isEmpty() || !bounded(row))continue;
      boolean duplicate=false;for(Opponent o:list)if(o.field(0).equals(row[0]))duplicate=true;
      if(!duplicate)list.add(new Opponent(row));
    }
    for(int i=start;i<raw.length;i++) {
      String[] row=raw[i].split("\t",-1);
      if(!bounded(row)||row.length<2)continue;
      for(Opponent o:list)if(o.field(0).equals(row[1])) {
        if(row.length==5 && row[0].equals("A")){o.description=row[2];o.item=row[3];o.active=row[4];}
        if(row.length==12 && row[0].equals("M") && row[2].matches("[0-3]") && !row[3].isEmpty() && o.list.size()<4){
          boolean duplicate=false;for(Move m:o.list)if(m.field(2).equals(row[2]))duplicate=true;
          if(!duplicate)o.list.add(new Move(row));
        }
      }
    }
    opponents=Collections.unmodifiableList(list);
  }
  private static boolean bounded(String[] row){for(String s:row)if(s.length()>240)return false;return true;}
}
