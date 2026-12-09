package fishing.logic;

import fishing.model.NotEnoughPointsException;
import fishing.model.Player;
import fishing.model.Purchasable;
import fishing.model.bait.BlueBait;
import fishing.model.bait.MegaBait;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopTest {

    @Test
    void buyingBlueBaitIsFreeAndGivesTheItem() throws NotEnoughPointsException {
        Player player = new Player(250);
        Shop.createDefault().buy(player, new BlueBait(), 2);
        assertEquals(250, player.getPoints());
        assertEquals(2, player.getInventory().getCount(new BlueBait()));
    }

    @Test
    void megaBaitCostsFiveHundred() throws NotEnoughPointsException {
        Player player = new Player(600);
        Shop.createDefault().buy(player, new MegaBait(), 1);
        assertEquals(100, player.getPoints());
        assertEquals(1, player.getInventory().getCount(new MegaBait()));
    }

    @Test
    void notEnoughPointsChangesNothing() {
        Player player = new Player(50);
        assertThrows(NotEnoughPointsException.class, () -> Shop.createDefault().buy(player, new MegaBait(), 1));
        assertEquals(50, player.getPoints());
        assertEquals(0, player.getInventory().getCount(new MegaBait()));
    }

    @Test
    void quantityMustBePositive() {
        Player player = new Player(500);
        assertThrows(IllegalArgumentException.class, () -> Shop.createDefault().buy(player, new BlueBait(), 0));
    }

    @Test
    void itemsNotInStockCannotBeBought() {
        Player player = new Player(500);
        Shop emptyShop = new Shop(List.of());
        assertThrows(IllegalArgumentException.class, () -> emptyShop.buy(player, new BlueBait(), 1));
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
