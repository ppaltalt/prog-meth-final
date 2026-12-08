package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.FishBehavior;

import java.util.List;
import java.util.Random;

/**
 * Common. Day only. Quicker bob.
 */
public class Bluegill extends Fish {

    /** Creates the species. */
    public Bluegill() {
        super("Bluegill", Rarity.COMMON, "bluegill.png", TimeOfDay.DAY);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.25, 2.0));
    }
}
