package fishing.logic;

import fishing.model.NotEnoughPointsException;
import fishing.model.Player;
import fishing.model.Purchasable;
import fishing.model.bait.BlueBait;
import fishing.model.bait.MegaBait;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopTest {
    @Test
    void sellsBlueBaitAndMegaBait() {
        Shop shop = new Shop();
        assertEquals(2, shop.getItems().size());
        assertTrue(shop.getItems().get(0) instanceof BlueBait);
        assertTrue(shop.getItems().get(1) instanceof MegaBait);
    }

    @Test
    void buyingTakesPointsAndGivesBait() throws NotEnoughPointsException {
        Shop shop = new Shop();
        Player player = new Player(1300);
        shop.buy(player, new BlueBait(), 3);
        assertEquals(1000, player.getPoints());
        shop.buy(player, new MegaBait(), 1);
        assertEquals(0, player.getPoints());
        assertEquals(3, player.getInventory().getCount(new BlueBait()));
        assertEquals(1, player.getInventory().getCount(new MegaBait()));
    }

    @Test
    void cantBuyWithoutEnoughPoints() {
        Shop shop = new Shop();
        Player player = new Player(999);
        Purchasable mega = new MegaBait();
        assertThrows(NotEnoughPointsException.class, () -> shop.buy(player, mega, 1));
        assertEquals(999, player.getPoints());
        assertEquals(0, player.getInventory().getCount(new MegaBait()));
    }

    @Test
    void amountMustBePositive() {
        Shop shop = new Shop();
        Player player = new Player(1000);
        assertThrows(IllegalArgumentException.class, () -> shop.buy(player, new BlueBait(), 0));
    }
}
