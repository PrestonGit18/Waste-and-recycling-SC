package my.subangjaya.recycling;

import java.util.Objects;
import java.util.UUID;

/** A booking and its optional, immutable proof of collection. */
record Pickup(UUID id, PickupRequest request, CollectionReceipt receipt) {
    Pickup {
        Objects.requireNonNull(id);
        Objects.requireNonNull(request);
    }

    boolean pending() {
        return receipt == null;
    }
}
