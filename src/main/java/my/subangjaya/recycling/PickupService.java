package my.subangjaya.recycling;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

/** Coordinates bookings and completion while delegating storage and reward rules. */
final class PickupService {
    private final PickupStore store;
    private final RewardPolicy rewards;
    private final Clock clock;

    PickupService(PickupStore store, RewardPolicy rewards, Clock clock) {
        this.store = store;
        this.rewards = rewards;
        this.clock = clock;
    }

    UUID book(PickupRequest request) throws IOException {
        var pickup = new Pickup(UUID.randomUUID(), request, null);
        store.update(current -> {
            var updated = new ArrayList<>(current);
            updated.add(pickup);
            return updated;
        });
        return pickup.id();
    }

    List<Pickup> pickups() throws IOException {
        return List.copyOf(store.all());
    }

    long balance(String resident) throws IOException {
        String owner = PickupRequest.required(resident, "Resident ID");
        return pickups().stream()
                .filter(pickup -> pickup.request().resident().equals(owner))
                .map(Pickup::receipt).filter(Objects::nonNull)
                .mapToLong(CollectionReceipt::points).sum();
    }

    void complete(UUID id, String collector, BigDecimal kilograms) throws IOException {
        store.update(current -> {
            var pickup = current.stream().filter(item -> item.id().equals(id)).findFirst()
                    .orElseThrow(() -> new NoSuchElementException("Unknown pickup."));
            var updated = new ArrayList<>(current);
            updated.set(current.indexOf(pickup), collect(pickup, collector, kilograms));
            return updated;
        });
    }

    private Pickup collect(Pickup pickup, String collector, BigDecimal kilograms) {
        if (!pickup.pending()) {
            throw new IllegalStateException("This pickup is already complete.");
        }
        CollectionReceipt.validateWeight(kilograms);
        var material = pickup.request().material();
        if (material != Material.BULKY && kilograms.signum() == 0) {
            throw new IllegalArgumentException("Enter the measured recycling weight.");
        }
        long points = rewards.pointsFor(material, kilograms);
        var receipt = new CollectionReceipt(collector, clock.millis(), kilograms, points);
        return new Pickup(pickup.id(), pickup.request(), receipt);
    }
}
