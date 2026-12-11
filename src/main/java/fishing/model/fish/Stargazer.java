package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Rare fish that only bites during the Afternoon. It moves with the BOB_AND_JOLT behaviour set.
 */
public class Stargazer extends Fish {
    /**
     * Creates the fish.
     */
    public Stargazer() {
        super("Stargazer", Rarity.RARE, "18.png", TimeOfDay.AFTERNOON,
                "Ugliest creature known to man.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.BOB_AND_JOLT.createBehaviors(random);
    }
}
