package org.libsdl.app;
import static org.junit.Assert.*;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=33)
public class PfdRuntimeTest {
  private final String token = "11111111-2222-3333-4444-555555555555";
  private final List<String> received = new ArrayList<>();
  private final PfdRuntime.Receiver listener = received::add;
  private String packet(String session, String context) {
    StringBuilder b = new StringBuilder();
    for(String s:new String[]{session,"2","field",context,"100000","BAG|Bag"}) b.append(Base64.encodeToString(s.getBytes(StandardCharsets.UTF_8),Base64.NO_WRAP)).append('\n');
    return b.toString();
  }
  @Before public void begin() { PfdRuntime.listen(token,listener); }
  @After public void stop() { PfdRuntime.stop(listener); }
  @Test public void changedContextDiscardsQueuedAndNewStaleCommands() {
    assertTrue(PfdRuntime.publish(packet(token,"123-1")));
    assertTrue(PfdRuntime.send(token,"123-1","open","BAG"));
    assertTrue(PfdRuntime.publish(packet(token,"123-2")));
    assertFalse(PfdRuntime.send(token,"123-1","open","SAVE"));
    assertEquals("",PfdRuntime.take("123-1"));
    assertEquals("",PfdRuntime.take("123-2"));
    assertFalse(PfdRuntime.publish(packet("wrong","123-3")));
    assertFalse(PfdRuntime.send("wrong","123-2","open","BAG"));
    assertEquals(2,received.size());
  }
  @Test public void textCommandsAreBoundedOrderedAndConsumedOnce() {
    PfdRuntime.publish(packet(token,"123-9"));
    for(int i=0;i<32;i++) assertTrue(PfdRuntime.send(token,"123-9","char",String.valueOf(i)));
    assertFalse(PfdRuntime.send(token,"123-9","char","overflow"));
    String[] fields=PfdRuntime.take("123-9").split("\n");
    assertEquals(64,fields.length);
    for(int i=0;i<32;i++) assertEquals(String.valueOf(i),new String(Base64.decode(fields[i*2+1],Base64.DEFAULT),StandardCharsets.UTF_8));
    assertEquals("",PfdRuntime.take("123-9"));
  }
  @Test public void loadingRecoveryDiscardsPendingCommandsOnlyForItsOwnSession() {
    PfdRuntime.publish(packet(token,"123-1"));
    assertTrue(PfdRuntime.send(token,"123-1","open","SAVE"));
    PfdRuntime.discardPending("old-session");
    assertFalse(PfdRuntime.take("123-1").isEmpty());
    assertTrue(PfdRuntime.send(token,"123-1","open","SAVE"));
    PfdRuntime.discardPending(token);
    assertEquals("",PfdRuntime.take("123-1"));
  }
  @Test public void closedPresentationCannotAcceptCommands() {
    PfdRuntime.publish(packet(token,"123-1"));
    PfdRuntime.stop(listener);
    assertFalse(PfdRuntime.send(token,"123-1","open","BAG"));
    assertFalse(PfdRuntime.publish(packet(token,"123-1")));
    assertEquals("",PfdRuntime.session());
  }
}
