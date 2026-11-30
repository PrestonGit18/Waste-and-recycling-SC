package com.communitywaste.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.nio.charset.StandardCharsets;

public class NominatimService {
    private static final String ENDPOINT = "https://nominatim.openstreetmap.org/search";
    private final HttpClient httpClient;

    public NominatimService() {
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public LookupResult lookup(String address) {
        if (address == null || address.isBlank()) {
            return LookupResult.notFound();
        }
        try {
            String query = URLEncoder.encode(address, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT + "?q=" + query + "&format=json&limit=1"))
                    .header("User-Agent", "CommunityWasteManager/1.0 student-project")
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonArray results = JsonParser.parseString(response.body()).getAsJsonArray();
                if (results.isEmpty()) return LookupResult.notFound();
                JsonObject first = results.get(0).getAsJsonObject();
                return LookupResult.success(first.get("display_name").getAsString());
            }
            if (response.statusCode() == 404) return LookupResult.notFound();
            return LookupResult.unavailable();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return LookupResult.unavailable();
        } catch (IOException | RuntimeException exception) {
            return LookupResult.unavailable();
        }
    }

    public record LookupResult(boolean found, boolean serviceAvailable, String displayName) {
        public static LookupResult success(String name) { return new LookupResult(true, true, name); }
        public static LookupResult notFound() { return new LookupResult(false, true, ""); }
        public static LookupResult unavailable() { return new LookupResult(false, false, ""); }
    }
}
