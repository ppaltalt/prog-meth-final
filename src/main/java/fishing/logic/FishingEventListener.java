package fishing.logic;

import fishing.model.CastZone;
import fishing.model.CatchReward;
import fishing.model.fish.Fish;

/**
 * Gets told when something happens during fishing, so the screen can play sounds and effects
 * without the game logic knowing about the screen. Every method does nothing by default:
 * override only the ones you need.
 */
public interface FishingEventListener {

    /**
     * The bobber was cast.
     *
     * @param zone where it landed
     */
    default void onCast(CastZone zone) {
    }

    /** A fake nibble twitched the bobber. */
    default void onNibble() {
    }

    /**
     * A real fish is biting.
     *
     * @param fish the fish
     */
    default void onBite(Fish fish) {
    }

    /**
     * The player hooked the fish and the fight starts.
     *
     * @param fish the fish
     */
    default void onHooked(Fish fish) {
    }

    /**
     * The fish was landed.
     *
     * @param reward what the player got
     */
    default void onCaught(CatchReward reward) {
    }

    /**
     * The fish got away.
     *
     * @param reason why, for the screen
     */
    default void onLost(String reason) {
    }
}
