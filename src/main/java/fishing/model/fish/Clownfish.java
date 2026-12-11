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
public class Clownfish extends Fish {
    /**
     * Creates the fish.
     */
    public Clownfish() {
        super("Clownfish", Rarity.COMMON, "01.png", TimeOfDay.DAY,
                "You found Nemo.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.GENTLE.createBehaviors(random);
    }
}
