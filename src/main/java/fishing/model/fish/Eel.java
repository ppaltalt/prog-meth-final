package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.DartingBehavior;
import fishing.model.behavior.FishBehavior;

import java.util.List;
import java.util.Random;

/**
 * Rare. Dusk and night. Bobs and darts.
 */
public class Eel extends Fish {

    /** Creates the species. */
    public Eel() {
        super("Eel", Rarity.RARE, "eel.png", TimeOfDay.DUSK, TimeOfDay.NIGHT);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.15, 2.0), new DartingBehavior(0.5, 1.5, random));
    }
}
