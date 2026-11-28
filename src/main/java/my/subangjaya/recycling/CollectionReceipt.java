package my.subangjaya.recycling;

import java.math.BigDecimal;

/** Records the collector, time, measured weight and points actually awarded. */
record CollectionReceipt(String collector, long collectedAtMillis, BigDecimal kilograms, long points) {
    private static final BigDecimal MAX_PICKUP_KG = new BigDecimal("10000");

    CollectionReceipt {
        collector = PickupRequest.required(collector, "Collector ID");
        validateWeight(kilograms);
        if (points < 0) {
            throw new IllegalArgumentException("Awarded points cannot be negative.");
        }
    }

    static void validateWeight(BigDecimal kilograms) {
        if (kilograms == null || kilograms.signum() < 0 || kilograms.compareTo(MAX_PICKUP_KG) > 0) {
            throw new IllegalArgumentException("Weight must be between 0 and " + MAX_PICKUP_KG + " kg.");
        }
    }
}
