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
public class Pufferfish extends Fish {
    /**
     * Creates the fish.
     */
    public Pufferfish() {
        super("Pufferfish", Rarity.COMMON, "13.png", TimeOfDay.NIGHT,
                "Jesse, look at me, you are a blowfish. What does the blowfish do, Jesse?");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.SINKING.createBehaviors(random);
    }
}
