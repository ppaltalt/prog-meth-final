package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A SSR fish that only bites during the Night. It moves with the SSR_MOVES behaviour set.
 */
public class Steamhappy extends Fish {
    /**
     * Creates the fish.
     */
    public Steamhappy() {
        super("Steamhappy", Rarity.SSR, "28.png", TimeOfDay.NIGHT,
                "I LOVE FISHING");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.SSR_MOVES.createBehaviors(random);
    }
}
