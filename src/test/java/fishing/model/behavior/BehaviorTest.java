package fishing.model.behavior;

import org.junit.jupiter.api.Test;

import java.util.List;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BehaviorTest {

    private static final double DT = 0.01;

    @Test
    void bobbingReturnsToTheStartAfterOnePeriod() {
        BobbingBehavior bobbing = new BobbingBehavior(0.2, 2.0);
        double offset = 0;
        double highest = 0;
        for (int i = 0; i < 200; i++) {
            offset += bobbing.move(DT, 0.5 + offset);
            highest = Math.max(highest, Math.abs(offset));
        }
        assertEquals(0, offset, 1e-9);
        assertEquals(0.2, highest, 1e-3);
    }

    @Test
    void bobbingRejectsBadSettings() {
        assertThrows(IllegalArgumentException.class, () -> new BobbingBehavior(0.2, 0));
    }

    @Test
    void joltingWaitsThenJumpsByItsStrength() {
        JoltingBehavior jolting = new JoltingBehavior(0.25, 1.0, 2.0, new Random(1));
        assertEquals(0, jolting.move(0.99, 0.5));
        assertEquals(0.25, Math.abs(jolting.move(1.01, 0.5)), 1e-9);
    }

    @Test
    void joltingLeansTowardTheMiddle() {
        JoltingBehavior jolting = new JoltingBehavior(0.1, 1.0, 1.0, new Random(2));
        int up = 0;
        for (int i = 0; i < 1000; i++) {
            if (jolting.move(1.0, 0.1) > 0) {
                up++;
            }
        }
        assertTrue(up > 600, "a fish near the bottom should mostly jolt up, got " + up);
    }

    @Test
    void dartingSprintsToTheFarEnd() {
        DartingBehavior darting = new DartingBehavior(1.0, 0.5, new Random(3));
        double position = 0.2;
        for (int i = 0; i < 300 && position < 0.9; i++) {
            position += darting.move(DT, position);
        }
        assertTrue(position >= 0.9, "should have darted to the top, got " + position);
    }

    @Test
    void dartingRestsBeforeTheFirstSprint() {
        DartingBehavior darting = new DartingBehavior(1.0, 0.5, new Random(4));
        assertEquals(0, darting.move(0.4, 0.5));
    }

    @Test
    void trickingCreatesIndependentBobbingClonesThatFade() {
        TrickingBehavior tricking = new TrickingBehavior(2, 1.0, 1.0, new Random(1));

        // At least one clone should be visible at some point in the cycle, and clones can differ.
        boolean sawVisible = false;
        boolean sawInvisible = false;
        boolean sawPartialFade = false;
        double firstOffsetSample = Double.NaN;
        boolean offsetChanged = false;
        for (int i = 0; i < 240; i++) {
            tricking.move(0.05, 0.5);
            var clones = tricking.getGhostClones();
            if (clones.isEmpty()) {
                sawInvisible = true;
                continue;
            }
            sawVisible = true;
            for (GhostClone clone : clones) {
                assertTrue(clone.opacity() > 0.0 && clone.opacity() <= TrickingBehavior.CLONE_OPACITY + 1e-9);
                if (clone.opacity() < TrickingBehavior.CLONE_OPACITY - 1e-3) {
                    sawPartialFade = true;
                }
                if (Double.isNaN(firstOffsetSample)) {
                    firstOffsetSample = clone.offset();
                } else if (Math.abs(clone.offset() - firstOffsetSample) > 1e-3) {
                    offsetChanged = true;
                }
            }
        }

        assertTrue(sawVisible, "clones should appear during uptime");
        assertTrue(sawInvisible, "clones should disappear during downtime");
        assertTrue(sawPartialFade, "clones should fade in or out");
        assertTrue(offsetChanged, "clones should bob independently over time");
    }

    @Test
    void trickingRejectsBadSettings() {
        assertThrows(IllegalArgumentException.class, () -> new TrickingBehavior(-1, 1.0, 1.0, new Random(1)));
        assertThrows(IllegalArgumentException.class, () -> new TrickingBehavior(1, 0.0, 1.0, new Random(1)));
        assertThrows(IllegalArgumentException.class, () -> new TrickingBehavior(1, 1.0, 0.0, new Random(1)));
    }

    @Test
    void hidingFadesOutThenFadesBackIn() {
        HidingBehavior hiding = new HidingBehavior(1.0, 0.5);
        assertEquals(1.0, hiding.getOpacity(), 1e-9);

        hiding.move(0.8, 0.5);
        double fadingOut = hiding.getOpacity();
        assertTrue(fadingOut > 0 && fadingOut < 1, "the fish should fade out instead of snapping");

        hiding.move(0.3, 0.5);
        assertEquals(HidingBehavior.HIDDEN_OPACITY, hiding.getOpacity(), 1e-9);
        assertEquals(0.0, HidingBehavior.HIDDEN_OPACITY, 1e-9, "a hidden fish is completely invisible");

        hiding.move(0.3, 0.5);
        double fadingIn = hiding.getOpacity();
        assertTrue(fadingIn > 0 && fadingIn < 1, "the fish should fade back in instead of snapping");

        hiding.move(0.1, 0.5);
        assertEquals(1.0, hiding.getOpacity(), 1e-9);
    }

    @Test
    void hidingRejectsBadSettings() {
        assertThrows(IllegalArgumentException.class, () -> new HidingBehavior(0, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new HidingBehavior(0.5, 0));
    }

    @Test
    void sinkingGoesDownThenSwimsBackUp() {
        SinkingBehavior sinking = new SinkingBehavior(0.5, new Random(5));
        assertEquals(-0.05, sinking.move(0.1, 0.5), 1e-9);

        double position = 0.5;
        for (int i = 0; i < 200 && !sinking.isRising(); i++) {
            position += sinking.move(DT, position);
        }
        assertTrue(sinking.isRising());
        assertTrue(position <= SinkingBehavior.BOTTOM);

        for (int i = 0; i < 500 && sinking.isRising(); i++) {
            position += sinking.move(DT, position);
        }
        assertFalse(sinking.isRising());
        assertTrue(position >= 0.5, "should have risen to at least the middle, got " + position);
    }
}
