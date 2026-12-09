package fishing.model.behavior;

/**
 * One ghost copy of a fish drawn during the minigame.
 *
 * @param offset   how far from the real fish's position this clone sits, in track units
 * @param opacity  how opaque to draw the clone, 0.0 (invisible) to 1.0 (fully visible)
 */
public record GhostClone(double offset, double opacity) {
}
