package com.communitywaste.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaterialTypeTest {
    @ParameterizedTest
    @EnumSource(MaterialType.class)
    void materialType_eachValue_hasDisplayName(MaterialType materialType) {
        assertNotNull(materialType.name());
    }

    @Test
    void materialType_paper_isSupported() { assertTrue(MaterialType.PAPER.name().equals("PAPER")); }

    @Test
    void materialType_plastic_isSupported() { assertTrue(MaterialType.PLASTIC.name().equals("PLASTIC")); }

    @Test
    void materialType_glass_isSupported() { assertTrue(MaterialType.GLASS.name().equals("GLASS")); }

    @Test
    void materialType_metal_isSupported() { assertTrue(MaterialType.METAL.name().equals("METAL")); }

    @Test
    void materialType_bulkyWaste_isSupported() { assertTrue(MaterialType.BULKY_WASTE.name().equals("BULKY_WASTE")); }
}
