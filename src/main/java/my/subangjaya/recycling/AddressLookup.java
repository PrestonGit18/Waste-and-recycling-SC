package my.subangjaya.recycling;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Finds a public street or landmark in Malaysia after an explicit user search. */
final class AddressLookup {
    static final String PUBLIC_ENDPOINT = "https://nominatim.openstreetmap.org/search";
    private static final Duration MIN_INTERVAL = Duration.ofSeconds(1);
    private static final Duration TIMEOUT = Duration.ofSeconds(8);
    private static final String USER_AGENT = "CommunityRecycling/1.0 (+https://github.com/PrestonGit18/Waste-and-recycling-SC)";
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final Map<String, Result> cache = new HashMap<>();
    private final Gson gson = new Gson();
    private final URI endpoint;
    private final Clock clock;
    private Instant nextSearch = Instant.MIN;

    AddressLookup(URI endpoint, Clock clock) {
        this.endpoint = endpoint;
        this.clock = clock;
    }

    synchronized Result search(String place) throws IOException, InterruptedException {
        String query = PickupRequest.required(place, "Public street or landmark");
        String key = query.toLowerCase(Locale.ROOT);
        if (cache.containsKey(key)) {
            return cache.get(key).fromCache();
        }
        Instant now = clock.instant();
        if (now.isBefore(nextSearch)) {
            throw new IOException("Please wait a second before searching again.");
        }
        nextSearch = now.plus(MIN_INTERVAL);
        var response = fetch(query);
        int status = response.statusCode();
        if (status / 100 != 2) {
            throw new IOException(errorMessage(status));
        }
        var result = new Result(status, firstMatch(response.body()), false);
        cache.put(key, result);
        return result;
    }

    private HttpResponse<String> fetch(String query) throws IOException, InterruptedException {
        try {
            return client.send(request(query), HttpResponse.BodyHandlers.ofString());
        } catch (IOException offline) {
            throw new IOException("Cannot reach address lookup. Enter the collection address manually.", offline);
        }
    }

    private static String errorMessage(int status) {
        String action = switch (status) {
            case 404 -> "Place not found. Check the name or enter the address manually.";
            case 429 -> "Too many searches. Please try again later or enter the address manually.";
            default -> "Address lookup is temporarily unavailable. Enter the collection address manually.";
        };
        return "HTTP " + status + " — " + action;
    }

    record Result(int status, Optional<String> displayName, boolean cached) {
        Result fromCache() {
            return new Result(status, displayName, true);
        }
    }

    private HttpRequest request(String query) {
        String encoded = URLEncoder.encode(query + ", Subang Jaya", StandardCharsets.UTF_8);
        URI uri = URI.create(endpoint + "?format=jsonv2&countrycodes=my&limit=1&q=" + encoded);
        return HttpRequest.newBuilder(uri).timeout(TIMEOUT).header("User-Agent", USER_AGENT).GET().build();
    }

    private Optional<String> firstMatch(String body) throws IOException {
        try {
            Match[] matches = gson.fromJson(body, Match[].class);
            if (matches == null) {
                throw new IOException("Address lookup returned an empty response.");
            }
            if (matches.length == 0) {
                return Optional.empty();
            }
            if (matches[0] == null || matches[0].displayName() == null || matches[0].displayName().isBlank()) {
                throw new IOException("Address lookup returned an unreadable result. Enter the address manually.");
            }
            return Optional.of(matches[0].displayName());
        } catch (JsonParseException | NullPointerException invalid) {
            throw new IOException("Address lookup returned an unreadable result.", invalid);
        }
    }

    private record Match(@SerializedName("display_name") String displayName) {}
}
