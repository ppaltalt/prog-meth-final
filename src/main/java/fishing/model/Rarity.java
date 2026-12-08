package fishing.model;

/**
 * How rare a fish is. Each rarity carries the numbers that decide how often it bites
 * and how hard it is to land in the line-balance minigame.
 */
public enum Rarity {
    /** Most fish. Easy to hook and land. */
    COMMON("Common", 60, 1.00, 0.30, 1.0, 0.15, 5, 15),
    /** A step up: moves faster and gives a shorter hook window. */
    RARE("Rare", 28, 0.80, 0.25, 1.3, 0.12, 30, 60),
    /** Needs RareBait or SuperBait to bite. */
    SUPER_RARE("Super Rare", 10, 0.60, 0.20, 1.6, 0.09, 120, 250),
    /** The rarest fish. Only bites SuperBait. */
    SSR("SSR", 2, 0.45, 0.15, 2.0, 0.06, 500, 1000);

    private final String displayName;
    private final int baseWeight;
    private final double hookWindowSeconds;
    private final double barSize;
    private final double speedMultiplier;
    private final double fillPerSecond;
    private final int minPoints;
    private final int maxPoints;

    Rarity(String displayName, int baseWeight, double hookWindowSeconds, double barSize,
           double speedMultiplier, double fillPerSecond, int minPoints, int maxPoints) {
        this.displayName = displayName;
        this.baseWeight = baseWeight;
        this.hookWindowSeconds = hookWindowSeconds;
        this.barSize = barSize;
        this.speedMultiplier = speedMultiplier;
        this.fillPerSecond = fillPerSecond;
        this.minPoints = minPoints;
        this.maxPoints = maxPoints;
    }

    /** @return the name shown to the player, such as "Super Rare" */
    public String getDisplayName() {
        return displayName;
    }

    /** @return the weight used when picking which rarity bites; higher means more often */
    public int getBaseWeight() {
        return baseWeight;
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

    /** @return the fewest points a fish of this rarity can be worth */
    public int getMinPoints() {
        return minPoints;
    }

    /** @return the most points a fish of this rarity can be worth */
    public int getMaxPoints() {
        return maxPoints;
    }
}
