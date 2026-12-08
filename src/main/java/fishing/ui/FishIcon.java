package fishing.ui;

import fishing.model.fish.Fish;
import fishing.util.ImageLoader;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A small component that shows one fish, used on the collection cards.
 */
public class FishIcon extends JComponent {

    private final ImageLoader images;
    private final Fish fish;
    private final boolean hidden;

    /**
     * @param images loads the fish's picture
     * @param fish the fish to show
     * @param hidden true to show a dark shape, for fish not yet caught
     */
    public FishIcon(ImageLoader images, Fish fish, boolean hidden) {
        this.images = images;
        this.fish = fish;
        this.hidden = hidden;
        setPreferredSize(new Dimension(90, 50));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        FishArt.draw(g2, images, fish, getWidth() / 2, getHeight() / 2, 80, 40, hidden);
        g2.dispose();
    }
}
