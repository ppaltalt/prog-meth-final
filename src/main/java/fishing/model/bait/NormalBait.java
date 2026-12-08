package fishing.model.bait;

import fishing.model.Rarity;

/**
 * Free, unlimited bait. Catches Common and Rare fish.
 */
public class NormalBait extends Bait {

    /** Creates a normal bait. */
    public NormalBait() {
        super("Normal Bait", Rarity.COMMON, Rarity.RARE);
    }

    @Override
    public boolean isUnlimited() {
        return true;
    }
}
