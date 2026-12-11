package fishing.model;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeOfDayTest {
    @Test
    void dayIsSixToNoon() {
        assertEquals(TimeOfDay.DAY, TimeOfDay.fromTime(LocalTime.of(6, 0)));
        assertEquals(TimeOfDay.DAY, TimeOfDay.fromTime(LocalTime.of(11, 59)));
    }

    @Test
    void afternoonIsNoonToSix() {
        assertEquals(TimeOfDay.AFTERNOON, TimeOfDay.fromTime(LocalTime.of(12, 0)));
        assertEquals(TimeOfDay.AFTERNOON, TimeOfDay.fromTime(LocalTime.of(17, 59)));
    }

    @Test
    void nightIsSixPmToSixAm() {
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.fromTime(LocalTime.of(18, 0)));
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.fromTime(LocalTime.of(0, 0)));
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.fromTime(LocalTime.of(5, 59)));
    }
}
