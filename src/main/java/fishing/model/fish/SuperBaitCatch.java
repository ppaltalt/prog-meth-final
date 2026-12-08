package fishing.model.fish;

import fishing.model.CatchReward;
import fishing.model.FishCollection;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.bait.SuperBait;
import fishing.model.behavior.BobbingBehavior;
import fishing.model.behavior.FishBehavior;

import java.util.List;
import java.util.Random;

/**
 * Not a real fish: a "Super Bait" floating in the water. It bites like a Super Rare fish,
 * but landing it gives the player a SuperBait instead of points, and it doesn't count toward the collection.
 */
public class SuperBaitCatch extends Fish {

    /** Creates the catch. */
    public SuperBaitCatch() {
        super("Super Bait", Rarity.SUPER_RARE, "super_bait.png");
    }

    @Override
    public List<FishBehavior> createBehaviors(Random random) {
        return List.of(new BobbingBehavior(0.15, 2.5));
    }

    @Override
    public boolean isCollectible() {
        return false;
    }

    @Override
    public CatchReward onCaught(Player player, FishCollection collection, Random random) {
        player.getInventory().add(new SuperBait(), 1);
        return new CatchReward(this, 0, false, "You found a Super Bait!");
    }
}
