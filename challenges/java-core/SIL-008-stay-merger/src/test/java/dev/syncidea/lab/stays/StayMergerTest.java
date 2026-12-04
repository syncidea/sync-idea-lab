package dev.syncidea.lab.stays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.syncidea.lab.stays.StayMerger.Stay;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class StayMergerTest {
    @Test
    void mergesAnUnsortedChainOfTouchingAndOverlappingStays() {
        assertEquals(List.of(stay(1, 9), stay(11, 13)),
                StayMerger.merge(List.of(stay(6, 9), stay(11, 13), stay(1, 3), stay(3, 7))));
    }

    @Test
    void keepsFarthestCheckoutAcrossNestedAndRepeatedStays() {
        assertEquals(List.of(stay(1, 9)),
                StayMerger.merge(List.of(stay(1, 3), stay(1, 9), stay(1, 9), stay(3, 4))));
    }

    @Test
    void sortsDisjointResultsWithoutMutatingSource() {
        List<Stay> input = new ArrayList<>(List.of(stay(10, 13), stay(2, 4)));
        List<Stay> before = List.copyOf(input);

        assertEquals(List.of(stay(2, 4), stay(10, 13)), StayMerger.merge(input));
        assertEquals(before, input);
    }

    @Test
    void handlesEmptyInputAndOneStay() {
        assertEquals(List.of(), StayMerger.merge(List.of()));
        assertEquals(List.of(stay(3, 6)), StayMerger.merge(List.of(stay(3, 6))));
    }

    @Test
    void rejectsZeroLengthOrReversedStays() {
        assertThrows(IllegalArgumentException.class, () -> StayMerger.merge(List.of(stay(4, 4))));
        assertThrows(IllegalArgumentException.class, () -> StayMerger.merge(List.of(stay(5, 4))));
    }

    @Test
    void rejectsNullListElementOrDate() {
        assertThrows(NullPointerException.class, () -> StayMerger.merge(null));
        assertThrows(NullPointerException.class, () -> StayMerger.merge(Collections.singletonList(null)));
        assertThrows(NullPointerException.class, () -> StayMerger.merge(List.of(new Stay(null, date(3)))));
        assertThrows(NullPointerException.class, () -> StayMerger.merge(List.of(new Stay(date(3), null))));
    }

    private static Stay stay(int in, int out) {
        return new Stay(date(in), date(out));
    }

    private static LocalDate date(int day) {
        return LocalDate.of(2026, 12, day);
    }
}
