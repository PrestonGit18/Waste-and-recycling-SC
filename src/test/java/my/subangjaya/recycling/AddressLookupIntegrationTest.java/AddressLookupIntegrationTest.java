package my.subangjaya.recycling;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Integration tests against a local HTTP server; the public Nominatim service is not contacted. */
class AddressLookupIntegrationTest {
    private static final String FOUND_JSON =
            "[{\"display_name\":\"SS 15, Subang Jaya, Selangor, Malaysia\"}]";
    private final AtomicInteger responseStatus = new AtomicInteger(200);
    private final AtomicReference<String> responseBody = new AtomicReference<>(FOUND_JSON);
    private final AtomicInteger requestCount = new AtomicInteger();
    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-06T12:00:00Z"));
    private HttpServer server;
    private URI endpoint;
    private AddressLookup lookup;

    @BeforeEach
    void startLocalApi() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/search", exchange -> {
            requestCount.incrementAndGet();
            byte[] body = responseBody.get().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(responseStatus.get(), body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
        endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/search");
        lookup = new AddressLookup(endpoint, clock, client());
    }

    @AfterEach
    void stopLocalApi() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void successfulTwoHundredResponse_parsesDisplayNameFromJson() throws Exception {
        AddressLookup.LookupResult result = lookup.lookup("SS15");

        assertAll(
                () -> assertEquals(AddressLookup.Outcome.FOUND, result.outcome()),
                () -> assertEquals(200, result.httpStatus()),
                () -> assertEquals("SS 15, Subang Jaya, Selangor, Malaysia", result.displayName().orElseThrow()),
                () -> assertEquals("Address found: SS 15, Subang Jaya, Selangor, Malaysia", result.message()),
                () -> assertTrue(result.canUseAsAddress()),
                () -> assertEquals(1, requestCount.get()));
    }

    @Test
    void invalidInput_returnsFriendlyValidationWithoutCallingApi() throws Exception {
        AddressLookup.LookupResult result = lookup.lookup("  ");

        assertAll(
                () -> assertEquals(AddressLookup.Outcome.INVALID_INPUT, result.outcome()),
                () -> assertEquals("Public street or landmark is required.", result.message()),
                () -> assertEquals(0, requestCount.get()));
    }

    @Test
    void badRequestFourHundred_returnsFriendlyMessage() throws Exception {
        responseStatus.set(400);
        responseBody.set("{\"error\":\"invalid query\"}");

        AddressLookup.LookupResult result = lookup.lookup("SS15");

        assertAll(
                () -> assertEquals(AddressLookup.Outcome.BAD_REQUEST, result.outcome()),
                () -> assertEquals(400, result.httpStatus()),
                () -> assertTrue(result.message().contains("Check the street or landmark")),
                () -> assertEquals(1, requestCount.get()));
    }

    @Test
    void notFoundFourHundredFour_keepsManualAddressEntryAvailable() throws Exception {
        responseStatus.set(404);

        AddressLookup.LookupResult result = lookup.lookup("Unknown Lane");

        assertAll(
                () -> assertEquals(AddressLookup.Outcome.NOT_FOUND, result.outcome()),
                () -> assertEquals(404, result.httpStatus()),
                () -> assertTrue(result.message().contains("Enter the collection address manually")),
                () -> assertFalse(result.canUseAsAddress()));
    }

    @Test
    void serverErrorFiveHundred_usesLastSuccessfulResultAsFallback() throws Exception {
        AddressLookup.LookupResult first = lookup.lookup("SS15");
        clock.advance(Duration.ofSeconds(1));
        responseStatus.set(500);
        responseBody.set("server error");

        AddressLookup.LookupResult fallback = lookup.lookup("USJ 9");

        assertAll(
                () -> assertEquals(AddressLookup.Outcome.FOUND, first.outcome()),
                () -> assertEquals(AddressLookup.Outcome.SERVER_ERROR, fallback.outcome()),
                () -> assertEquals(500, fallback.httpStatus()),
                () -> assertTrue(fallback.message().contains("Last successful result for reference")),
                () -> assertTrue(fallback.message().contains("SS 15, Subang Jaya")),
                () -> assertTrue(fallback.message().contains("enter the collection address manually")));
    }

    @Test
    void unavailableApi_returnsManualEntryFallbackWithoutStackTrace() throws Exception {
        server.stop(0);

        AddressLookup.LookupResult result = lookup.lookup("SS15");

        assertAll(
                () -> assertEquals(AddressLookup.Outcome.UNAVAILABLE, result.outcome()),
                () -> assertEquals(0, result.httpStatus()),
                () -> assertTrue(result.message().contains("Address lookup is unavailable")),
                () -> assertTrue(result.message().contains("enter the collection address manually")),
                () -> assertFalse(result.message().contains("Exception")));
    }

    private static HttpClient client() {
        return HttpClient.newBuilder().connectTimeout(Duration.ofMillis(250)).build();
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        private void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
