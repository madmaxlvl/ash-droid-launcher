package org.libsdl.app;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
@RunWith(RobolectricTestRunner.class) @Config(sdk=33)
public class RuntimeSettingsTest {
  private void field(String name,Object value)throws Exception{java.lang.reflect.Field f=PfdRuntime.class.getDeclaredField(name);f.setAccessible(true);f.set(null,value);}
  @Before public void setup()throws Exception{field("speedAvailable",true);field("speed",100);field("boost",200);field("preferences",RuntimeEnvironment.getApplication().getSharedPreferences("runtime-test",0));}
  @After public void clear()throws Exception{field("speedAvailable",false);field("speed",100);field("preferences",null);}
  @Test public void toggleReturnsToRememberedBoostAndCycleDoesNotEnableIt(){
    PfdRuntime.cycleBoost();assertEquals(300,PfdRuntime.boost());assertEquals(100,PfdRuntime.speed());
    PfdRuntime.toggleSpeed();assertEquals(300,PfdRuntime.speed());PfdRuntime.toggleSpeed();assertEquals(100,PfdRuntime.speed());
    PfdRuntime.toggleSpeed();assertEquals(300,PfdRuntime.speed());PfdRuntime.cycleBoost();assertEquals(150,PfdRuntime.speed());
  }
  @Test public void explicitAwakePreferenceOverridesSdlButUnsetKeepsItsDefault(){
    android.content.Context c=RuntimeEnvironment.getApplication();android.content.SharedPreferences prefs=c.getSharedPreferences("pfd-touch-feedback",0);prefs.edit().clear().commit();
    assertTrue(io.github.afsenovilla.ashdroid.ui.TouchPrefs.keepAwake(c,true));assertFalse(io.github.afsenovilla.ashdroid.ui.TouchPrefs.keepAwake(c,false));
    prefs.edit().putBoolean("awake",false).commit();assertFalse(io.github.afsenovilla.ashdroid.ui.TouchPrefs.keepAwake(c,true));
    prefs.edit().putBoolean("awake",true).commit();assertTrue(io.github.afsenovilla.ashdroid.ui.TouchPrefs.keepAwake(c,false));prefs.edit().clear().commit();
  }
  @Test public void unavailableSpeedNeverChangesGameSpeed()throws Exception{field("speedAvailable",false);PfdRuntime.toggleSpeed();assertEquals(100,PfdRuntime.speed());}
}
