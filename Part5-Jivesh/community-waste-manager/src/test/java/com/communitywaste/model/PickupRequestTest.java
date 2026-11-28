package com.communitywaste.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PickupRequestTest {
    private PickupRequest validRequest() {
        return PickupRequest.builder()
                .residentName("Aisha Rahman")
                .address("Subang Jaya, Selangor")
                .materialType(MaterialType.PLASTIC)
                .pickupDate(LocalDate.of(2026, 12, 1))
                .build();
    }

    @Test
    void builder_validDetails_createsPendingRequest() {
        PickupRequest request = validRequest();

        assertAll(
                () -> assertEquals("Aisha Rahman", request.getResidentName()),
                () -> assertEquals("Subang Jaya, Selangor", request.getAddress()),
                () -> assertEquals(MaterialType.PLASTIC, request.getMaterialType()),
                () -> assertEquals("PENDING", request.getStatus())
        );
    }

    @Test
    void builder_missingResidentName_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> PickupRequest.builder()
                .address("Subang Jaya")
                .materialType(MaterialType.PAPER)
                .pickupDate(LocalDate.now())
                .build());
    }

    @Test
    void builder_blankAddress_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> PickupRequest.builder()
                .residentName("Aisha")
                .address(" ")
                .materialType(MaterialType.PAPER)
                .pickupDate(LocalDate.now())
                .build());
    }

    @Test
    void builder_missingMaterialType_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> PickupRequest.builder()
                .residentName("Aisha")
                .address("Subang Jaya")
                .pickupDate(LocalDate.now())
                .build());
    }

    @Test
    void markCompleted_pendingRequest_changesStatus() {
        PickupRequest request = validRequest();

        request.markCompleted();

        assertEquals("COMPLETED", request.getStatus());
    }
}
