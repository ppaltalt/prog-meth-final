package fishing.model.bait;

import fishing.model.Rarity;

import java.util.Map;

/**
 * Free, unlimited bait. Mostly catches Common fish, sometimes Rare, and very rarely SR.
 */
public class NormalBait extends Bait {

    /** Creates a normal bait. */
    public NormalBait() {
        super("Normal Bait", Map.of(
                Rarity.COMMON, 0.66,
                Rarity.RARE, 0.33,
                Rarity.SUPER_RARE, 0.01));
    }

    @Override
    public boolean isUnlimited() {
        return true;
    }
}
