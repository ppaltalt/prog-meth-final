package fishing.model.fish;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Super Rare fish that only bites during the Night. It moves with the TRICKY behaviour set.
 */
public class PhishingLink extends Fish {
    /**
     * Creates the fish.
     */
    public PhishingLink() {
        super("Phishing Link", Rarity.SUPER_RARE, "27.png", TimeOfDay.NIGHT,
                "Your connection to this fish is not secure.");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.TRICKY.createBehaviors(random);
    }
}
