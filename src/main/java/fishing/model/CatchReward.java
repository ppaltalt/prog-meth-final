package fishing.model;

import fishing.model.fish.Fish;

/**
 * What the player got from landing a fish. The catch card shows this.
 *
 * @param fish the fish that was landed
 * @param points points earned; 0 for special catches
 * @param newSpecies true if this species was not in the collection before
 * @param message the line shown on the catch card
 */
public record CatchReward(Fish fish, int points, boolean newSpecies, String message) {
}
