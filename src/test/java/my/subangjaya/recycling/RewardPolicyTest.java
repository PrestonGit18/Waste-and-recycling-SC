package my.subangjaya.recycling;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RewardPolicyTest {
    private final RewardPolicy standard = new MaterialRewards();

    @ParameterizedTest
    @CsvSource({"PAPER,2,4", "PLASTIC,2,6", "METAL,2,10", "BULKY,2,0"})
    void pointsFor_pilotMaterials_appliesRate(Material material, BigDecimal kg, long expected) {
        assertEquals(expected, standard.pointsFor(material, kg));
    }

    @Test
    void pointsFor_fractionalAward_roundsDown() {
        assertEquals(3, standard.pointsFor(Material.PLASTIC, new BigDecimal("1.25")));
    }

    @Test
    void pointsFor_campaign_doublesWholeAward() {
        var campaign = new CampaignRewards(standard, 2);
        assertEquals(6, campaign.pointsFor(Material.PLASTIC, new BigDecimal("1.25")));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void constructor_invalidMultiplier_rejectsCampaign(int multiplier) {
        assertThrows(IllegalArgumentException.class, () -> new CampaignRewards(standard, multiplier));
    }
}
