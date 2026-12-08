package fishing.logic;

/**
 * How a line-balance fight stands.
 */
public enum MinigameResult {
    /** Still fighting. */
    IN_PROGRESS,
    /** The catch meter filled: the fish is landed. */
    CAUGHT,
    /** The catch meter emptied: the fish got away. */
    ESCAPED
}
