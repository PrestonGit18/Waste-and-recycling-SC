package my.subangjaya.recycling;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PickupServiceTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-12T10:00:00Z"), ZoneOffset.UTC);
    private static final String RESIDENT = "R1";
    private static final String COLLECTOR = "C1";
    @TempDir Path directory;
    private PickupService service;
    private UUID id;

    @BeforeEach
    void bookPaperPickup() throws IOException {
        service = new PickupService(new JsonPickupStore(directory.resolve("records.json")), new MaterialRewards(), CLOCK);
        id = book(RESIDENT, Material.PAPER);
    }

    private UUID book(String resident, Material material) throws IOException {
        return service.book(PickupRequest.builder(resident, "SS15", material).build());
    }

    @Test
    void book_newRequest_createsPendingPickup() throws IOException {
        var pickup = service.pickups().get(0);
        assertAll(() -> assertEquals(id, pickup.id()), () -> assertTrue(pickup.pending()),
                () -> assertEquals(0, service.balance(RESIDENT)));
    }

    @Test
    void book_similarRequests_assignsUniqueIds() throws IOException {
        assertNotEquals(id, book(RESIDENT, Material.PAPER));
    }

    @Test
    void complete_verifiedPaper_recordsReceipt() throws IOException {
        var kg = new BigDecimal("2.5");
        service.complete(id, " C1 ", kg);
        var receipt = service.pickups().get(0).receipt();
        assertAll(() -> assertEquals(COLLECTOR, receipt.collector()),
                () -> assertEquals(CLOCK.millis(), receipt.collectedAtMillis()),
                () -> assertEquals(kg, receipt.kilograms()), () -> assertEquals(5, receipt.points()));
    }

    @Test
    void complete_repeatedCompletion_preservesOriginalAward() throws IOException {
        service.complete(id, COLLECTOR, BigDecimal.ONE);
        assertThrows(IllegalStateException.class, () -> service.complete(id, "C2", BigDecimal.TEN));
        assertEquals(2, service.balance(RESIDENT));
    }

    @Test
    void complete_unknownId_rejectsCollection() {
        assertThrows(NoSuchElementException.class, () -> service.complete(UUID.randomUUID(), COLLECTOR, BigDecimal.ONE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.1", "0", "10000.01"})
    void complete_invalidRecyclingWeight_keepsBookingPending(String kg) throws IOException {
        assertThrows(IllegalArgumentException.class, () -> service.complete(id, COLLECTOR, new BigDecimal(kg)));
        assertTrue(service.pickups().get(0).pending());
    }

    @Test
    void complete_blankCollector_keepsBookingPending() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> service.complete(id, " ", BigDecimal.ONE));
        assertTrue(service.pickups().get(0).pending());
    }

    @Test
    void complete_bulkyWithoutWeight_recordsZeroPoints() throws IOException {
        var bulky = book(RESIDENT, Material.BULKY);
        service.complete(bulky, COLLECTOR, BigDecimal.ZERO);
        assertEquals(0, service.pickups().get(1).receipt().points());
    }

    @Test
    void complete_maximumWeight_acceptsBoundary() throws IOException {
        service.complete(id, COLLECTOR, new BigDecimal("10000"));
        assertEquals(20000, service.balance(RESIDENT));
    }

    @Test
    void balance_multipleResidents_sumsOnlyOwnerAwards() throws IOException {
        service.complete(id, COLLECTOR, BigDecimal.ONE);
        service.complete(book(RESIDENT, Material.METAL), COLLECTOR, BigDecimal.ONE);
        service.complete(book("R2", Material.PLASTIC), COLLECTOR, BigDecimal.TEN);
        assertAll(() -> assertEquals(7, service.balance(" R1 ")), () -> assertEquals(30, service.balance("R2")));
    }

    @Test
    void balance_reopenedWithCampaign_preservesEarlierAward() throws IOException {
        service.complete(id, COLLECTOR, BigDecimal.ONE);
        var campaign = new CampaignRewards(new MaterialRewards(), 2);
        service = new PickupService(new JsonPickupStore(directory.resolve("records.json")), campaign, CLOCK);
        service.complete(book(RESIDENT, Material.PAPER), COLLECTOR, BigDecimal.ONE);
        assertEquals(6, service.balance(RESIDENT));
    }
}
