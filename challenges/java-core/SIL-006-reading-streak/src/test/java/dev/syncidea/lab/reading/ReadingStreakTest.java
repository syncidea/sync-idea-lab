package dev.syncidea.lab.reading;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ReadingStreakTest {
    @Test
    void findsBestRunAcrossGaps() {
        assertEquals(3, ReadingStreak.longestStreak(new boolean[]{true, true, true, false, true, true}));
    }

    @Test
    void considersRunEndingOnLastDay() {
        assertEquals(3, ReadingStreak.longestStreak(new boolean[]{true, false, true, true, true}));
    }

    @Test
    void handlesAnUnbrokenRun() {
        assertEquals(4, ReadingStreak.longestStreak(new boolean[]{true, true, true, true}));
    }

    @Test
    void returnsZeroWhenNobodyRead() {
        assertEquals(0, ReadingStreak.longestStreak(new boolean[]{false, false}));
        assertEquals(0, ReadingStreak.longestStreak(new boolean[0]));
    }

    @Test
    void countsOneDayAndKeepsInputUnchanged() {
        boolean[] days = {false, true, false};
        boolean[] original = days.clone();

        assertEquals(1, ReadingStreak.longestStreak(days));
        assertArrayEquals(original, days);
    }

    @Test
    void rejectsMissingDays() {
        assertThrows(NullPointerException.class, () -> ReadingStreak.longestStreak(null));
    }
}
