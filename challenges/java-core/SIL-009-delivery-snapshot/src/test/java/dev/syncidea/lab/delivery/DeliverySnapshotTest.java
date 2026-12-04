package dev.syncidea.lab.delivery;

import static dev.syncidea.lab.delivery.DeliverySnapshot.Status.CANCELLED;
import static dev.syncidea.lab.delivery.DeliverySnapshot.Status.CREATED;
import static dev.syncidea.lab.delivery.DeliverySnapshot.Status.DELIVERED;
import static dev.syncidea.lab.delivery.DeliverySnapshot.Status.IN_TRANSIT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.syncidea.lab.delivery.DeliverySnapshot.DeliveryEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DeliverySnapshotTest {
    @Test
    void restoresLatestStatusFromOutOfOrderEvents() {
        assertEquals(Map.of("a", DELIVERED, "b", IN_TRANSIT), DeliverySnapshot.rebuild(List.of(
                new DeliveryEvent("a", Long.MAX_VALUE, DELIVERED),
                new DeliveryEvent("a", 1, CREATED),
                new DeliveryEvent("b", 1, IN_TRANSIT))));
    }

    @Test
    void acceptsRepeatedEventsAndKeepsSourceUntouched() {
        DeliveryEvent repeat = new DeliveryEvent("a", 3, IN_TRANSIT);
        List<DeliveryEvent> source = new ArrayList<>(List.of(repeat, new DeliveryEvent("a", 1, CREATED), repeat));
        List<DeliveryEvent> before = List.copyOf(source);

        assertEquals(Map.of("a", IN_TRANSIT), DeliverySnapshot.rebuild(source));
        assertEquals(before, source);
    }

    @Test
    void detectsConflictEvenOnAnOlderRevision() {
        assertThrows(IllegalArgumentException.class, () -> DeliverySnapshot.rebuild(List.of(
                new DeliveryEvent("a", 1, CREATED),
                new DeliveryEvent("a", 4, DELIVERED),
                new DeliveryEvent("a", 1, CANCELLED))));
    }

    @Test
    void treatsIdsAsCaseSensitiveAndRevisionsAsLocal() {
        assertEquals(Map.of("a", CREATED, "A", CANCELLED), DeliverySnapshot.rebuild(List.of(
                new DeliveryEvent("a", 1, CREATED), new DeliveryEvent("A", 1, CANCELLED))));
    }

    @Test
    void returnsEmptySnapshotForEmptyInput() {
        assertEquals(Map.of(), DeliverySnapshot.rebuild(List.of()));
    }

    @Test
    void rejectsBlankIdsAndNonPositiveRevisions() {
        assertThrows(IllegalArgumentException.class, () -> DeliverySnapshot.rebuild(
                List.of(new DeliveryEvent(" ", 1, CREATED))));
        assertThrows(IllegalArgumentException.class, () -> DeliverySnapshot.rebuild(
                List.of(new DeliveryEvent("a", 0, CREATED))));
        assertThrows(IllegalArgumentException.class, () -> DeliverySnapshot.rebuild(
                List.of(new DeliveryEvent("a", -1, CREATED))));
    }

    @Test
    void rejectsNullListEventOrFields() {
        assertThrows(NullPointerException.class, () -> DeliverySnapshot.rebuild(null));
        assertThrows(NullPointerException.class, () -> DeliverySnapshot.rebuild(Collections.singletonList(null)));
        assertThrows(NullPointerException.class, () -> DeliverySnapshot.rebuild(
                List.of(new DeliveryEvent(null, 1, CREATED))));
        assertThrows(NullPointerException.class, () -> DeliverySnapshot.rebuild(
                List.of(new DeliveryEvent("a", 1, null))));
    }
}
