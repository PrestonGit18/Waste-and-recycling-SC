package my.subangjaya.recycling;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class SystemIntegrationTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-06T08:00:00Z"), ZoneOffset.UTC);
    private static final String PLACE = "Demo Park, Subang Jaya, Malaysia";
    private static final String JSON = "[{\"display_name\":\"" + PLACE + "\"}]";
    @TempDir Path directory;
    private HttpServer server;
    private PickupService service;
    private IntegrationDesktop ui;
    private final AtomicReference<String> query = new AtomicReference<>();

    @BeforeEach
    void open() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/search");
        service = reopen();
        ui = new IntegrationDesktop(service, new AddressLookup(endpoint, CLOCK));
    }

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
    }

    private PickupService reopen() {
        return new PickupService(new JsonPickupStore(directory.resolve("pickups.json")), new MaterialRewards(), CLOCK);
    }

    private void serve(int status, String body) {
        server.createContext("/search", exchange -> {
            query.set(exchange.getRequestURI().getRawQuery());
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (var output = exchange.getResponseBody()) { output.write(bytes); }
        });
        server.start();
    }

    private void bookManual() throws Exception {
        ui.enter("Resident ID", "R101");
        ui.enter("Collection address", "SS15 Community Hall");
        ui.material(Material.PLASTIC);
        ui.click("Book pickup");
    }

    @Test
    void book_manualEntry_showsReferenceAndPendingRecord() throws Exception {
        bookManual();
        var pickup = reopen().pickups().get(0);
        assertEquals("Booked pickup " + pickup.id(), ui.feedback());
        assertTrue(pickup.pending());
        assertEquals(0, service.balance("R101"));
        ui.capture("TC-01");
    }

    @ParameterizedTest
    @ValueSource(ints = {200, 201})
    void search_success_parsesNameAndBooksDisplayedAddress(int status) throws Exception {
        serve(status, JSON);
        ui.search("Demo Park");
        assertTrue(ui.labelVisible("Nominatim search · HTTP " + status + " · display_name"));
        assertTrue(ui.labelVisible(PLACE));
        assertTrue(query.get().contains("countrycodes=my"));
        ui.click("Use result as address");
        ui.enter("Resident ID", "R101");
        ui.capture("TC-02-" + status);
        ui.click("Book pickup");
        assertEquals(PLACE, reopen().pickups().get(0).request().address());
    }

    @ParameterizedTest
    @ValueSource(ints = {404, 500})
    void search_failedHttp_showsFriendlyMessageAndKeepsManualEntry(int status) throws Exception {
        serve(status, "{\"error\":\"controlled test response\"}");
        ui.search("Demo " + status);
        String explanation = status == 404 ? "Place not found. Check the name or enter the address manually."
                : "Address lookup is temporarily unavailable. Enter the collection address manually.";
        assertEquals("HTTP " + status + " — " + explanation, ui.feedback());
        assertFalse(ui.enabled("Use result as address"));
        ui.capture(status == 404 ? "TC-03" : "TC-04");
        bookManual();
        assertTrue(reopen().pickups().get(0).pending());
    }

    @Test
    void complete_twoKilogramsOfPlastic_displaysStoredSixPointReceipt() throws Exception {
        bookManual();
        ui.openFirstRecord();
        ui.enter("Collector ID", "C007");
        ui.enter("Measured kg (bulky items may be 0)", "2");
        ui.click("Complete selected pickup");
        assertEquals("Complete", ui.recordStatus());
        ui.capture("TC-05-records");
        ui.click("View receipt");
        assertTrue(ui.labelVisible("Collection receipt"));
        assertEquals("6", ui.receiptValue("Points awarded"));
        assertEquals("C007", ui.receiptValue("Collector ID"));
        assertEquals(6, reopen().balance("R101"));
        ui.capture("TC-05");
        ui.click("Back to collection records");
        assertEquals("Complete", ui.recordStatus());
    }

    @Test
    void search_emptySuccess_displaysNoMatchAndPreservesHttp200() throws Exception {
        serve(200, "[]");
        ui.search("Demo Empty");
        assertTrue(ui.labelVisible("Nominatim search · HTTP 200 · no matches"));
        assertTrue(ui.labelVisible("No matching public place. Enter the collection address above."));
        assertFalse(ui.enabled("Use result as address"));
        ui.capture("TC-06");
    }

    @Test
    void book_unreachableApi_reopensPendingManualBooking() throws Exception {
        serve(200, JSON);
        stop();
        server = null;
        ui.search("Uncached street");
        assertEquals("Cannot reach address lookup. Enter the collection address manually.", ui.feedback());
        ui.capture("TC-07");
        bookManual();
        assertEquals("SS15 Community Hall", reopen().pickups().get(0).request().address());
        assertTrue(reopen().pickups().get(0).pending());
        ui.openFirstRecord();
        assertEquals("Pending", ui.recordStatus());
        ui.capture("TC-07-records");
    }

    @Test
    void search_cachedPlaceAfterOutage_showsLastKnownAddress() throws Exception {
        serve(200, JSON);
        ui.search("Demo Park");
        stop();
        server = null;
        ui.search("demo park");
        assertTrue(ui.labelVisible("Cached result from this session · HTTP 200 · display_name"));
        assertTrue(ui.labelVisible(PLACE));
        assertTrue(ui.enabled("Use result as address"));
    }
}
