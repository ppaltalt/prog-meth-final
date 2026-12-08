package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.JoltingBehavior;
import fishing.model.behavior.SinkingBehavior;

import java.util.List;
import java.util.Random;

/**
 * SSR. Night only. Sinks, swims back up and jolts.
 */
public class AbyssLeviathan extends Fish {

    /** Creates the species. */
    public AbyssLeviathan() {
        super("Abyss Leviathan", Rarity.SSR, "abyss_leviathan.png", TimeOfDay.NIGHT);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.15, 3.0), new SinkingBehavior(0.12, random), new JoltingBehavior(0.25, 2.0, 3.5, random));
    }
}
