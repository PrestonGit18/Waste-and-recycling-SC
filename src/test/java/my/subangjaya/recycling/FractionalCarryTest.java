package my.subangjaya.recycling;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Demonstrates the effect of rounding each pickup before adding it to the resident's balance. */
@Tag("limitation")
class FractionalCarryTest {
    @TempDir Path directory;

    @Test
    void balance_twoHalfPointPickups_carriesOneWholePoint() throws IOException {
        var store = new JsonPickupStore(directory.resolve("records.json"));
        var service = new PickupService(store, new MaterialRewards(), Clock.systemUTC());
        var request = PickupRequest.builder("R1", "SS15", Material.PAPER).build();
        var quarterKilo = new BigDecimal("0.25");
        service.complete(service.book(request), "C1", quarterKilo);
        service.complete(service.book(request), "C1", quarterKilo);

        assertEquals(1, service.balance("R1"), "Two half-point awards would make one point with carry-over");
    }
}
