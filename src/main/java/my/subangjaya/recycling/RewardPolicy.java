package my.subangjaya.recycling;

import java.math.BigDecimal;

/** Calculates whole points for a collector's verified weight. */
@FunctionalInterface
interface RewardPolicy {
    /** Returns the points earned by one completed pickup. */
    long pointsFor(Material material, BigDecimal kilograms);
}
