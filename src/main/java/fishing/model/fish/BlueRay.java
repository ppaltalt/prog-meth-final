package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Super Rare fish that only bites during the Night. It moves with the TRICKY behaviour set.
 */
public class BlueRay extends Fish {
    /**
     * Creates the fish.
     */
    public BlueRay() {
        super("Blue Ray", Rarity.SUPER_RARE, "25.png", TimeOfDay.NIGHT,
                "May unexpectedly play audio.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.TRICKY.createBehaviors(random);
    }
}
