package fishing.model.fish;

import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.GoldWormBait;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Super Rare fish that only bites during the Day. Catching it gives the player a Gold Wormfish
 * bait instead of points (2 baits with the cast bonus). It still counts for the collection.
 */
public class GoldWormfish extends Fish {
    /**
     * Creates the fish.
     */
    public GoldWormfish() {
        super("Gold Wormfish", Rarity.SUPER_RARE, "22.png", TimeOfDay.DAY,
                "Has a chance of catching SSR Fish. (Gained Gold Wormfish Bait)");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.RESTLESS.createBehaviors(random);
    }

    /**
     * Gives the player Gold Wormfish bait instead of points.
     */
    @Override
    public int onCaught(Player player, int discoveredFish, boolean castBonus) {
        player.getInventory().addBait(new GoldWormBait(), getBaitAmount(castBonus));
        return 0;
    }

    @Override
    public String getCatchMessage(int points, boolean castBonus) {
        return "You got " + getBaitAmount(castBonus) + "x Gold Wormfish bait!";
    }

    private int getBaitAmount(boolean castBonus) {
        if (castBonus) {
            return 2;
        }
        return 1;
    }
}
