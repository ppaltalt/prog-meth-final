package fishing.model;

/**
 * How rare a fish is. Each rarity carries the numbers that decide how many points a fish is
 * worth and how hard it is to land in the line-balance minigame.
 */
public enum Rarity {
    /** Most fish. Easy to land. */
    COMMON("Common", 10, 0.5, 0.25, 1.0, 0.15),
    /** A step up: moves faster and gives a shorter hook window. */
    RARE("Rare", 50, 0.5, 0.25, 1.2, 0.15),
    /** Moves faster again and gives a shorter hook window. */
    SUPER_RARE("SR", 100, 0.5, 0.25, 1.2, 0.15),
    /** The rarest fish. Hardest to hook and land, worth the most. */
    SSR("SSR", 1000, 0.5, 0.25, 1.4, 0.15);

    private final String displayName;
    private final int basePoints;
    private final double hookWindowSeconds;
    private final double barSize;
    private final double speedMultiplier;
    private final double fillPerSecond;

    Rarity(String displayName, int basePoints, double hookWindowSeconds, double barSize,
           double speedMultiplier, double fillPerSecond) {
        this.displayName = displayName;
        this.basePoints = basePoints;
        this.hookWindowSeconds = hookWindowSeconds;
        this.barSize = barSize;
        this.speedMultiplier = speedMultiplier;
        this.fillPerSecond = fillPerSecond;
    }

    /** @return the name shown to the player, such as "SR" */
    public String getDisplayName() {
        return displayName;
    }

    /** @return the points a fish of this rarity is worth before the discovery bonus */
    public int getBasePoints() {
        return basePoints;
    }

    /** @return seconds the player has to press SPACE after a bite */
    public double getHookWindowSeconds() {
        return hookWindowSeconds;
    }

    /** @return the line bar's height as a share of the minigame track, 0.0 to 1.0 */
    public double getBarSize() {
        return barSize;
    }

    /** @return how many times faster than normal this fish moves in the minigame */
    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    /** @return share of the catch meter that fills per second while the fish is in the bar */
    public double getFillPerSecond() {
        return fillPerSecond;
    }
}
