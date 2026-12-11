package fishing.model.fish;

import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.bait.WormBait;
import fishing.model.behavior.BehaviorSet;
import fishing.model.behavior.FishBehavior;

import java.util.ArrayList;
import java.util.Random;

/**
 * A Rare fish that only bites during the Day. Catching it gives the player a Wormfish bait
 * instead of points (2 baits with the cast bonus). It still counts for the collection.
 */
public class Wormfish extends Fish {
    /**
     * Creates the fish.
     */
    public Wormfish() {
        super("Wormfish", Rarity.RARE, "15.png", TimeOfDay.DAY,
                "Will only catch Rare and SR Fish. (Gained Wormfish Bait)");
    }

    @Override
    public ArrayList<FishBehavior> createBehaviors(Random random) {
        return BehaviorSet.BOB_AND_HIDE.createBehaviors(random);
    }

    /**
     * Gives the player Wormfish bait instead of points.
     */
    @Override
    public int onCaught(Player player, int discoveredFish, boolean castBonus) {
        player.getInventory().addBait(new WormBait(), getBaitAmount(castBonus));
        return 0;
    }

    @Override
    public String getCatchMessage(int points, boolean castBonus) {
        return "You got " + getBaitAmount(castBonus) + "x Wormfish bait!";
    }

    private int getBaitAmount(boolean castBonus) {
        if (castBonus) {
            return 2;
        }
        return 1;
    }
}
