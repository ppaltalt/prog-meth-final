package fishing.model.behavior;

import java.util.List;

/**
 * Extra visual state a behaviour can add to a fish, such as clones or blinking.
 * The minigame asks every behaviour that implements this interface for the fish's opacity and
 * for any ghost copies to draw.
 */
public interface FishAppearance {

    /**
     * @return how opaque the real fish is, 0.0 (invisible) to 1.0 (fully visible)
     */
    default double getOpacity() {
        return 1.0;
    }

    /**
     * @return ghost copies to draw, each with its own offset from the real fish and opacity;
     *         empty when there are none
     */
    default List<GhostClone> getGhostClones() {
        return List.of();
    }
}
