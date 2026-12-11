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
public class Trout extends Fish {
    /**
     * Creates the fish.
     */
    public Trout() {
        super("Trout", Rarity.COMMON, "00.png", TimeOfDay.DAY,
                "As basic as they come.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.GENTLE.createBehaviors(random);
    }
}
