package fishing.model;

import java.time.LocalTime;

/**
 * The three parts of the day. The game reads the computer's clock and maps it to one of these.
 * Each fish only bites at some of them.
 */
public enum TimeOfDay {
    /** 06:00 to 11:59. */
    DAY("Day"),
    /** 12:00 to 17:59. */
    AFTERNOON("Afternoon"),
    /** 18:00 to 05:59. */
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
        if (hour >= 6 && hour < 12) {
            return DAY;
        }
        if (hour >= 12 && hour < 18) {
            return AFTERNOON;
        }
        return NIGHT;
    }
}
