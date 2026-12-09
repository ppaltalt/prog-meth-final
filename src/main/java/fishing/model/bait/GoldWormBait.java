package fishing.model.bait;

import fishing.model.Rarity;

import java.util.Map;

/**
 * Gained only by catching a Gold Wormfish. Catches Rare, SR and SSR fish.
 */
public class GoldWormBait extends Bait {

    /** Creates a gold worm bait. */
    public GoldWormBait() {
        super("Gold Wormfish", Map.of(
                Rarity.RARE, 0.60,
                Rarity.SUPER_RARE, 0.30,
                Rarity.SSR, 0.10));
    }

    @Override
    public boolean isUnlimited() {
        return false;
    }
}
