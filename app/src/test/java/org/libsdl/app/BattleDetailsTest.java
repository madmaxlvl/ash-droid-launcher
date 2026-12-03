package org.libsdl.app;
import static org.junit.Assert.*;
import org.junit.Test;
public class BattleDetailsTest {
  private String row="1\tFoe\t20\t30\t50\tNONE\t1\t2\t3\t4\t5\tFIRE\tBlaze";
  @Test public void legacyRowsRemainUsableAndExtensionsStayAttachedToTheirBattler(){
    BattleDetails d=new BattleDetails(new String[]{"M\t1\t0\tEmber\tFIRE\t3\t25\t40\t100\t1\t0\tMay burn",row,"A\t1\tActual ability text\tCharcoal\tfalse","A\t3\tWrong opponent\t\t"},0);
    assertEquals(1,d.opponents.size());BattleDetails.Opponent o=d.opponents.get(0);
    assertEquals("Actual ability text",o.abilityDescription());assertEquals("Charcoal",o.heldItem());assertEquals("false",o.abilityActive());
    assertEquals("Ember",o.moves.get(0).field(3));assertEquals("3",o.moves.get(0).field(5));
    assertEquals("",new BattleDetails(new String[]{row},0).opponents.get(0).abilityDescription());
  }
  @Test public void malformedDuplicateAndOversizedMoveRowsAreRejected(){
    BattleDetails d=new BattleDetails(new String[]{row,row,"M\t1\t9\tInvalid\t\t\t\t\t\t\t\t","M\t1\t0\tEmber\tFIRE\t3\t25\t40\t100\t1\t0\t", "M\t1\t0\tDuplicate\t\t\t\t\t\t\t\t","A\t1\t"+new String(new char[241]).replace('\0','x')+"\t\t"},0);
    assertEquals(1,d.opponents.size());assertEquals(1,d.opponents.get(0).moves.size());assertEquals("",d.opponents.get(0).abilityDescription());
  }
}
