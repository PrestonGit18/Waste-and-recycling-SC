package my.subangjaya.recycling;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.UnaryOperator;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.WRITE;

/** Persists pickup snapshots using a writer lock and atomic file replacement. */
final class JsonPickupStore implements PickupStore {
    private static final TypeToken<List<Pickup>> PICKUPS = new TypeToken<>() {};
    private final Gson gson = new Gson();
    private final Path file;

    JsonPickupStore(Path file) {
        this.file = file.toAbsolutePath();
    }

    /** Reads the latest snapshot, returning an empty list on first use. */
    @Override
    public List<Pickup> all() throws IOException {
        try (var reader = Files.newBufferedReader(file)) {
            List<Pickup> pickups = List.copyOf(gson.fromJson(reader, PICKUPS));
            if (pickups.stream().map(Pickup::id).distinct().count() != pickups.size()) {
                throw new IOException("Duplicate pickup IDs in " + file);
            }
            return pickups;
        } catch (NoSuchFileException missing) {
            return List.of();
        } catch (RuntimeException invalidData) {
            throw new IOException("Invalid pickup data in " + file, invalidData);
        }
    }

    /** Applies an edit while holding the writer lock, leaving the previous snapshot on failure. */
    @Override
    public void update(UnaryOperator<List<Pickup>> edit) throws IOException {
        Files.createDirectories(file.getParent());
        Path lockFile = file.resolveSibling(file.getFileName() + ".lock");
        try (var channel = FileChannel.open(lockFile, CREATE, WRITE); var lock = channel.tryLock()) {
            if (lock == null) {
                throw new IOException("Another collection update is in progress. Try again.");
            }
            replace(edit.apply(all()));
        } catch (OverlappingFileLockException busy) {
            throw new IOException("Another collection update is in progress. Try again.", busy);
        }
    }

    private void replace(List<Pickup> pickups) throws IOException {
        Path staged = Files.createTempFile(file.getParent(), "pickups-", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(staged)) {
                gson.toJson(pickups, PICKUPS.getType(), writer);
            }
            Files.move(staged, file, ATOMIC_MOVE, REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(staged);
        }
    }
}
