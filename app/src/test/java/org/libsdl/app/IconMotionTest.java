package org.libsdl.app;

import static org.junit.Assert.*;
import io.github.afsenovilla.ashdroid.ui.IconMotion;
import org.junit.Test;

public class IconMotionTest {
    private static final String[] IDS={"POKEMON","FIGHT","RUN","BAG","POKEDEX","APP_OPTIONS","GAME_OPTIONS","SAVE","QUESTS","INFO","PLAYER","MENU"};

    @Test public void actionsStayBoundedAndReducedMotionScalesEveryTransform() {
        IconMotion full=new IconMotion(),reduced=new IconMotion();
        for(String id:IDS)for(long t=41;t<15000;t+=41) {
            full.sample(id,t,1);reduced.sample(id,t,.3f);
            assertTrue(id,Math.abs(full.x)<=.026f&&Math.abs(full.y)<=.056f);
            assertTrue(id,Math.abs(full.rotation)<=15.001f);
            assertTrue(id,full.scale>=1&&full.scale<=1.076f);
            assertTrue(id,full.flare>=0&&full.flare<=1);
            assertEquals(full.x*.3f,reduced.x,.00001f);
            assertEquals(full.y*.3f,reduced.y,.00001f);
            assertEquals(full.rotation*.3f,reduced.rotation,.0001f);
            assertEquals(1+(full.scale-1)*.3f,reduced.scale,.00001f);
            assertEquals(full.flare*.3f,reduced.flare,.00001f);
        }
    }

    @Test public void stillAndDisabledActionsHaveNoTransformsOrFlares() {
        IconMotion motion=new IconMotion();
        for(String id:IDS)for(long time:new long[]{0,440,1800,6000}) {
            motion.sample(id,time,0);
            assertEquals(0,motion.x,0);assertEquals(0,motion.y,0);assertEquals(0,motion.rotation,0);
            assertEquals(1,motion.scale,0);assertEquals(0,motion.flare,0);
        }
    }

    @Test public void ballHasAQuietRestAndSneakerTakesTwoStrides() {
        IconMotion motion=new IconMotion();
        motion.sample("POKEMON",2200,1);assertEquals(0,motion.rotation,0);
        motion.sample("POKEMON",220,1);assertTrue(Math.abs(motion.rotation)>1);
        motion.sample("RUN",210,1);assertTrue(motion.y<-.04f);
        motion.sample("RUN",1060,1);assertTrue(motion.y<-.04f);
    }
}
