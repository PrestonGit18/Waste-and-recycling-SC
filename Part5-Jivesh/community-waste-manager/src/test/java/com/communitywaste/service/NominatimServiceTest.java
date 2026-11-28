package com.communitywaste.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NominatimServiceTest {
    @Test
    void lookup_blankAddress_returnsNotFoundResult() {
        NominatimService.LookupResult result = new NominatimService().lookup("");

        assertFalse(result.found());
        assertTrue(result.serviceAvailable());
    }

    @Test
    void lookup_successResult_containsDisplayName() {
        NominatimService.LookupResult result = NominatimService.LookupResult.success("Subang Jaya, Selangor");

        assertTrue(result.found());
        assertTrue(result.displayName().contains("Subang Jaya"));
    }
}
