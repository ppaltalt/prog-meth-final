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
public class Wireshark extends Fish {
    /**
     * Creates the fish.
     */
    public Wireshark() {
        super("Wireshark", Rarity.SUPER_RARE, "26.png", TimeOfDay.NIGHT,
                "HTTP/1.1 429 Too Many Requests");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.TRICKY.createBehaviors(random);
    }
}
