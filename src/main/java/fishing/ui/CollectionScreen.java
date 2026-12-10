package fishing.ui;

import fishing.logic.GameState;
import fishing.model.FishCollection;
import fishing.model.Rarity;
import fishing.model.TimeOfDay;
import fishing.model.fish.Fish;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The log book: every species in one row, with uncaught fish hidden as "???".
 * It can be sorted by rarity or by the time of day the fish appears.
 */
public class CollectionScreen extends GameScreen {

    private static final String SORT_DEFAULT = "Default order";
    private static final String SORT_RARITY = "Rarity";
    private static final String SORT_TIME = "Time period";

    private final JLabel titleLabel;
    private final JPanel list = new JPanel();
    private final JComboBox<String> sortBox = new JComboBox<>(new String[] {
            SORT_DEFAULT, SORT_RARITY, SORT_TIME
    });

    /**
     * @param window the game window
     */
    public CollectionScreen(GameWindow window) {
        super(window);
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        setBackground(new Color(30, 45, 75));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        titleLabel = createLabel("", Palette.TITLE_FONT);
        header.add(titleLabel, BorderLayout.WEST);

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sortPanel.setOpaque(false);
        JLabel sortLabel = createLabel("Sort by:", Palette.BODY_FONT);
        sortBox.setFont(Palette.BODY_FONT);
        sortBox.setFocusable(false);
        sortBox.addActionListener(e -> refresh());
        sortPanel.add(sortLabel);
        sortPanel.add(sortBox);
        header.add(sortPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(createButton("Back", window::goBack), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    @Override
    protected void refresh() {
        GameState state = window.getGameState();
        FishCollection collection = state.getCollection();
        int total = state.getCatalog().getCollectibleCount();
        String title = "Log Book  " + collection.getSpeciesCaught() + " / " + total;
        if (state.isCollectionComplete()) {
            title += "  -  Complete!";
        }
        titleLabel.setText(title);

        List<Fish> fishList = new ArrayList<>(state.getCatalog().getCollectibleFish());
        fishList.sort(comparator());

        list.removeAll();
        for (Fish fish : fishList) {
            list.add(buildRow(fish, collection));
            list.add(Box.createVerticalStrut(10));
        }
        list.revalidate();
        list.repaint();
    }

    private Comparator<Fish> comparator() {
        String selected = (String) sortBox.getSelectedItem();
        if (SORT_RARITY.equals(selected)) {
            return Comparator.comparing((Fish f) -> rarityOrder(f.getRarity()))
                    .thenComparing(Fish::getName);
        }
        if (SORT_TIME.equals(selected)) {
            return Comparator.comparing((Fish f) -> timeOrder(f))
                    .thenComparing((Fish f) -> rarityOrder(f.getRarity()))
                    .thenComparing(Fish::getName);
        }
        return (a, b) -> 0; // keep catalog/default order
    }

    private static int rarityOrder(Rarity rarity) {
        switch (rarity) {
            case COMMON:
                return 0;
            case RARE:
                return 1;
            case SUPER_RARE:
                return 2;
            case SSR:
                return 3;
        };
        return 0;
    }

    /** Earliest active period, used for sorting: Day < Afternoon < Night. */
    private static int timeOrder(Fish fish) {
        if (fish.isActiveAt(TimeOfDay.DAY)) {
            return 0;
        }
        if (fish.isActiveAt(TimeOfDay.AFTERNOON)) {
            return 1;
        }
        return 2;
    }

    private JPanel buildRow(Fish fish, FishCollection collection) {
        boolean caught = collection.hasCaught(fish);
        RoundedPanel row = new RoundedPanel(new BorderLayout(16, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        FishIcon icon = new FishIcon(window.getImages(), fish, !caught);
        icon.setPreferredSize(new Dimension(96, 72));
        JPanel iconWrap = new JPanel(new BorderLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(icon, BorderLayout.CENTER);
        iconWrap.setPreferredSize(new Dimension(110, 80));
        row.add(iconWrap, BorderLayout.WEST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel name = createLabel(caught ? fish.getName() : "???", Palette.HEADING_FONT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel rarity = createLabel(fish.getRarity().getDisplayName() + "  |  " + timeText(fish),
                Palette.BODY_FONT);
        rarity.setForeground(Palette.rarityColor(fish.getRarity()));
        rarity.setAlignmentX(Component.LEFT_ALIGNMENT);

        String desc = caught ? fish.getDescription() : "??????????????????";
        JLabel description = createLabel("<html><div style='width:520px'>" + escapeHtml(desc) + "</div></html>",
                Palette.SMALL_FONT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        center.add(name);
        center.add(Box.createVerticalStrut(4));
        center.add(rarity);
        center.add(Box.createVerticalStrut(6));
        center.add(description);
        row.add(center, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        JLabel count = createLabel(caught ? "Caught: " + collection.getCatchCount(fish) : "Not caught",
                Palette.BODY_FONT);
        count.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel status = createLabel(caught ? "In collection" : "???", Palette.SMALL_FONT);
        status.setForeground(caught ? new Color(150, 255, 170) : new Color(200, 200, 200));
        status.setAlignmentX(Component.RIGHT_ALIGNMENT);
        right.add(Box.createVerticalGlue());
        right.add(count);
        right.add(Box.createVerticalStrut(6));
        right.add(status);
        right.add(Box.createVerticalGlue());
        right.setPreferredSize(new Dimension(130, 80));
        row.add(right, BorderLayout.EAST);

        return row;
    }

    private static String timeText(Fish fish) {
        if (fish.getActiveTimes().size() == TimeOfDay.values().length) {
            return "All day";
        }
        // Preserve display order
        List<String> parts = new ArrayList<>();
        for (TimeOfDay time : TimeOfDay.values()) {
            if (fish.isActiveAt(time)) {
                parts.add(time.getDisplayName());
            }
        }
        return String.join(", ", parts);
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
