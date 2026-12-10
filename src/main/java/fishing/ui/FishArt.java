package fishing.ui;

import fishing.model.Rarity;
import fishing.model.fish.Fish;
import fishing.util.ImageLoader;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Draws fish pictures. The actual fish look keeps its own shape: a square sprite stays square
 * and a wide sprite stays wide, instead of being stretched to fill the box.
 * <p>
 * The minigame only shows a generic picture for the fish's rarity, so the player cannot tell
 * which species is on the line before catching it.
 */
public final class FishArt {

    private static final Color SILHOUETTE = new Color(20, 20, 30, 200);

    private static final Map<BufferedImage, BufferedImage> SILHOUETTES = new HashMap<>();

    private FishArt() {
    }

    /** @return a dark copy of a picture with the same outline, for fish not yet caught */
    private static BufferedImage silhouette(BufferedImage image) {
        return SILHOUETTES.computeIfAbsent(image, source -> {
            BufferedImage dark = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = dark.createGraphics();
            g2.drawImage(source, 0, 0, null);
            g2.setComposite(AlphaComposite.SrcIn);
            g2.setColor(SILHOUETTE);
            g2.fillRect(0, 0, source.getWidth(), source.getHeight());
            g2.dispose();
            return dark;
        });
    }

    /**
     * Draws a fish centred on a point.
     *
     * @param g2 where to draw
     * @param images loads the fish's picture
     * @param fish the fish
     * @param centerX centre x
     * @param centerY centre y
     * @param width the widest the drawing may be
     * @param height the tallest the drawing may be
     * @param hidden true to draw a dark shape, for fish not yet caught
     */
    public static void draw(Graphics2D g2, ImageLoader images, Fish fish, int centerX, int centerY,
                            int width, int height, boolean hidden) {
        BufferedImage image = images.get("Fish/" + fish.getImageFile());
        if (image != null) {
            drawFit(g2, hidden ? silhouette(image) : image, centerX, centerY, width, height);
            return;
        }
        drawPlaceholder(g2, fish.getRarity(), centerX, centerY, width, height, hidden);
    }

    /**
     * Draws the generic picture for a rarity, used during the minigame so the sprite does not
     * reveal the species.
     *
     * @param g2 where to draw
     * @param images loads the rarity's picture
     * @param rarity the fish's rarity
     * @param centerX centre x
     * @param centerY centre y
     * @param size the width and height of the drawing
     * @param opacity how opaque to draw it, 0.0 to 1.0
     */
    public static void drawRarity(Graphics2D g2, ImageLoader images, Rarity rarity, int centerX, int centerY,
                                  int size, float opacity) {
        BufferedImage image = images.get(rarityImage(rarity));
        Graphics2D faded = (Graphics2D) g2.create();
        faded.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                Math.max(0f, Math.min(1f, opacity))));
        if (image != null) {
            drawFit(faded, image, centerX, centerY, size, size);
        } else {
            faded.setColor(Palette.rarityColor(rarity));
            faded.fillOval(centerX - size / 2, centerY - size / 2, size, size);
        }
        faded.dispose();
    }

    /** @return the resource path of the generic picture for a rarity */
    public static String rarityImage(Rarity rarity) {
        switch (rarity) {
            case COMMON: return "FishRarity/CommonFish.png";
            case RARE: return "FishRarity/RareFish.png";
            case SUPER_RARE: return "FishRarity/SRFish.png";
            case SSR: return "FishRarity/SSRFish.png";
        };
        return "FishRarity/CommonFish.png";
    }

    /** Draws an image as large as it can be inside the box without changing its shape. */
    private static void drawFit(Graphics2D g2, BufferedImage image, int centerX, int centerY,
                                int width, int height) {
        double scale = Math.min(width / (double) image.getWidth(), height / (double) image.getHeight());
        int drawWidth = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int drawHeight = Math.max(1, (int) Math.round(image.getHeight() * scale));
        g2.drawImage(image, centerX - drawWidth / 2, centerY - drawHeight / 2, drawWidth, drawHeight, null);
    }

    /** Draws a simple fish shape when the picture file is missing. */
    private static void drawPlaceholder(Graphics2D g2, Rarity rarity, int centerX, int centerY,
                                        int width, int height, boolean hidden) {
        int left = centerX - width / 2;
        int top = centerY - height / 2;
        Color body = hidden ? SILHOUETTE : Palette.rarityColor(rarity);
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
