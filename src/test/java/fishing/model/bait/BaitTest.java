package fishing.model.bait;

import fishing.TestFish;
import fishing.model.Player;
import fishing.model.Rarity;
import fishing.model.fish.SuperBaitCatch;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaitTest {

    private final TestFish common = new TestFish("C", Rarity.COMMON);
    private final TestFish rare = new TestFish("R", Rarity.RARE);
    private final TestFish superRare = new TestFish("S", Rarity.SUPER_RARE);
    private final TestFish ssr = new TestFish("X", Rarity.SSR);

    @Test
    void normalBaitCatchesCommonAndRare() {
        Bait bait = new NormalBait();
        assertTrue(bait.canAttract(common));
        assertTrue(bait.canAttract(rare));
        assertFalse(bait.canAttract(superRare));
        assertFalse(bait.canAttract(ssr));
        assertTrue(bait.isUnlimited());
    }

    @Test
    void rareBaitAddsSuperRareAndCanHookSuperBait() {
        Bait bait = new RareBait();
        assertTrue(bait.canAttract(common));
        assertTrue(bait.canAttract(superRare));
        assertFalse(bait.canAttract(ssr));
        assertTrue(bait.canAttract(new SuperBaitCatch()));
        assertFalse(bait.isUnlimited());
    }

    @Test
    void superBaitSkipsCommonAndCatchesSsr() {
        Bait bait = new SuperBait();
        assertFalse(bait.canAttract(common));
        assertTrue(bait.canAttract(rare));
        assertTrue(bait.canAttract(ssr));
        assertFalse(bait.canAttract(new SuperBaitCatch()));
    }

    @Test
    void rareBaitIsSoldForOneHundredPoints() {
        RareBait bait = new RareBait();
        Player player = new Player(0);
        bait.deliverTo(player, 3);
        assertEquals(100, bait.getPrice());
        assertEquals(3, player.getInventory().getCount(new RareBait()));
    }

    @Test
    void baitIsEqualByKind() {
        assertEquals(new RareBait(), new RareBait());
        assertEquals(new RareBait().hashCode(), new RareBait().hashCode());
        assertNotEquals(new RareBait(), new SuperBait());
    }
}
