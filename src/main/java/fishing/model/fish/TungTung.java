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
public class TungTung extends Fish {
    /**
     * Creates the fish.
     */
    public TungTung() {
        super("Tung Tung", Rarity.SSR, "29.png", TimeOfDay.NIGHT,
                "Three tungs before the sahur no more no less.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.SSR_MOVES.createBehaviors(random);
    }
}
