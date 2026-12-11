package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Rare fish that only bites during the Day. It gives 300 base points instead of
 * the usual 50 for a Rare fish.
 */
public class Goldfish extends Fish {
    /** The base points of a Goldfish. */
    public static final int BASE_POINTS = 300;

    /**
     * Creates the fish.
     */
    public Goldfish() {
        super("Goldfish", Rarity.RARE, "16.png", TimeOfDay.DAY,
                "How will this affect the price of gold? (300 Base Points)");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.BOB_AND_HIDE.createBehaviors(random);
    }

    @Override
    public int getBasePoints() {
        return BASE_POINTS;
    }
}
