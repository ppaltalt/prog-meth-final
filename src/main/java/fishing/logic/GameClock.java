package fishing.logic;

import fishing.model.TimeOfDay;

/**
 * Tells the game what time of day it is. The real game reads the computer's clock;
 * tests and the demo mode use a fixed time instead.
 */
public interface GameClock {

    /** @return the current time of day */
    TimeOfDay getTimeOfDay();
}
