package my.subangjaya.recycling;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class Part5IntegrationTest {
    private HttpServer server;
    private Part5Controller controller;
    private PickupService service;
    @TempDir Path tempDir;

    @BeforeEach void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        var clock = Clock.fixed(Instant.parse("2026-12-06T00:00:00Z"), ZoneOffset.UTC);
        service = new PickupService(new JsonPickupStore(tempDir.resolve("pickups.json")),
                new CampaignRewards(new MaterialRewards(), 1), clock);
    }
    @AfterEach void tearDown() { if (server != null) server.stop(0); }

    @Test void successConnectsLookupToPart4Booking() throws Exception {
        respondWith(200, "[{" + (char)34 + "display_name" + (char)34 + ":" + (char)34
                + "Subang Jaya, Selangor, Malaysia" + (char)34 + "}]");
        controller = new Part5Controller(service, lookup());
        var result = controller.findPublicPlace("Subang Jaya");
        var id = controller.bookPickup("R-101", "Subang Jaya", Material.PAPER, "Leave at guardhouse");
        assertEquals(200, result.statusCode());
        assertEquals(Optional.of("Subang Jaya, Selangor, Malaysia"), result.place());
        assertTrue(controller.records().stream().anyMatch(p -> p.id().equals(id)));
        assertEquals("R-101", controller.records().get(0).request().resident());
    }
    @Test void notFoundGivesManualEntryGuidance() {
        respondWith(404, "Not found");
        controller = new Part5Controller(service, lookup());
        var result = controller.findPublicPlace("Unknown place");
        assertEquals(404, result.statusCode());
        assertTrue(result.userMessage().contains("Enter the address manually"));
        assertFalse(result.userMessage().contains("Exception"));
    }
    @Test void serverErrorGivesFriendlyMessage() {
        respondWith(500, "Server error");
        controller = new Part5Controller(service, lookup());
        var result = controller.findPublicPlace("Subang Jaya");
        assertEquals(500, result.statusCode());
        assertTrue(result.userMessage().contains("temporarily unavailable"));
        assertFalse(result.userMessage().contains("stack trace"));
    }
    @Test void blankSearchIsValidatedWithoutApiCall() {
        controller = new Part5Controller(service, lookup());
        var result = controller.findPublicPlace(" ");
        assertEquals(400, result.statusCode());
        assertTrue(result.userMessage().contains("Enter a public street"));
    }
    @Test void completedCollectionUsesPart4RewardsAndPersists() throws Exception {
        controller = new Part5Controller(service, lookup());
        var id = controller.bookPickup("R-202", "Subang Jaya", Material.PAPER, "");
        controller.completePickup(id, "C-09", new BigDecimal("2.5"));
        var completed = controller.records().get(0);
        assertFalse(completed.pending());
        assertEquals(5, completed.receipt().points());
        assertEquals(5, controller.pointsBalance("R-202"));
    }
    private AddressLookup lookup() {
        URI endpoint = URI.create("http://localhost:" + server.getAddress().getPort() + "/search");
        return new AddressLookup(endpoint, Clock.systemUTC());
    }
    private void respondWith(int status, String body) {
        server.createContext("/search", exchange -> respond(exchange, status, body));
        server.start();
    }
    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) { output.write(bytes); }
    }
}
