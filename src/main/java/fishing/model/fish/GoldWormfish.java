package fishing.model.fish;

import fishing.model.CatchReward;
import fishing.model.FishCollection;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.GoldWormBait;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.FishBehavior;
import fishing.model.behavior.TrickingBehavior;

import java.util.List;
import java.util.Random;

import static fishing.logic.FishCatalog.RESTLESS;

/**
 * SR. Day only. A gleaming Gold Wormfish: landing it gives the player Gold Wormfish
 * bait as well as counting toward the collection.
 */
public class GoldWormfish extends Fish {

    /** Creates the catch. */
    public GoldWormfish() {
        super("Gold Wormfish", Rarity.SUPER_RARE, "22.png",
                "Has a chance of catching SSR Fish. (Gained Gold Wormfish Bait)", TimeOfDay.DAY);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return RESTLESS.apply(random);
    }


    @Override
    public CatchReward onCaught(Player player, FishCollection collection, Random random, boolean castBonus) {
        boolean isNew = collection.record(this);
        int quantity = castBonus ? 2 : 1;
        player.getInventory().add(new GoldWormBait(), quantity);
        return new CatchReward(this, 0, isNew, "You found " + quantity + "x Gold Wormfish bait!");
    }
}
