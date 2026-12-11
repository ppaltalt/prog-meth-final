package fishing.model;

import fishing.model.bait.NormalBait;
import fishing.model.bait.BlueBait;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest {
    @Test
    void startsWithPointsAndNormalBait() {
        Player player = new Player(50);
        assertEquals(50, player.getPoints());
        assertTrue(player.getEquippedBait() instanceof NormalBait);
    }

    @Test
    void cantStartWithNegativePoints() {
        assertThrows(IllegalArgumentException.class, () -> new Player(-1));
    }

    @Test
    void addAndSpendPoints() throws NotEnoughPointsException {
        Player player = new Player(0);
        player.addPoints(120);
        player.spendPoints(100);
        assertEquals(20, player.getPoints());
    }

    @Test
    void spendingTooMuchThrowsAndKeepsPoints() {
        Player player = new Player(40);
        assertThrows(NotEnoughPointsException.class, () -> player.spendPoints(100));
        assertEquals(40, player.getPoints());
    }

    @Test
    void negativeAmountsNotAllowed() {
        Player player = new Player(10);
        assertThrows(IllegalArgumentException.class, () -> player.addPoints(-5));
        assertThrows(IllegalArgumentException.class, () -> player.spendPoints(-5));
    }

    @Test
    void cantEquipBaitYouDontHave() {
        Player player = new Player(0);
        assertThrows(IllegalStateException.class, () -> player.equipBait(new BlueBait()));
    }

    @Test
    void usingLastBaitGoesBackToNormalBait() {
        Player player = new Player(0);
        player.getInventory().addBait(new BlueBait(), 2);
        player.equipBait(new BlueBait());

        player.useEquippedBait();
        assertEquals(1, player.getInventory().getCount(new BlueBait()));
        assertTrue(player.getEquippedBait() instanceof BlueBait);

        player.useEquippedBait();
        assertEquals(0, player.getInventory().getCount(new BlueBait()));
        assertTrue(player.getEquippedBait() instanceof NormalBait);
    }

    @Test
    void normalBaitNeverRunsOut() {
        Player player = new Player(0);
        player.useEquippedBait();
        assertTrue(player.getEquippedBait() instanceof NormalBait);
    }
}
