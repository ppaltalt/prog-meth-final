package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Common fish that only bites during the Night. It moves with the SINKING behaviour set.
 */
public class Stingray extends Fish {
    /**
     * Creates the fish.
     */
    public Stingray() {
        super("Stingray", Rarity.COMMON, "12.png", TimeOfDay.NIGHT,
                "Flat and smooth.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.SINKING.createBehaviors(random);
    }
}
