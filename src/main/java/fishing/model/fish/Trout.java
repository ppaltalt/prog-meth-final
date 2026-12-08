package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.JoltingBehavior;

import java.util.List;
import java.util.Random;

/**
 * Rare. Dawn and day. Bobs and jolts.
 */
public class Trout extends Fish {

    /** Creates the species. */
    public Trout() {
        super("Trout", Rarity.RARE, "trout.png", TimeOfDay.DAWN, TimeOfDay.DAY);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.20, 2.5), new JoltingBehavior(0.20, 1.5, 3.0, random));
    }
}
