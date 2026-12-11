package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Common fish that only bites during the Day. It moves with the GENTLE behaviour set.
 */
public class Guppy extends Fish {
    /**
     * Creates the fish.
     */
    public Guppy() {
        super("Guppy", Rarity.COMMON, "03.png", TimeOfDay.DAY,
                "Fairly uninteresting.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.GENTLE.createBehaviors(random);
    }
}
