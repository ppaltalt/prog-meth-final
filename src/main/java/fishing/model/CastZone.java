package fishing.model;

/**
 * Where the cast lands, set by the power meter. Deeper water makes Super Rare and SSR fish
 * more likely and shortens the wait for a bite.
 */
public enum CastZone {
    /** Weak cast: Super Rare and SSR are half as likely. */
    SHALLOW("Shallow", 0.5, 1.0),
    /** Normal cast: no change. */
    OPEN_WATER("Open water", 1.0, 1.0),
    /** Near-perfect cast: Super Rare and SSR are 1.5 times as likely, and the wait is 30% shorter. */
    DEEP("Deep", 1.5, 0.7);

    /** Lowest meter power, 0.0 to 1.0, that reaches open water. */
    public static final double OPEN_WATER_MIN_POWER = 0.40;
    /** Lowest meter power, 0.0 to 1.0, that reaches deep water. */
    public static final double DEEP_MIN_POWER = 0.90;

    private final String displayName;
    private final double highRarityMultiplier;
    private final double waitMultiplier;

    CastZone(String displayName, double highRarityMultiplier, double waitMultiplier) {
        this.displayName = displayName;
        this.highRarityMultiplier = highRarityMultiplier;
        this.waitMultiplier = waitMultiplier;
    }

    /**
     * Finds the zone a cast reaches.
     *
     * @param power where the power meter stopped, 0.0 to 1.0
     * @return the zone the bobber lands in
     */
    public static CastZone fromPower(double power) {
        if (power < OPEN_WATER_MIN_POWER) {
            return SHALLOW;
        }
        if (power < DEEP_MIN_POWER) {
            return OPEN_WATER;
        }
        return DEEP;
    }

    /**
     * @param rarity a rarity
     * @return how much this zone multiplies that rarity's weight
     */
    public double multiplierFor(Rarity rarity) {
        if (rarity == Rarity.SUPER_RARE || rarity == Rarity.SSR) {
            return highRarityMultiplier;
        }
        return 1.0;
    }

    /** @return how much this zone multiplies the wait for a bite */
    public double getWaitMultiplier() {
        return waitMultiplier;
    }

    /** @return the name shown to the player */
    public String getDisplayName() {
        return displayName;
    }
}
