package fishing.model.behavior;

import java.util.ArrayList;

/**
 * A behaviour that changes how the fish looks in the minigame, not only where it is.
 * The minigame asks every behaviour that implements this for the fish's opacity and
 * for any clones to draw.
 */
public interface FishAppearance {
    /**
     * Gets how see-through the real fish is.
     *
     * @return the opacity, 0.0 (invisible) to 1.0 (fully visible)
     */
    double getOpacity();

    /**
     * Gets the clones to draw next to the real fish.
     *
     * @return the clones, or an empty list if there are none
     */
    ArrayList<GhostClone> getGhostClones();
}
