package fishing.ui;

import fishing.logic.GameState;
import fishing.model.Inventory;
import fishing.model.NotEnoughPointsException;
import fishing.model.Purchasable;
import fishing.model.bait.Bait;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Map;

/**
 * The shop. Lists everything for sale and lets the player buy it with points.
 */
public class ShopScreen extends GameScreen {

    private final JLabel pointsLabel;
    private final JLabel inventoryLabel;
    private final JLabel messageLabel;

    /**
     * @param window the game window
     */
    public ShopScreen(GameWindow window) {
        super(window);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 48, 24, 48));
        setBackground(new Color(40, 55, 85));

        pointsLabel = createLabel("", Palette.HEADING_FONT);
        inventoryLabel = createLabel("", Palette.BODY_FONT);
        messageLabel = createLabel(" ", Palette.BODY_FONT);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(createLabel("Shop", Palette.TITLE_FONT), BorderLayout.WEST);
        header.add(pointsLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel items = new JPanel();
        items.setOpaque(false);
        items.setLayout(new BoxLayout(items, BoxLayout.Y_AXIS));
        for (Purchasable item : window.getGameState().getShop().getStock()) {
            items.add(buildItemRow(item));
            items.add(Box.createVerticalStrut(12));
        }
        inventoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        items.add(Box.createVerticalStrut(12));
        items.add(inventoryLabel);
        add(items, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(messageLabel, BorderLayout.CENTER);
        footer.add(createButton("Back", () -> window.showScreen(GameWindow.MENU)), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildItemRow(Purchasable item) {
        RoundedPanel row = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        JButton buy = createButton("Buy", () -> buy(item, (Integer) quantity.getValue()));
        row.add(createLabel(item.getName(), Palette.HEADING_FONT));
        row.add(createLabel(item.getPrice() + " points each", Palette.BODY_FONT));
        row.add(createLabel("Quantity:", Palette.BODY_FONT));
        row.add(quantity);
        row.add(buy);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return row;
    }

    private void buy(Purchasable item, int quantity) {
        GameState state = window.getGameState();
        try {
            state.getShop().buy(state.getPlayer(), item, quantity);
            messageLabel.setText("Bought " + quantity + " x " + item.getName() + ".");
            window.getSounds().play("buy");
        } catch (NotEnoughPointsException e) {
            messageLabel.setText(e.getMessage());
            window.getSounds().play("lost");
        }
        refresh();
    }

    @Override
    protected void refresh() {
        GameState state = window.getGameState();
        pointsLabel.setText("Points: " + state.getPlayer().getPoints());
        Inventory inventory = state.getPlayer().getInventory();
        StringBuilder text = new StringBuilder("<html><b>Your bait</b><br>Normal Bait: unlimited");
        for (Map.Entry<Bait, Integer> entry : inventory.getAllBait().entrySet()) {
            text.append("<br>").append(entry.getKey().getName()).append(": ").append(entry.getValue());
        }
        inventoryLabel.setText(text.append("</html>").toString());
    }

    @Override
    public void onExit() {
        messageLabel.setText(" ");
    }
}
