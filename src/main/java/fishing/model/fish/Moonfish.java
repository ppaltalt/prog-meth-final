package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.JoltingBehavior;

import java.util.List;
import java.util.Random;

/**
 * Super Rare. Night and dawn. Wide bob and jolts.
 */
public class Moonfish extends Fish {

    /** Creates the species. */
    public Moonfish() {
        super("Moonfish", Rarity.SUPER_RARE, "moonfish.png", TimeOfDay.NIGHT, TimeOfDay.DAWN);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.25, 3.0), new JoltingBehavior(0.20, 2.0, 3.5, random));
    }
}
