package fishing.logic;

/**
 * The steps of one cast, in the order they happen.
 */
public enum FishingPhase {
    /** Waiting for the player to hold the left mouse button. */
    READY,
    /** The mouse button is held and the power meter is moving. */
    CHARGING,
    /** The bobber is in the water, waiting for a fish to take the bait. */
    WAITING,
    /** A fish took the bait. The player has a small window to click. */
    BITE,
    /** The player clicked in time and the minigame is running. */
    FIGHTING,
    /** Got the fish, showing the catch card. */
    CAUGHT,
    /** The fish swam away. */
    LOST
}
