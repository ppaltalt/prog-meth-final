package fishing.model.bait;

import fishing.TestFish;
import fishing.model.Player;
import fishing.model.Rarity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaitTest {
    private static final double DELTA = 0.000001;

    private void checkChances(Bait bait, double common, double rare, double superRare, double ssr) {
        assertEquals(common, bait.getChance(Rarity.COMMON), DELTA);
        assertEquals(rare, bait.getChance(Rarity.RARE), DELTA);
        assertEquals(superRare, bait.getChance(Rarity.SUPER_RARE), DELTA);
        assertEquals(ssr, bait.getChance(Rarity.SSR), DELTA);
    }

    @Test
    void rarityTablesMatchTheReadme() {
        checkChances(new NormalBait(), 0.66, 0.33, 0.01, 0);
        checkChances(new BlueBait(), 0, 1, 0, 0);
        checkChances(new WormBait(), 0, 0.8, 0.2, 0);
        checkChances(new MegaBait(), 0, 0, 1, 0);
        checkChances(new GoldWormBait(), 0, 0.6, 0.3, 0.1);
    }

    @Test
    void onlyNormalBaitIsUnlimited() {
        assertTrue(new NormalBait().isUnlimited());
        assertFalse(new BlueBait().isUnlimited());
        assertFalse(new WormBait().isUnlimited());
        assertFalse(new MegaBait().isUnlimited());
        assertFalse(new GoldWormBait().isUnlimited());
    }

    @Test
    void canAttractFollowsTheTable() {
        TestFish common = new TestFish("C", Rarity.COMMON);
        TestFish ssr = new TestFish("S", Rarity.SSR);
        assertTrue(new NormalBait().canAttract(common));
        assertFalse(new NormalBait().canAttract(ssr));
        assertFalse(new BlueBait().canAttract(common));
        assertTrue(new GoldWormBait().canAttract(ssr));
    }

    @Test
    void shopPricesMatchTheReadme() {
        assertEquals(100, new BlueBait().getPrice());
        assertEquals(1000, new MegaBait().getPrice());
    }

    @Test
    void buyingGivesTheBait() {
        Player player = new Player(0);
        new BlueBait().giveTo(player, 3);
        new MegaBait().giveTo(player, 1);
        assertEquals(3, player.getInventory().getCount(new BlueBait()));
        assertEquals(1, player.getInventory().getCount(new MegaBait()));
    }

    @Test
    void chancesMustAddUpToOne() {
        assertThrows(IllegalArgumentException.class, () -> new BadBait(new double[] {0.5, 0.2, 0, 0}));
        assertThrows(IllegalArgumentException.class, () -> new BadBait(new double[] {1, 0}));
        assertThrows(IllegalArgumentException.class, () -> new BadBait(new double[] {-0.5, 1.5, 0, 0}));
    }

    private static class BadBait extends Bait {
        BadBait(double[] chances) {
            super("Bad", chances);
        }

        @Override
        public boolean isUnlimited() {
            return false;
        }
    }
}
