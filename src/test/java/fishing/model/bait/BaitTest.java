package fishing.model.bait;

import fishing.TestFish;
import fishing.model.Player;
import fishing.model.Rarity;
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
    void normalBaitUsesTheSixtySixThirtyThreeOneTable() {
        Bait bait = new NormalBait();
        assertEquals(0.66, bait.getChance(Rarity.COMMON), 1e-9);
        assertEquals(0.33, bait.getChance(Rarity.RARE), 1e-9);
        assertEquals(0.01, bait.getChance(Rarity.SUPER_RARE), 1e-9);
        assertEquals(0.0, bait.getChance(Rarity.SSR), 1e-9);
        assertTrue(bait.isUnlimited());
        assertTrue(bait.canAttract(common));
        assertTrue(bait.canAttract(rare));
        assertTrue(bait.canAttract(superRare));
        assertFalse(bait.canAttract(ssr));
    }

    @Test
    void blueBaitAlwaysCatchesRare() {
        Bait bait = new BlueBait();
        assertEquals(1.0, bait.getChance(Rarity.RARE), 1e-9);
        assertEquals(0.0, bait.getChance(Rarity.COMMON), 1e-9);
        assertFalse(bait.isUnlimited());
        assertTrue(bait.canAttract(rare));
        assertFalse(bait.canAttract(common));
    }

    @Test
    void megaBaitAlwaysCatchesSr() {
        Bait bait = new MegaBait();
        assertEquals(1.0, bait.getChance(Rarity.SUPER_RARE), 1e-9);
        assertTrue(bait.canAttract(superRare));
        assertFalse(bait.canAttract(rare));
    }

    @Test
    void wormBaitCatchesRareAndSr() {
        Bait bait = new WormBait();
        assertEquals(0.80, bait.getChance(Rarity.RARE), 1e-9);
        assertEquals(0.20, bait.getChance(Rarity.SUPER_RARE), 1e-9);
        assertEquals(0.0, bait.getChance(Rarity.SSR), 1e-9);
    }

    @Test
    void goldWormBaitCanCatchSsr() {
        Bait bait = new GoldWormBait();
        assertEquals(0.60, bait.getChance(Rarity.RARE), 1e-9);
        assertEquals(0.30, bait.getChance(Rarity.SUPER_RARE), 1e-9);
        assertEquals(0.10, bait.getChance(Rarity.SSR), 1e-9);
        assertTrue(bait.canAttract(ssr));
    }

    @Test
    void boughtBaitHasTheRightPriceAndGoesToTheInventory() {
        Player player = new Player(0);
        BlueBait blue = new BlueBait();
        MegaBait mega = new MegaBait();
        blue.deliverTo(player, 3);
        mega.deliverTo(player, 2);
        assertEquals(100, blue.getPrice());
        assertEquals(1000, mega.getPrice());
        assertEquals(3, player.getInventory().getCount(blue));
        assertEquals(2, player.getInventory().getCount(mega));
    }

    @Test
    void baitIsEqualByKind() {
        assertEquals(new BlueBait(), new BlueBait());
        assertEquals(new BlueBait().hashCode(), new BlueBait().hashCode());
        assertNotEquals(new BlueBait(), new MegaBait());
    }
}
