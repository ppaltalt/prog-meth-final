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
public class Eel extends Fish {
    /**
     * Creates the fish.
     */
    public Eel() {
        super("Eel", Rarity.COMMON, "14.png", TimeOfDay.NIGHT,
                "Serpent of the sea.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.SINKING.createBehaviors(random);
    }
}
