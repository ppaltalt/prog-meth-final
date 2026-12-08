package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.FishBehavior;

import java.util.List;
import java.util.Random;

/**
 * Common. Bites all day. Gentle bob.
 */
public class Carp extends Fish {

    /** Creates the species. */
    public Carp() {
        super("Carp", Rarity.COMMON, "carp.png");
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.20, 3.0));
    }
}
