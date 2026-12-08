package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.DartingBehavior;
import fishing.model.behavior.FishBehavior;

import java.util.List;
import java.util.Random;

/**
 * Super Rare. Day and dusk. Bobs and darts.
 */
public class Pike extends Fish {

    /** Creates the species. */
    public Pike() {
        super("Pike", Rarity.SUPER_RARE, "pike.png", TimeOfDay.DAY, TimeOfDay.DUSK);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.20, 2.5), new DartingBehavior(0.5, 1.5, random));
    }
}
