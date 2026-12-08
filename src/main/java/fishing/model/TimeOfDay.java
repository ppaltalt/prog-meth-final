package fishing.model;

import java.time.LocalTime;

/**
 * The four parts of the day. The game reads the computer's clock and maps it to one of these.
 * Each fish only bites at some of them.
 */
public enum TimeOfDay {
    /** 05:00 to 07:59. */
    DAWN("Dawn"),
    /** 08:00 to 16:59. */
    DAY("Day"),
    /** 17:00 to 19:59. */
    DUSK("Dusk"),
    /** 20:00 to 04:59. */
    NIGHT("Night");

    private final String displayName;

    TimeOfDay(String displayName) {
        this.displayName = displayName;
    }

    /** @return the name shown to the player */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Maps a clock time to a time of day.
     *
     * @param time the clock time
     * @return the matching time of day
     */
    public static TimeOfDay from(LocalTime time) {
        int hour = time.getHour();
        if (hour >= 5 && hour < 8) {
            return DAWN;
        }
        if (hour >= 8 && hour < 17) {
            return DAY;
        }
        if (hour >= 17 && hour < 20) {
            return DUSK;
        }
        return NIGHT;
    }
}
