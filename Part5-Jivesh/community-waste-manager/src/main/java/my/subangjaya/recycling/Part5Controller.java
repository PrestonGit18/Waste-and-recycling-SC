package my.subangjaya.recycling;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Coordinates the Part 5 screens with the Part 4 domain and services. */
final class Part5Controller {
    private static final Pattern HTTP_STATUS = Pattern.compile("HTTP (\d{3})");
    private final PickupService pickups;
    private final AddressLookup addressLookup;

    Part5Controller(PickupService pickups, AddressLookup addressLookup) {
        this.pickups = pickups;
        this.addressLookup = addressLookup;
    }

    UUID bookPickup(String residentId, String address, Material material, String notes) throws IOException {
        var request = PickupRequest.builder(residentId, address, material).notes(notes).build();
        return pickups.book(request);
    }

    void completePickup(UUID id, String collectorId, BigDecimal kilograms) throws IOException {
        pickups.complete(id, collectorId, kilograms);
    }

    List<Pickup> records() throws IOException {
        return pickups.pickups();
    }

    long pointsBalance(String residentId) throws IOException {
        return pickups.balance(residentId);
    }

    AddressResult findPublicPlace(String query) {
        try {
            Optional<String> place = addressLookup.search(query);
            String message = place.isPresent()
                    ? "Place found. You can use it as the collection address."
                    : "No matching place was found. Try another name or enter the address manually.";
            return new AddressResult(200, "2xx success", place, message);
        } catch (IllegalArgumentException invalidInput) {
            return new AddressResult(400, "4xx client error", Optional.empty(),
                    "Enter a public street or landmark to search.");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return unavailable(503);
        } catch (IOException failure) {
            int statusCode = httpStatus(failure).orElse(503);
            return errorResult(statusCode);
        }
    }

    private static Optional<Integer> httpStatus(IOException failure) {
        Matcher match = HTTP_STATUS.matcher(String.valueOf(failure.getMessage()));
        return match.find() ? Optional.of(Integer.parseInt(match.group(1))) : Optional.empty();
    }

    private static AddressResult errorResult(int statusCode) {
        if (statusCode == 404) {
            return new AddressResult(statusCode, "4xx client error", Optional.empty(),
                    "The address service did not find that place. Enter the address manually or try another search.");
        }
        if (statusCode == 400) {
            return new AddressResult(statusCode, "4xx client error", Optional.empty(),
                    "The address search was invalid. Check the place name and try again.");
        }
        return unavailable(statusCode);
    }

    private static AddressResult unavailable(int statusCode) {
        String category = statusCode >= 500 ? "5xx server error" : "service unavailable";
        return new AddressResult(statusCode, category, Optional.empty(),
                "Address lookup is temporarily unavailable. You can still enter the collection address manually.");
    }

    record AddressResult(int statusCode, String category, Optional<String> place, String userMessage) {}
}
