package fishing.ui;

import fishing.model.Rarity;
import fishing.model.TimeOfDay;

import java.awt.Color;
import java.awt.Font;

/**
 * Colours and fonts shared by every screen.
 */
public final class Palette {

    /** Main text colour. */
    public static final Color TEXT = new Color(250, 250, 250);
    /** Dark see-through panel behind text. */
    public static final Color PANEL = new Color(15, 25, 45, 200);
    /** Line bar while the fish is inside it. */
    public static final Color BAR_ON_FISH = new Color(90, 220, 120, 180);
    /** Line bar while the fish is outside it. */
    public static final Color BAR_OFF_FISH = new Color(240, 170, 60, 180);
    /** Thick outlines of the hand-drawn style on the lake screen. */
    public static final Color INK = new Color(28, 28, 34);
    /** Paper-white fill of the lake screen's boxes. */
    public static final Color PAPER = new Color(255, 253, 245);
    /** Highlight ring around the chosen bait. */
    public static final Color SELECTED = new Color(255, 200, 40);
    /** Green zone of the fishing bar. */
    public static final Color ZONE = new Color(110, 230, 80);
    /** Big counters such as points and the timer. */
    public static final Font COUNTER_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 34);
    /** Big titles. */
    public static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 40);
    /** Headings and buttons. */
    public static final Font HEADING_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    /** Normal text. */
    public static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
    /** Small notes. */
    public static final Font SMALL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    private Palette() {
    }

    /**
     * @param rarity a rarity
     * @return its colour, used for borders, labels and placeholder fish
     */
    public static Color rarityColor(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> new Color(190, 190, 190);
            case RARE -> new Color(80, 160, 255);
            case SUPER_RARE -> new Color(190, 110, 255);
            case SSR -> new Color(255, 200, 40);
        };
    }

    /**
     * @param time a time of day
     * @return the sky colour for it
     */
    public static Color skyColor(TimeOfDay time) {
        return switch (time) {
            case DAWN -> new Color(250, 175, 150);
            case DAY -> new Color(120, 195, 240);
            case DUSK -> new Color(235, 120, 90);
            case NIGHT -> new Color(18, 22, 55);
        };
    }

    /**
     * @param time a time of day
     * @return the water colour for it
     */
    public static Color waterColor(TimeOfDay time) {
        return switch (time) {
            case DAWN -> new Color(70, 110, 150);
            case DAY -> new Color(35, 115, 175);
            case DUSK -> new Color(60, 75, 125);
            case NIGHT -> new Color(10, 20, 50);
        };
    }
}
