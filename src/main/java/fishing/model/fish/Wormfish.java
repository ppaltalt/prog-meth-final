package fishing.model.fish;

import fishing.model.CatchReward;
import fishing.model.FishCollection;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.WormBait;
import fishing.model.behavior.FishBehavior;

import java.util.List;
import java.util.Random;

import static fishing.logic.FishCatalog.BOB_AND_HIDE;

/**
 * Rare. Day only. A writhing Wormfish: landing it gives the player Wormfish bait as well as
 * counting toward the collection.
 */
public class Wormfish extends Fish {

    /** Creates the catch. */
    public Wormfish() {
        super("Wormfish", Rarity.RARE, "15.png",
                "Will only catch Rare and SR Fish. (Gained Wormfish Bait)", TimeOfDay.DAY);
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return BOB_AND_HIDE.apply(random);
    }

    @Override
    public CatchReward onCaught(Player player, FishCollection collection, Random random, boolean castBonus) {
        boolean isNew = collection.record(this);
        int quantity = castBonus ? 2 : 1;
        player.getInventory().add(new WormBait(), quantity);
        return new CatchReward(this, 0, isNew, "You found " + quantity + "x Wormfish bait!");
    }
}
