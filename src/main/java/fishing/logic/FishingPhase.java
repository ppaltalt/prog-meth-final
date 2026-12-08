package fishing.logic;

/**
 * The steps of one cast, in order.
 */
public enum FishingPhase {
    /** Waiting for the player to press SPACE. */
    READY,
    /** SPACE is held and the power meter is sweeping. */
    CHARGING,
    /** The bobber is in the water. Fake nibbles may happen. */
    WAITING,
    /** A fish is biting. The player must press SPACE before the hook window ends. */
    BITE,
    /** The line-balance fight is on. */
    FIGHTING,
    /** The fish was landed. The catch card is showing. */
    CAUGHT,
    /** The fish got away or stole the bait. */
    LOST
}
