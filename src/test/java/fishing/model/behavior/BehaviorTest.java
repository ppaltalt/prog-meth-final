package fishing.model.behavior;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BehaviorTest {
    private static final double DELTA = 0.000001;

    @Test
    void bobbingGoesUpThenComesBack() {
        BobbingBehavior bobbing = new BobbingBehavior(0.2, 2.0);
        double position = 0.5;
        position += bobbing.move(0.5, position);
        assertEquals(0.7, position, DELTA);
        position += bobbing.move(1.5, position);
        assertEquals(0.5, position, DELTA);
    }

    @Test
    void joltingWaitsThenJumps() {
        JoltingBehavior jolting = new JoltingBehavior(0.3, 1.0, 1.0, new Random(1));
        assertEquals(0, jolting.move(0.5, 0.5), DELTA);
        double jump = jolting.move(0.6, 0.5);
        assertEquals(0.3, Math.abs(jump), DELTA);
    }

    @Test
    void sinkingSinksThenRises() {
        SinkingBehavior sinking = new SinkingBehavior(0.5, new Random(2));
        assertEquals(-0.05, sinking.move(0.1, 0.5), DELTA);
        assertFalse(sinking.isRising());

        assertEquals(0, sinking.move(0.1, SinkingBehavior.BOTTOM), DELTA);
        assertTrue(sinking.isRising());
        assertTrue(sinking.move(0.1, SinkingBehavior.BOTTOM) > 0);
    }

    @Test
    void sinkingStopsRisingAtItsTarget() {
        SinkingBehavior sinking = new SinkingBehavior(0.5, new Random(3));
        double position = 0.0;
        sinking.move(0.1, position);
        for (int i = 0; i < 100 && sinking.isRising(); i++) {
            position += sinking.move(0.05, position);
        }
        assertFalse(sinking.isRising());
        assertTrue(position >= 0.5 && position <= 0.9 + DELTA);
    }

    @Test
    void hidingFadesOutAndBackIn() {
        HidingBehavior hiding = new HidingBehavior(1.0, 2.0);
        assertEquals(1.0, hiding.getOpacity(), DELTA);
        assertEquals(0, hiding.move(1.5, 0.5), DELTA);
        assertEquals(0.0, hiding.getOpacity(), DELTA);
        hiding.move(1.5, 0.5);
        assertEquals(1.0, hiding.getOpacity(), DELTA);
        assertTrue(hiding.getGhostClones().isEmpty());
    }

    @Test
    void hidingIsHalfVisibleMidFade() {
        HidingBehavior hiding = new HidingBehavior(1.0, 2.0);
        hiding.move(1.0 - HidingBehavior.FADE_TIME / 2, 0.5);
        assertEquals(0.5, hiding.getOpacity(), DELTA);
    }

    @Test
    void trickingMakesSeeThroughClones() {
        TrickingBehavior tricking = new TrickingBehavior(3, 2.0, 1.2, new Random(4));
        assertEquals(3, tricking.getCloneCount());
        assertEquals(1.0, tricking.getOpacity(), DELTA);
        boolean sawClone = false;
        for (int i = 0; i < 40; i++) {
            assertEquals(0, tricking.move(0.1, 0.5), DELTA);
            ArrayList<GhostClone> clones = tricking.getGhostClones();
            assertTrue(clones.size() <= 3);
            for (GhostClone clone : clones) {
                sawClone = true;
                assertTrue(clone.getOpacity() > 0 && clone.getOpacity() <= TrickingBehavior.CLONE_OPACITY + DELTA);
                assertTrue(Math.abs(clone.getOffset()) <= 0.18 + DELTA);
            }
        }
        assertTrue(sawClone);
    }

    @Test
    void badValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new BobbingBehavior(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> new JoltingBehavior(0.2, 2, 1, new Random()));
        assertThrows(IllegalArgumentException.class, () -> new SinkingBehavior(0, new Random()));
        assertThrows(IllegalArgumentException.class, () -> new HidingBehavior(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new TrickingBehavior(-1, 1, 1, new Random()));
    }

    @Test
    void behaviorSetTableMatchesTheReadme() {
        assertEquals(BehaviorSet.GENTLE, BehaviorSet.forFish(Rarity.COMMON, TimeOfDay.DAY));
        assertEquals(BehaviorSet.QUICK, BehaviorSet.forFish(Rarity.COMMON, TimeOfDay.AFTERNOON));
        assertEquals(BehaviorSet.SINKING, BehaviorSet.forFish(Rarity.COMMON, TimeOfDay.NIGHT));
        assertEquals(BehaviorSet.BOB_AND_HIDE, BehaviorSet.forFish(Rarity.RARE, TimeOfDay.DAY));
        assertEquals(BehaviorSet.BOB_AND_JOLT, BehaviorSet.forFish(Rarity.RARE, TimeOfDay.AFTERNOON));
        assertEquals(BehaviorSet.BOB_AND_JOLT, BehaviorSet.forFish(Rarity.RARE, TimeOfDay.NIGHT));
        assertEquals(BehaviorSet.RESTLESS, BehaviorSet.forFish(Rarity.SUPER_RARE, TimeOfDay.DAY));
        assertEquals(BehaviorSet.RESTLESS, BehaviorSet.forFish(Rarity.SUPER_RARE, TimeOfDay.AFTERNOON));
        assertEquals(BehaviorSet.TRICKY, BehaviorSet.forFish(Rarity.SUPER_RARE, TimeOfDay.NIGHT));
        assertEquals(BehaviorSet.SSR_MOVES, BehaviorSet.forFish(Rarity.SSR, TimeOfDay.NIGHT));
    }

    @Test
    void behaviorSetsMakeTheRightBehaviors() {
        Random random = new Random(5);
        assertEquals(1, BehaviorSet.GENTLE.createBehaviors(random).size());
        assertTrue(BehaviorSet.SINKING.createBehaviors(random).get(0) instanceof SinkingBehavior);
        assertTrue(BehaviorSet.BOB_AND_HIDE.createBehaviors(random).get(1) instanceof HidingBehavior);
        assertTrue(BehaviorSet.BOB_AND_JOLT.createBehaviors(random).get(1) instanceof JoltingBehavior);
        assertEquals(3, BehaviorSet.RESTLESS.createBehaviors(random).size());
        assertTrue(BehaviorSet.TRICKY.createBehaviors(random).get(2) instanceof TrickingBehavior);
        assertEquals(4, BehaviorSet.SSR_MOVES.createBehaviors(random).size());
    }

    @Test
    void everySetMakesNewObjects() {
        Random random = new Random(6);
        for (BehaviorSet set : BehaviorSet.values()) {
            ArrayList<FishBehavior> first = set.createBehaviors(random);
            ArrayList<FishBehavior> second = set.createBehaviors(random);
            assertFalse(first.isEmpty());
            assertTrue(first.get(0) != second.get(0));
        }
    }
}
