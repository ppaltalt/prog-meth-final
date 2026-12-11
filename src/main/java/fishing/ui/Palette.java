package fishing.ui;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Colours and fonts used by all the screens, so they're all in one place.
 */
public class Palette {
    /**
     * Not used, Palette only has static colours and fonts.
     */
    public Palette() {
    }

    /** Normal text colour. */
    public static final Color TEXT = Color.WHITE;
    /** Dark colour for outlines and text on white boxes. */
    public static final Color INK = Color.rgb(28, 28, 34);
    /** Off-white colour for the boxes on the lake screen. */
    public static final Color PAPER = Color.rgb(255, 253, 245);
    /** Dark blue behind menus and cards. */
    public static final Color PANEL = Color.rgb(15, 25, 45);
    /** Green bar in the minigame. */
    public static final Color GREEN = Color.rgb(110, 230, 80);
    /** Bar colour when the fish is outside it. */
    public static final Color ORANGE = Color.rgb(245, 165, 50);
    /** Highlight colour. */
    public static final Color YELLOW = Color.rgb(255, 200, 40);

    /** Big titles. */
    public static final Font TITLE_FONT = Font.font("SansSerif", FontWeight.BOLD, 40);
    /** Big numbers like points and the timer. */
    public static final Font BIG_FONT = Font.font("SansSerif", FontWeight.BOLD, 32);
    /** Headings and buttons. */
    public static final Font HEADING_FONT = Font.font("SansSerif", FontWeight.BOLD, 20);
    /** Normal text. */
    public static final Font BODY_FONT = Font.font("SansSerif", FontWeight.NORMAL, 16);
    /** Small text. */
    public static final Font SMALL_FONT = Font.font("SansSerif", FontWeight.NORMAL, 13);

    /**
     * Gets the colour for a rarity.
     *
     * @param rarity the rarity
     * @return its colour
     */
    public static Color getRarityColor(Rarity rarity) {
        if (rarity == Rarity.COMMON) {
            return Color.rgb(190, 190, 190);
        } else if (rarity == Rarity.RARE) {
            return Color.rgb(80, 160, 255);
        } else if (rarity == Rarity.SUPER_RARE) {
            return Color.rgb(190, 110, 255);
        } else {
            return Color.rgb(255, 200, 40);
        }
    }

    /**
     * Gets the sky colour for a time period.
     *
     * @param time the time period
     * @return the sky colour
     */
    public static Color getSkyColor(TimeOfDay time) {
        if (time == TimeOfDay.DAY) {
            return Color.rgb(120, 195, 240);
        } else if (time == TimeOfDay.AFTERNOON) {
            return Color.rgb(240, 160, 100);
        } else {
            return Color.rgb(18, 22, 55);
        }
    }

    /**
     * Gets the water colour for a time period.
     *
     * @param time the time period
     * @return the water colour
     */
    public static Color getWaterColor(TimeOfDay time) {
        if (time == TimeOfDay.DAY) {
            return Color.rgb(35, 115, 175);
        } else if (time == TimeOfDay.AFTERNOON) {
            return Color.rgb(60, 85, 140);
        } else {
            return Color.rgb(10, 20, 50);
        }
    }
}
