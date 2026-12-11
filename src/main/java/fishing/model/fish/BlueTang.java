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
public class BlueTang extends Fish {
    /**
     * Creates the fish.
     */
    public BlueTang() {
        super("Blue Tang", Rarity.COMMON, "11.png", TimeOfDay.NIGHT,
                "You found Dory.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.SINKING.createBehaviors(random);
    }
}
