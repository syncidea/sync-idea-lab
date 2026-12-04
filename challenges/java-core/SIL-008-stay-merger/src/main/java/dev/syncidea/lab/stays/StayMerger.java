package dev.syncidea.lab.stays;

import java.time.LocalDate;
import java.util.List;

public final class StayMerger {
    private StayMerger() {
    }

    public record Stay(LocalDate checkIn, LocalDate checkOut) {
    }

    public static List<Stay> merge(List<Stay> stays) {
        throw new UnsupportedOperationException("Implement SIL-008");
    }
}
