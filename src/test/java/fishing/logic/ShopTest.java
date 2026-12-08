package fishing.logic;

import fishing.model.NotEnoughPointsException;
import fishing.model.Player;
import fishing.model.Purchasable;
import fishing.model.bait.RareBait;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopTest {

    @Test
    void buyingTakesPointsAndGivesTheItem() throws NotEnoughPointsException {
        Player player = new Player(250);
        Shop.createDefault().buy(player, new RareBait(), 2);
        assertEquals(50, player.getPoints());
        assertEquals(2, player.getInventory().getCount(new RareBait()));
    }

    @Test
    void notEnoughPointsChangesNothing() {
        Player player = new Player(50);
        assertThrows(NotEnoughPointsException.class, () -> Shop.createDefault().buy(player, new RareBait(), 1));
        assertEquals(50, player.getPoints());
        assertEquals(0, player.getInventory().getCount(new RareBait()));
    }

    @Test
    void quantityMustBePositive() {
        Player player = new Player(500);
        assertThrows(IllegalArgumentException.class, () -> Shop.createDefault().buy(player, new RareBait(), 0));
    }

    @Test
    void itemsNotInStockCannotBeBought() {
        Player player = new Player(500);
        Shop emptyShop = new Shop(List.of());
        assertThrows(IllegalArgumentException.class, () -> emptyShop.buy(player, new RareBait(), 1));
    }

    @Test
    void shopSellsAnyPurchasable() throws NotEnoughPointsException {
        int[] delivered = {0};
        Purchasable hat = new Purchasable() {
            @Override
            public String getName() {
                return "Hat";
            }

            @Override
            public int getPrice() {
                return 30;
            }

            @Override
            public void deliverTo(Player player, int quantity) {
                delivered[0] += quantity;
            }
        };
        Player player = new Player(100);
        new Shop(List.of(hat)).buy(player, hat, 3);
        assertEquals(10, player.getPoints());
        assertEquals(3, delivered[0]);
    }
}
