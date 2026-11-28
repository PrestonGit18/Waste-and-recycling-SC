package com.communitywaste.service;

import com.communitywaste.model.MaterialType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefaultRewardStrategyTest {
    private final RewardStrategy strategy = new DefaultRewardStrategy();

    @ParameterizedTest
    @EnumSource(value = MaterialType.class, names = {"PAPER", "PLASTIC", "GLASS", "METAL", "BULKY_WASTE"})
    void calculatePoints_supportedMaterial_returnsPositivePoints(MaterialType material) {
        assertEquals(true, strategy.calculatePoints(material) > 0);
    }

    @Test
    void calculatePoints_paper_returnsTenPoints() {
        assertEquals(10, strategy.calculatePoints(MaterialType.PAPER));
    }

    @Test
    void calculatePoints_plastic_returnsFifteenPoints() {
        assertEquals(15, strategy.calculatePoints(MaterialType.PLASTIC));
    }

    @Test
    void calculatePoints_glass_returnsTwentyPoints() {
        assertEquals(20, strategy.calculatePoints(MaterialType.GLASS));
    }

    @Test
    void calculatePoints_metal_returnsTwentyFivePoints() {
        assertEquals(25, strategy.calculatePoints(MaterialType.METAL));
    }

    @Test
    void calculatePoints_bulkyWaste_returnsFivePoints() {
        assertEquals(5, strategy.calculatePoints(MaterialType.BULKY_WASTE));
    }
}
