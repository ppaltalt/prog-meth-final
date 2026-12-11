package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Rare fish that only bites during the Afternoon. It moves with the BOB_AND_JOLT behaviour set.
 */
public class Chippy extends Fish {
    /**
     * Creates the fish.
     */
    public Chippy() {
        super("Chippy", Rarity.RARE, "19.png", TimeOfDay.AFTERNOON,
                "Fish n Chips Friend");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.BOB_AND_JOLT.createBehaviors(random);
    }
}
