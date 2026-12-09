package fishing.model.bait;

import fishing.model.Rarity;

import java.util.Map;

/**
 * Gained only by catching a Wormfish. Catches Rare and SR fish.
 */
public class WormBait extends Bait {

    /** Creates a worm bait. */
    public WormBait() {
        super("Wormfish", Map.of(
                Rarity.RARE, 0.80,
                Rarity.SUPER_RARE, 0.20));
    }

    @Override
    public boolean isUnlimited() {
        return false;
    }
}
