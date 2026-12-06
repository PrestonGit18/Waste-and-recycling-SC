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
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Finds a public street or landmark in Malaysia after an explicit user search. */
final class AddressLookup {
    static final String PUBLIC_ENDPOINT = "https://nominatim.openstreetmap.org/search";
    private static final Duration MIN_INTERVAL = Duration.ofSeconds(1);
    private static final Duration TIMEOUT = Duration.ofSeconds(8);
    private static final String USER_AGENT =
            "CommunityRecycling/1.0 (+https://github.com/PrestonGit18/Waste-and-recycling-SC)";

    private final HttpClient client;
    private final Map<String, String> cache = new HashMap<>();
    private final Gson gson = new Gson();
    private final URI endpoint;
    private final Clock clock;
    private Instant nextSearch = Instant.MIN;
    private String lastSuccessfulResult;

    AddressLookup(URI endpoint, Clock clock) {
        this(endpoint, clock, HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
    }

    AddressLookup(URI endpoint, Clock clock, HttpClient client) {
        this.endpoint = Objects.requireNonNull(endpoint, "endpoint");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.client = Objects.requireNonNull(client, "client");
    }

    /**
     * Looks up a public place and converts HTTP failures into user-facing results. The caller can
     * keep the manual collection-address field enabled for every outcome.
     */
    synchronized LookupResult lookup(String place) throws InterruptedException {
        final String query;
        try {
            query = PickupRequest.required(place, "Public street or landmark");
        } catch (IllegalArgumentException invalid) {
            return new LookupResult(Outcome.INVALID_INPUT, Optional.empty(), 0,
                    "Public street or landmark is required.");
        }

        String key = query.toLowerCase(Locale.ROOT);
        if (cache.containsKey(key)) {
            String match = cache.get(key);
            return new LookupResult(Outcome.FOUND, Optional.of(match), 200,
                    "Address found: " + match);
        }

        Instant now = clock.instant();
        if (now.isBefore(nextSearch)) {
            return unavailable(0, "Please wait a second before searching again.");
        }
        nextSearch = now.plus(MIN_INTERVAL);

        final HttpResponse<String> response;
        try {
            response = client.send(request(query), HttpResponse.BodyHandlers.ofString());
        } catch (IOException failure) {
            return unavailable(0, "Address lookup is unavailable right now.");
        }

        int status = response.statusCode();
        if (status >= 200 && status < 300) {
            return parseSuccessfulResponse(response.body(), status, key);
        }
        if (status == 400) {
            return new LookupResult(Outcome.BAD_REQUEST, Optional.empty(), status,
                    "The address search could not be processed. Check the street or landmark and try again.");
        }
        if (status == 404) {
            return new LookupResult(Outcome.NOT_FOUND, Optional.empty(), status,
                    "No matching public place was found. Enter the collection address manually.");
        }
        if (status >= 500 && status < 600) {
            return unavailable(status, "Address lookup service returned HTTP " + status + ".");
        }
        return unavailable(status, "Address lookup returned an unexpected HTTP response.");
    }

    /** Compatibility helper for callers interested only in a matching place name. */
    synchronized Optional<String> search(String place) throws IOException, InterruptedException {
        LookupResult result = lookup(place);
        return switch (result.outcome()) {
            case FOUND, NOT_FOUND -> result.displayName();
            case INVALID_INPUT, BAD_REQUEST, SERVER_ERROR, UNAVAILABLE, INVALID_RESPONSE ->
                    throw new IOException(result.message());
        };
    }

    private LookupResult parseSuccessfulResponse(String body, int status, String key) {
        if (body == null || body.isBlank()) {
            return new LookupResult(Outcome.NOT_FOUND, Optional.empty(), status,
                    "No matching public place was found. Enter the collection address manually.");
        }
        try {
            Match[] matches = gson.fromJson(body, Match[].class);
            Optional<String> match = matches == null ? Optional.empty() : Arrays.stream(matches)
                    .map(Match::displayName)
                    .filter(name -> name != null && !name.isBlank())
                    .map(String::strip)
                    .findFirst();
            if (match.isEmpty()) {
                return new LookupResult(Outcome.NOT_FOUND, Optional.empty(), status,
                        "No matching public place was found. Enter the collection address manually.");
            }
            String displayName = match.orElseThrow();
            cache.put(key, displayName);
            lastSuccessfulResult = displayName;
            return new LookupResult(Outcome.FOUND, match, status, "Address found: " + displayName);
        } catch (JsonParseException | NullPointerException invalid) {
            return new LookupResult(Outcome.INVALID_RESPONSE, Optional.empty(), status,
                    "Address lookup returned unreadable data. Enter the collection address manually.");
        }
    }

    private LookupResult unavailable(int status, String reason) {
        String message = reason;
        if (lastSuccessfulResult != null) {
            message += " Last successful result for reference: " + lastSuccessfulResult + ".";
        }
        message += " You can still enter the collection address manually.";
        return new LookupResult(status >= 500 ? Outcome.SERVER_ERROR : Outcome.UNAVAILABLE,
                Optional.ofNullable(lastSuccessfulResult), status, message);
    }

    private HttpRequest request(String query) {
        String encoded = URLEncoder.encode(query + ", Subang Jaya", StandardCharsets.UTF_8);
        URI uri = URI.create(endpoint + "?format=jsonv2&countrycodes=my&limit=1&q=" + encoded);
        return HttpRequest.newBuilder(uri).timeout(TIMEOUT)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .GET().build();
    }

    enum Outcome {
        FOUND, NOT_FOUND, INVALID_INPUT, BAD_REQUEST, SERVER_ERROR, UNAVAILABLE, INVALID_RESPONSE
    }

    record LookupResult(Outcome outcome, Optional<String> displayName, int httpStatus, String message) {
        LookupResult {
            Objects.requireNonNull(outcome, "outcome");
            displayName = Objects.requireNonNull(displayName, "displayName");
            message = Objects.requireNonNull(message, "message");
        }

        boolean canUseAsAddress() {
            return outcome == Outcome.FOUND && displayName.isPresent();
        }
    }

    private record Match(@SerializedName("display_name") String displayName) {}
}
