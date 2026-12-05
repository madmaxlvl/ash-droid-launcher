package org.libsdl.app;
import static org.junit.Assert.*;
import org.junit.Test;
public class NamingKeyboardTest {
  private String[] fields(){return DsMenuViewTest.nativeNameFields("Max",1,12,0,1);}
  @Test public void nativeSlotsPreserveSpacesAndActualTabOrder(){
    NamingKeyboard k=NamingKeyboard.parse(fields());assertNotNull(k);assertEquals(4,k.tabs());assertEquals("UPPER",k.label(0));assertEquals("lower",k.label(1));assertEquals("accents",k.label(2));assertEquals("other",k.label(3));
    assertEquals("A",k.key(0));assertEquals("B",k.key(1));assertEquals(" ",k.key(10));assertEquals("K",k.key(13));assertEquals("0",k.key(52));assertEquals("",k.key(65));assertEquals(3,k.caret);
  }
  @Test public void oneFocusMatchesTheNativeCursorIncludingTabAndDeleteControls(){
    NamingKeyboard k=NamingKeyboard.parse(fields());assertTrue(k.focused("name-key","0:1"));assertFalse(k.focused("name-key","0:0"));assertFalse(k.focused("name-key","1:1"));
    String[] f=fields();f[7]="2";f[8]="-4";k=NamingKeyboard.parse(f);assertTrue(k.focused("name-tab","2"));assertEquals("À",k.key(0));
    f[8]="-2";assertTrue(NamingKeyboard.parse(f).focused("delete",""));f[8]="-1";assertTrue(NamingKeyboard.parse(f).focused("done",""));
  }
  @Test public void malformedAndUnboundedLayoutsStayUnavailable(){
    for(int index:new int[]{7,8,9,10,11,12}){String[] f=fields();f[index]="10000";assertNull(NamingKeyboard.parse(f));}
    String[] f=fields();f[14]="bad\nkeys";assertNull(NamingKeyboard.parse(f));f=fields();f[3]="0";assertNull(NamingKeyboard.parse(f));
  }
}
