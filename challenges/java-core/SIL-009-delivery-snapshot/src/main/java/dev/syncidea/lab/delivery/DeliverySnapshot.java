package dev.syncidea.lab.delivery;

import java.util.List;
import java.util.Map;

public final class DeliverySnapshot {
    private DeliverySnapshot() {
    }

    public enum Status {
        CREATED, IN_TRANSIT, DELIVERED, CANCELLED
    }

    public record DeliveryEvent(String deliveryId, long revision, Status status) {
    }

    public static Map<String, Status> rebuild(List<DeliveryEvent> events) {
        throw new UnsupportedOperationException("Implement SIL-009");
    }
}
