package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.DartingBehavior;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.JoltingBehavior;

import java.util.List;
import java.util.Random;

/**
 * SSR. Day only. Bobs, jolts and darts.
 */
public class GoldenKoi extends Fish {

    /** Creates the species. */
    public GoldenKoi() {
        super("Golden Koi", Rarity.SSR, "golden_koi.png", TimeOfDay.DAY);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.20, 3.0), new JoltingBehavior(0.20, 2.0, 3.5, random), new DartingBehavior(0.4, 2.0, random));
    }
}
