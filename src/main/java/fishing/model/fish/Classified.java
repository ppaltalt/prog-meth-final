package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Super Rare fish that only bites during the Afternoon. It moves with the RESTLESS behaviour set.
 */
public class Classified extends Fish {
    /**
     * Creates the fish.
     */
    public Classified() {
        super("Classified", Rarity.SUPER_RARE, "23.png", TimeOfDay.AFTERNOON,
                "[Information Redacted to Maintain Peace and Order]");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.RESTLESS.createBehaviors(random);
    }
}
