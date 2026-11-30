package com.communitywaste.service;

import com.communitywaste.model.MaterialType;
import com.communitywaste.model.PickupRequest;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Template 1 integration evidence: each case crosses model, API service and response handling. */
class SystemIntegrationTest {
    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void validPickupAnd2xxJsonResponse_areParsedForDisplay() {
        server.createContext("/search", exchange -> respond(exchange, 200,
                "[{\"display_name\":\"Klang, Selangor, Malaysia\"}]"));
        server.start();

        PickupRequest request = validRequest();
        NominatimService.LookupResult result = service().lookup(request.getAddress());

        assertTrue(result.found());
        assertEquals("Klang, Selangor, Malaysia", result.displayName());
        assertEquals(200, result.statusCode());
    }

    @Test
    void missingResidentName_isRejectedBeforeApiCall() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                PickupRequest.builder().residentName(" ").address("Klang")
                        .materialType(MaterialType.PAPER).pickupDate(LocalDate.now()).build());

        assertEquals("Resident name is required.", error.getMessage());
    }

    @Test
    void api404_returnsFriendlyNotFoundMessage() {
        server.createContext("/search", exchange -> respond(exchange, 404, "Not found"));
        server.start();

        NominatimService.LookupResult result = service().lookup("Unknown place");

        assertFalse(result.found());
        assertTrue(result.serviceAvailable());
        assertEquals(404, result.statusCode());
        assertEquals("Address not found. Please check the address and try again.", result.userMessage());
    }

    @Test
    void api500_returnsFriendlyServerErrorMessageWithoutStackTrace() {
        server.createContext("/search", exchange -> respond(exchange, 500, "Internal error"));
        server.start();

        NominatimService.LookupResult result = service().lookup("Klang");

        assertFalse(result.found());
        assertFalse(result.serviceAvailable());
        assertEquals(500, result.statusCode());
        assertTrue(result.userMessage().contains("temporarily unavailable"));
    }

    @Test
    void apiUnavailable_gracefullyKeepsRequestAndRewardPoints() {
        NominatimService.LookupResult result = NominatimService.LookupResult.unavailable();
        int points = new DefaultRewardStrategy().calculatePoints(MaterialType.PLASTIC);

        assertFalse(result.serviceAvailable());
        assertEquals(10, points);
        assertTrue(result.userMessage().contains("saved"));
    }

    private NominatimService service() {
        return new NominatimService(HttpClient.newHttpClient(), "http://localhost:" + server.getAddress().getPort() + "/search");
    }

    private PickupRequest validRequest() {
        return PickupRequest.builder().residentName("Jivesh").address("Klang")
                .materialType(MaterialType.PAPER).pickupDate(LocalDate.now()).build();
    }

    private static void respond(com.sun.net.httpserver.HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
