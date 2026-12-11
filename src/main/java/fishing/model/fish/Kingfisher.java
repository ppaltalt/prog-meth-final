package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Rare fish that only bites during the Night. It moves with the BOB_AND_JOLT behaviour set.
 */
public class Kingfisher extends Fish {
    /**
     * Creates the fish.
     */
    public Kingfisher() {
        super("Kingfisher", Rarity.RARE, "20.png", TimeOfDay.NIGHT,
                "...I don't think that's a fish bro.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.BOB_AND_JOLT.createBehaviors(random);
    }
}
