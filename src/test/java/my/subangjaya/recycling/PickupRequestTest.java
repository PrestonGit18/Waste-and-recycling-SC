package my.subangjaya.recycling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PickupRequestTest {
    @Test
    void build_paddedFields_stripsWhitespace() {
        var pickup = PickupRequest.builder(" R1 ", " SS15 ", Material.PAPER).notes(" Gate A ").build();
        assertAll(() -> assertEquals("R1", pickup.resident()),
                () -> assertEquals("SS15", pickup.address()),
                () -> assertEquals(Material.PAPER, pickup.material()),
                () -> assertEquals("Gate A", pickup.notes()));
    }

    @Test
    void build_noNotes_defaultsToEmptyText() {
        assertEquals("", PickupRequest.builder("R1", "SS15", Material.METAL).build().notes());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void build_missingResident_rejectsRequest(String resident) {
        assertThrows(IllegalArgumentException.class,
                () -> PickupRequest.builder(resident, "SS15", Material.PAPER).build());
    }

    @Test
    void build_blankAddress_rejectsRequest() {
        assertThrows(IllegalArgumentException.class,
                () -> PickupRequest.builder("R1", " ", Material.PAPER).build());
    }

    @Test
    void build_missingMaterial_rejectsRequest() {
        assertThrows(NullPointerException.class, () -> PickupRequest.builder("R1", "SS15", null).build());
    }

    @Test
    void build_reusedBuilder_preservesFirstRequest() {
        var builder = PickupRequest.builder("R1", "SS15", Material.BULKY);
        var first = builder.notes("Sofa").build();
        var second = builder.notes("Chair").build();
        assertAll(() -> assertEquals("Sofa", first.notes()), () -> assertEquals("Chair", second.notes()));
    }
}
