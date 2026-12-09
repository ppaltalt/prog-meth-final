package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.FishBehavior;

import java.util.List;
import java.util.Random;

import static fishing.logic.FishCatalog.BOB_AND_HIDE;

/**
 * Rare. Day only. Worth far more than its rarity normally gives.
 */
public class Goldfish extends Fish {

    /** Points a Goldfish is worth before the discovery and cast bonuses. */
    public static final int BASE_POINTS = 100;

    /** Creates the species. */
    public Goldfish() {
        super("Goldfish", Rarity.RARE, "16.png",
                "How will this affect the price of gold? (x2 Point Value)", TimeOfDay.DAY);
    }

    @Override
    public int getBasePoints() {
        return BASE_POINTS;
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return BOB_AND_HIDE.apply(random);
    }
}
