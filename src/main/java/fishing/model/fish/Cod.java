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
public class Cod extends Fish {
    /**
     * Creates the fish.
     */
    public Cod() {
        super("Cod", Rarity.COMMON, "07.png", TimeOfDay.AFTERNOON,
                "Call of Duty Fish.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.QUICK.createBehaviors(random);
    }
}
