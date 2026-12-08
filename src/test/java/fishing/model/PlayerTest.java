package fishing.model;

import fishing.model.bait.NormalBait;
import fishing.model.bait.RareBait;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerTest {

    @Test
    void startsWithPointsAndNormalBait() {
        Player player = new Player(50);
        assertEquals(50, player.getPoints());
        assertEquals(new NormalBait(), player.getEquippedBait());
    }

    @Test
    void cannotStartWithNegativePoints() {
        assertThrows(IllegalArgumentException.class, () -> new Player(-1));
    }

    @Test
    void earnAndSpendChangePoints() throws NotEnoughPointsException {
        Player player = new Player(0);
        player.earn(120);
        player.spend(100);
        assertEquals(20, player.getPoints());
    }

    @Test
    void spendingTooMuchThrowsAndKeepsPoints() {
        Player player = new Player(40);
        NotEnoughPointsException e = assertThrows(NotEnoughPointsException.class, () -> player.spend(100));
        assertEquals(100, e.getNeeded());
        assertEquals(40, e.getAvailable());
        assertEquals(40, player.getPoints());
    }

    @Test
    void negativeAmountsAreRejected() {
        Player player = new Player(10);
        assertThrows(IllegalArgumentException.class, () -> player.earn(-5));
        assertThrows(IllegalArgumentException.class, () -> player.spend(-5));
    }

    @Test
    void cannotEquipBaitYouDoNotHave() {
        Player player = new Player(0);
        assertThrows(IllegalStateException.class, () -> player.equipBait(new RareBait()));
    }

    @Test
    void usingTheLastLimitedBaitSwitchesBackToNormalBait() {
        Player player = new Player(0);
        player.getInventory().add(new RareBait(), 2);
        player.equipBait(new RareBait());

        player.consumeEquippedBait();
        assertEquals(1, player.getInventory().getCount(new RareBait()));
        assertEquals(new RareBait(), player.getEquippedBait());

        player.consumeEquippedBait();
        assertEquals(0, player.getInventory().getCount(new RareBait()));
        assertEquals(new NormalBait(), player.getEquippedBait());
    }

    @Test
    void normalBaitIsNeverUsedUp() {
        Player player = new Player(0);
        player.consumeEquippedBait();
        assertEquals(new NormalBait(), player.getEquippedBait());
    }
}
