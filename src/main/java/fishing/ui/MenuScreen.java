package fishing.ui;

import fishing.logic.FixedGameClock;
import fishing.logic.GameState;
import fishing.logic.SystemGameClock;
import fishing.model.TimeOfDay;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import javax.swing.JPanel;

/**
 * The title screen: go fishing, open the shop or the collection, and pick the clock mode.
 */
public class MenuScreen extends GameScreen {

    private static final String[] CLOCK_OPTIONS = {
        "Real clock", "Demo: Dawn", "Demo: Day", "Demo: Dusk", "Demo: Night"
    };

    private final JLabel statsLabel;
    private final JComboBox<String> clockBox = new JComboBox<>(CLOCK_OPTIONS);

    /**
     * @param window the game window
     */
    public MenuScreen(GameWindow window) {
        super(window);
        setLayout(new GridBagLayout());

        RoundedPanel column = new RoundedPanel(null);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        JLabel title = createLabel("Untitled Fishing Game", Palette.TITLE_FONT);
        statsLabel = createLabel("", Palette.BODY_FONT);
        clockBox.setFocusable(false);
        clockBox.addActionListener(event -> onClockChosen());
        JPanel clockRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        clockRow.setOpaque(false);
        clockRow.add(createLabel("Time:", Palette.BODY_FONT));
        clockRow.add(clockBox);

        addCentered(column, title, 12);
        addCentered(column, statsLabel, 28);
        addCentered(column, menuButton("Go Fishing", () -> window.showScreen(GameWindow.FISHING)), 10);
        addCentered(column, menuButton("Shop", () -> window.showScreen(GameWindow.SHOP)), 10);
        addCentered(column, menuButton("Collection", () -> window.showScreen(GameWindow.COLLECTION)), 20);
        addCentered(column, clockRow, 20);
        addCentered(column, menuButton("Quit", () -> System.exit(0)), 0);
        add(column);
    }

    private JButton menuButton(String text, Runnable action) {
        JButton button = createButton(text, action);
        button.setMaximumSize(new Dimension(260, 46));
        return button;
    }

    private static void addCentered(JComponent parent, JComponent child, int gapBelow) {
        child.setAlignmentX(Component.CENTER_ALIGNMENT);
        parent.add(child);
        parent.add(Box.createVerticalStrut(gapBelow));
    }

    private void onClockChosen() {
        int index = clockBox.getSelectedIndex();
        GameState state = window.getGameState();
        if (index == 0) {
            state.setClock(new SystemGameClock());
        } else {
            state.setClock(new FixedGameClock(TimeOfDay.values()[index - 1]));
        }
        refresh();
        repaint();
    }

    @Override
    protected void refresh() {
        GameState state = window.getGameState();
        statsLabel.setText("Points: " + state.getPlayer().getPoints()
                + "     Collection: " + state.getCollection().getSpeciesCaught()
                + " / " + state.getCatalog().getCollectibleCount()
                + "     Time: " + state.getClock().getTimeOfDay().getDisplayName());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        TimeOfDay time = window.getGameState().getClock().getTimeOfDay();
        int horizon = getHeight() * 55 / 100;
        g.setColor(Palette.skyColor(time));
        g.fillRect(0, 0, getWidth(), horizon);
        g.setColor(Palette.waterColor(time));
        g.fillRect(0, horizon, getWidth(), getHeight() - horizon);
    }
}
