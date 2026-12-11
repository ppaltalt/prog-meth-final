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
public class Starfish extends Fish {
    /**
     * Creates the fish.
     */
    public Starfish() {
        super("Starfish", Rarity.COMMON, "10.png", TimeOfDay.NIGHT,
                "5 stars and 5 points for creativity please Ajarn.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.SINKING.createBehaviors(random);
    }
}
