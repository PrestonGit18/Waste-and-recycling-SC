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
    public static final String ENDPOINT = "https://nominatim.openstreetmap.org/search";
    private final HttpClient httpClient;
    private final String endpoint;
    public NominatimService() { this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(), ENDPOINT); }
    NominatimService(HttpClient httpClient, String endpoint) { this.httpClient = httpClient; this.endpoint = endpoint; }
    public NominatimService(HttpClient httpClient) { this(httpClient, ENDPOINT); }
    public LookupResult lookup(String address) {
        if (address == null || address.isBlank()) return LookupResult.notFound();
        try {
            String query = URLEncoder.encode(address, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(endpoint + "?q=" + query + "&format=json&limit=1")).header("User-Agent", "CommunityWasteManager/1.0 student-project").header("Accept", "application/json").timeout(Duration.ofSeconds(15)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            printJsonResponse(response.statusCode(), response.body());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonArray results = JsonParser.parseString(response.body()).getAsJsonArray(); if (results.isEmpty()) return LookupResult.notFound(); JsonObject first = results.get(0).getAsJsonObject(); return LookupResult.success(first.get("display_name").getAsString());
            }
            if (response.statusCode() == 400) return LookupResult.badRequest(response.statusCode());
            if (response.statusCode() == 404) return LookupResult.notFound();
            if (response.statusCode() >= 500) return LookupResult.serverError(response.statusCode());
            return LookupResult.unavailable(response.statusCode());
        } catch (InterruptedException exception) { Thread.currentThread().interrupt(); return LookupResult.unavailable(); } catch (IOException | RuntimeException exception) { return LookupResult.unavailable(); }
    }
    private void printJsonResponse(int statusCode, String body) {
        JsonObject log = new JsonObject(); log.addProperty("api", "OpenStreetMap Nominatim"); log.addProperty("endpoint", endpoint); log.addProperty("httpStatus", statusCode); log.addProperty("responseCategory", statusCategory(statusCode));
        try { log.add("jsonResponse", JsonParser.parseString(body)); } catch (RuntimeException exception) { log.addProperty("jsonResponse", body == null ? "" : body); } System.out.println(log);
    }
    private String statusCategory(int statusCode) { if (statusCode >= 200 && statusCode < 300) return "2xx success"; if (statusCode >= 400 && statusCode < 500) return "4xx client error"; if (statusCode >= 500) return "5xx server error"; return "other"; }
    public record LookupResult(boolean found, boolean serviceAvailable, String displayName, int statusCode) {
        public static LookupResult success(String name) { return new LookupResult(true, true, name, 200); } public static LookupResult notFound() { return new LookupResult(false, true, "", 404); } public static LookupResult badRequest(int statusCode) { return new LookupResult(false, true, "", statusCode); } public static LookupResult unavailable() { return unavailable(503); } public static LookupResult unavailable(int statusCode) { return new LookupResult(false, false, "", statusCode); } public static LookupResult serverError(int statusCode) { return new LookupResult(false, false, "", statusCode); }
        public String userMessage() { if (found()) return "Address verified successfully."; if (statusCode() == 400) return "The address request was invalid. Please enter the address again."; if (statusCode() == 404) return "Address not found. Please check the address and try again."; return "Address verification is temporarily unavailable. Your request was saved and can be verified later."; }
    }
}
