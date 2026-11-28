package com.communitywaste.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PickupRequestValidationTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void builder_invalidResidentName_throwsException(String residentName) {
        assertThrows(IllegalArgumentException.class, () -> PickupRequest.builder()
                .residentName(residentName)
                .address("Subang Jaya")
                .materialType(MaterialType.PAPER)
                .pickupDate(LocalDate.now())
                .build());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void builder_invalidAddress_throwsException(String address) {
        assertThrows(IllegalArgumentException.class, () -> PickupRequest.builder()
                .residentName("Aisha")
                .address(address)
                .materialType(MaterialType.PAPER)
                .pickupDate(LocalDate.now())
                .build());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void builder_missingPickupDate_throwsException(String ignored) {
        assertThrows(IllegalArgumentException.class, () -> PickupRequest.builder()
                .residentName("Aisha")
                .address("Subang Jaya")
                .materialType(MaterialType.PAPER)
                .pickupDate(null)
                .build());
    }
}
