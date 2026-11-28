package my.subangjaya.recycling;

import java.math.BigDecimal;

/** Applies a whole-number campaign multiplier to an existing reward policy. */
record CampaignRewards(RewardPolicy base, int multiplier) implements RewardPolicy {
    CampaignRewards {
        java.util.Objects.requireNonNull(base);
        if (multiplier < 1) {
            throw new IllegalArgumentException("The campaign multiplier must be positive.");
        }
    }

    /** Multiplies the base award for a single completed pickup. */
    @Override
    public long pointsFor(Material material, BigDecimal kilograms) {
        return Math.multiplyExact(base.pointsFor(material, kilograms), multiplier);
    }
}
