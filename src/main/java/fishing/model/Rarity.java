package fishing.model;

/**
 * The four rarities of fish. Each rarity has its base points and its own numbers for
 * how hard the minigame is. Change these numbers to tune the difficulty.
 */
public enum Rarity {
    /** Most fish. Easy to catch. */
    COMMON("Common", 10, 0.5, 0.25, 1.0, 0.15),
    /** A bit faster than Common. */
    RARE("Rare", 50, 0.5, 0.25, 1.2, 0.15),
    /** Super Rare. Same speed as Rare but with harder behaviours. */
    SUPER_RARE("SR", 100, 0.5, 0.25, 1.2, 0.15),
    /** The rarest fish. Fastest and worth the most. */
    SSR("SSR", 1000, 0.5, 0.25, 1.4, 0.15);

    private String displayName;
    private int basePoints;
    private double hookWindow;
    private double barSize;
    private double speed;
    private double fillRate;

    Rarity(String displayName, int basePoints, double hookWindow, double barSize,
           double speed, double fillRate) {
        this.displayName = displayName;
        this.basePoints = basePoints;
        this.hookWindow = hookWindow;
        this.barSize = barSize;
        this.speed = speed;
        this.fillRate = fillRate;
    }

    /**
     * Gets the name shown on screen, like "SR".
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Gets the points a fish of this rarity gives before the discovery bonus.
     *
     * @return the base points
     */
    public int getBasePoints() {
        return basePoints;
    }

    /**
     * Gets how many seconds the player has to click after a fish takes the bait.
     *
     * @return the hook window in seconds
     */
    public double getHookWindow() {
        return hookWindow;
    }

    /**
     * Gets the size of the catch zone in the minigame (1.0 would be the whole track).
     *
     * @return the catch zone size
     */
    public double getBarSize() {
        return barSize;
    }

    /**
     * Gets how fast fish of this rarity move in the minigame (1.0 is normal speed).
     *
     * @return the speed multiplier
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Gets how much of the progress bar fills each second while the fish is in the catch zone.
     *
     * @return the fill rate
     */
    public double getFillRate() {
        return fillRate;
    }
}
