package fishing.model.behavior;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;

import java.util.ArrayList;
import java.util.Random;

/**
 * The groups of behaviours a fish can use in the minigame. Which set a fish gets
 * depends on its rarity and its time period (see forFish()).
 */
public enum BehaviorSet {
    /** Slow bobbing. */
    GENTLE,
    /** Faster bobbing. */
    QUICK,
    /** Sinks to the bottom, then jumps back up. */
    SINKING,
    /** Bobs and hides now and then. */
    BOB_AND_HIDE,
    /** Bobs and jolts now and then. */
    BOB_AND_JOLT,
    /** Bobs, jolts and sinks. */
    RESTLESS,
    /** Bobs, jolts and makes 2 clones. */
    TRICKY,
    /** Bobs, jolts, hides and makes 5 clones. */
    SSR_MOVES;

    /**
     * Makes new behaviour objects for this set. New objects are needed for every fight
     * because the behaviours keep their own timers.
     *
     * @param random random number generator for the behaviours that need it
     * @return the list of behaviours
     */
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        ArrayList<FishBehavior> behaviors = new ArrayList<>();
        if (this == GENTLE) {
            behaviors.add(new BobbingBehavior(0.20, 3.0));
        } else if (this == QUICK) {
            behaviors.add(new BobbingBehavior(0.25, 2.0));
        } else if (this == SINKING) {
            behaviors.add(new SinkingBehavior(0.35, random));
        } else if (this == BOB_AND_HIDE) {
            behaviors.add(new BobbingBehavior(0.12, 3.0));
            behaviors.add(new HidingBehavior(1.0, 2.0));
        } else if (this == BOB_AND_JOLT) {
            behaviors.add(new BobbingBehavior(0.12, 2.5));
            behaviors.add(new JoltingBehavior(0.20, 1.5, 3.0, random));
        } else if (this == RESTLESS) {
            behaviors.add(new BobbingBehavior(0.18, 2.6));
            behaviors.add(new JoltingBehavior(0.20, 3.0, 3.0, random));
            behaviors.add(new SinkingBehavior(0.3, random));
        } else if (this == TRICKY) {
            behaviors.add(new BobbingBehavior(0.18, 2.6));
            behaviors.add(new JoltingBehavior(0.20, 1.8, 3.2, random));
            behaviors.add(new TrickingBehavior(2, 2.0, 1.2, random));
        } else {
            behaviors.add(new BobbingBehavior(0.20, 3.0));
            behaviors.add(new JoltingBehavior(0.20, 2.0, 3.5, random));
            behaviors.add(new HidingBehavior(6.0, 1.0));
            behaviors.add(new TrickingBehavior(5, 2.0, 1.2, random));
        }
        return behaviors;
    }

    /**
     * Picks the behaviour set for a fish from its rarity and time period.
     * SSR fish always use SSR_MOVES.
     *
     * @param rarity the fish's rarity
     * @param time the fish's time period
     * @return the behaviour set
     */
    public static BehaviorSet forFish(Rarity rarity, TimeOfDay time) {
        if (rarity == Rarity.COMMON) {
            if (time == TimeOfDay.DAY) {
                return GENTLE;
            } else if (time == TimeOfDay.AFTERNOON) {
                return QUICK;
            } else {
                return SINKING;
            }
        } else if (rarity == Rarity.RARE) {
            if (time == TimeOfDay.DAY) {
                return BOB_AND_HIDE;
            } else {
                return BOB_AND_JOLT;
            }
        } else if (rarity == Rarity.SUPER_RARE) {
            if (time == TimeOfDay.NIGHT) {
                return TRICKY;
            } else {
                return RESTLESS;
            }
        } else {
            return SSR_MOVES;
        }
    }
}
