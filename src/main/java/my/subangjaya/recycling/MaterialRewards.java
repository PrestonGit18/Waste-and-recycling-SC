package my.subangjaya.recycling;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/** Applies the pilot's illustrative per-kilogram rates to each pickup. */
final class MaterialRewards implements RewardPolicy {
    private static final long PAPER_RATE = 2;
    private static final long PLASTIC_RATE = 3;
    private static final long METAL_RATE = 5;
    private static final long NO_REWARD = 0;
    private static final int WHOLE_POINT_SCALE = 0;
    private static final Map<Material, Long> RATES = Map.of(
            Material.PAPER, PAPER_RATE, Material.PLASTIC, PLASTIC_RATE,
            Material.METAL, METAL_RATE, Material.BULKY, NO_REWARD);

    /** Multiplies the verified weight by its material rate and discards fractional points. */
    @Override
    public long pointsFor(Material material, BigDecimal kilograms) {
        var points = kilograms.multiply(BigDecimal.valueOf(RATES.get(material)));
        return points.setScale(WHOLE_POINT_SCALE, RoundingMode.DOWN).longValueExact();
    }
}
