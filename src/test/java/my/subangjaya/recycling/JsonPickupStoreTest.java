package my.subangjaya.recycling;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.WRITE;
import static org.junit.jupiter.api.Assertions.*;

class JsonPickupStoreTest {
    @TempDir Path directory;
    private final Pickup pickup = new Pickup(UUID.randomUUID(),
            PickupRequest.builder("R1", "SS15", Material.METAL).notes("Side gate").build(), null);

    @Test
    void all_missingFile_returnsEmptyList() throws IOException {
        assertEquals(List.of(), new JsonPickupStore(directory.resolve("new.json")).all());
    }

    @Test
    void update_nestedDirectory_roundTripsBooking() throws IOException {
        var file = directory.resolve("pilot/records.json");
        new JsonPickupStore(file).update(previous -> List.of(pickup));
        assertEquals(List.of(pickup), new JsonPickupStore(file).all());
    }

    @Test
    void update_corruptFile_preservesOriginalText() throws IOException {
        var file = directory.resolve("records.json");
        Files.writeString(file, "{broken");
        assertThrows(IOException.class, () -> new JsonPickupStore(file).update(previous -> List.of(pickup)));
        assertEquals("{broken", Files.readString(file));
    }

    @Test
    void update_busyWriter_rejectsOverlappingEdit() throws IOException {
        var store = new JsonPickupStore(directory.resolve("records.json"));
        var lockFile = directory.resolve("records.json.lock");
        try (var writer = FileChannel.open(lockFile, CREATE, WRITE); var lock = writer.lock()) {
            assertThrows(IOException.class, () -> store.update(previous -> List.of(pickup)));
        }
        assertTrue(store.all().isEmpty());
    }
}
