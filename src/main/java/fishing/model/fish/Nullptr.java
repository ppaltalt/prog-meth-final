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
public class Nullptr extends Fish {
    /**
     * Creates the fish.
     */
    public Nullptr() {
        super("nullptr", Rarity.SUPER_RARE, "24.png", TimeOfDay.AFTERNOON,
                "java.lang.ArrayIndexOutOfBoundsException: Index 224 out of bounds for length 30");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.RESTLESS.createBehaviors(random);
    }
}
