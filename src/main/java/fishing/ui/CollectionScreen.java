package fishing.ui;

import fishing.logic.GameState;
import fishing.model.FishCollection;
import fishing.model.TimeOfDay;
import fishing.model.fish.Fish;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.stream.Collectors;

/**
 * The collection: every species, with the ones not caught yet hidden as "???".
 */
public class CollectionScreen extends GameScreen {

    private static final int COLUMNS = 4;

    private final JLabel titleLabel;
    private final CardGrid grid = new CardGrid();

    /**
     * @param window the game window
     */
    public CollectionScreen(GameWindow window) {
        super(window);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        setBackground(new Color(30, 45, 75));

        titleLabel = createLabel("", Palette.TITLE_FONT);
        add(titleLabel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(createButton("Back", () -> window.showScreen(GameWindow.MENU)), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    @Override
    protected void refresh() {
        GameState state = window.getGameState();
        FishCollection collection = state.getCollection();
        int total = state.getCatalog().getCollectibleCount();
        String title = "Collection  " + collection.getSpeciesCaught() + " / " + total;
        if (state.isCollectionComplete()) {
            title += "  -  Complete!";
        }
        titleLabel.setText(title);

        grid.removeAll();
        for (Fish fish : state.getCatalog().getCollectibleFish()) {
            grid.add(buildCard(fish, collection));
        }
        grid.revalidate();
        grid.repaint();
    }

    private JPanel buildCard(Fish fish, FishCollection collection) {
        boolean caught = collection.hasCaught(fish);
        RoundedPanel card = new RoundedPanel(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        FishIcon icon = new FishIcon(window.getImages(), fish, !caught);
        JLabel name = createLabel(caught ? fish.getName() : "???", Palette.HEADING_FONT);
        JLabel rarity = createLabel(fish.getRarity().getDisplayName(), Palette.BODY_FONT);
        rarity.setForeground(Palette.rarityColor(fish.getRarity()));
        String times = fish.getActiveTimes().size() == TimeOfDay.values().length
                ? "All day"
                : fish.getActiveTimes().stream().map(TimeOfDay::getDisplayName).collect(Collectors.joining(", "));
        JLabel active = createLabel("Bites at: " + times, Palette.SMALL_FONT);
        JLabel count = createLabel(caught ? "Caught: " + collection.getCatchCount(fish) : "Not caught yet",
                Palette.SMALL_FONT);

        for (Component part : new Component[] {icon, name, rarity, active, count}) {
            ((javax.swing.JComponent) part).setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(part);
        }
        return card;
    }

    /** The grid of cards. It always fits the window's width and scrolls up and down. */
    private static final class CardGrid extends JPanel implements Scrollable {

        CardGrid() {
            super(new GridLayout(0, COLUMNS, 12, 12));
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return visible.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
