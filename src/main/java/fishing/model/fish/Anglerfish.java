package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Rare fish that only bites during the Day. It moves with the BOB_AND_HIDE behaviour set.
 */
public class Anglerfish extends Fish {
    /**
     * Creates the fish.
     */
    public Anglerfish() {
        super("Anglerfish", Rarity.RARE, "17.png", TimeOfDay.DAY,
                "Look who's laughing now.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.BOB_AND_HIDE.createBehaviors(random);
    }
}
