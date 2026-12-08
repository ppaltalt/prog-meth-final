package fishing.ui;

import fishing.model.fish.Fish;
import fishing.util.ImageLoader;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;

/**
 * Draws a fish: its picture from resources/images/fish when there is one, otherwise a simple
 * fish shape in its rarity colour.
 */
public final class FishArt {

    private static final Color SILHOUETTE = new Color(20, 20, 30, 200);

    private FishArt() {
    }

    /**
     * Draws a fish centred on a point.
     *
     * @param g2 where to draw
     * @param images loads the fish's picture
     * @param fish the fish
     * @param centerX centre x
     * @param centerY centre y
     * @param width width of the drawing
     * @param height height of the drawing
     * @param hidden true to draw a dark shape, for fish not yet caught
     */
    public static void draw(Graphics2D g2, ImageLoader images, Fish fish, int centerX, int centerY,
                            int width, int height, boolean hidden) {
        int left = centerX - width / 2;
        int top = centerY - height / 2;
        BufferedImage image = images.get("fish/" + fish.getImageFile());
        if (image != null && !hidden) {
            g2.drawImage(image, left, top, width, height, null);
            return;
        }
        Color body = hidden ? SILHOUETTE : Palette.rarityColor(fish.getRarity());
        int bodyWidth = width * 3 / 4;
        g2.setColor(body);
        g2.fillOval(left, top, bodyWidth, height);
        Polygon tail = new Polygon();
        tail.addPoint(left + bodyWidth - width / 10, centerY);
        tail.addPoint(left + width, top);
        tail.addPoint(left + width, top + height);
        g2.fillPolygon(tail);
        if (!hidden) {
            g2.setColor(Color.BLACK);
            int eye = Math.max(3, height / 6);
            g2.fillOval(left + width / 8, centerY - eye, eye, eye);
        }
    }
}
