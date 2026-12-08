package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.SinkingBehavior;

import java.util.List;
import java.util.Random;

/**
 * Common. Dusk and night. Sinks, then swims back up.
 */
public class Catfish extends Fish {

    /** Creates the species. */
    public Catfish() {
        super("Catfish", Rarity.COMMON, "catfish.png", TimeOfDay.DUSK, TimeOfDay.NIGHT);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.10, 3.0), new SinkingBehavior(0.10, random));
    }
}
