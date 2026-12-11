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
public class KoiFish extends Fish {
    /**
     * Creates the fish.
     */
    public KoiFish() {
        super("Koi Fish", Rarity.COMMON, "04.png", TimeOfDay.DAY,
                "I'm running out of ideas on what to write.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.GENTLE.createBehaviors(random);
    }
}
