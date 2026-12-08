package fishing.model.bait;

import fishing.model.Rarity;
import fishing.model.fish.Fish;

/**
 * Earned by catching a "Super Bait". Catches Rare, Super Rare and SSR fish, never Common ones.
 */
public class SuperBait extends Bait {

    /** Creates a super bait. */
    public SuperBait() {
        super("Super Bait", Rarity.RARE, Rarity.SUPER_RARE, Rarity.SSR);
    }

    @Override
    public boolean isUnlimited() {
        return false;
    }

    /**
     * SuperBait only attracts real fish, so it can't be used to farm more SuperBait.
     */
    @Override
    public boolean canAttract(Fish fish) {
        return super.canAttract(fish) && fish.isCollectible();
    }
}
