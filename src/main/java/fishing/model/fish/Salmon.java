package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Common fish that only bites during the Afternoon. It moves with the QUICK behaviour set.
 */
public class Salmon extends Fish {
    /**
     * Creates the fish.
     */
    public Salmon() {
        super("Salmon", Rarity.COMMON, "06.png", TimeOfDay.AFTERNOON,
                "What?");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.QUICK.createBehaviors(random);
    }
}
