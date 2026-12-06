package my.subangjaya.recycling;

import java.io.IOException;
import java.util.UUID;

/** Translates resident form actions into validated bookings and balance enquiries. */
final class BookingController {
    private final PickupService service;

    BookingController(PickupService service) {
        this.service = service;
    }

    UUID book(String resident, String address, Material material, String notes) throws IOException {
        var request = PickupRequest.builder(resident, address, material).notes(notes).build();
        return service.book(request);
    }

    long balance(String resident) throws IOException {
        return service.balance(resident);
    }
}
