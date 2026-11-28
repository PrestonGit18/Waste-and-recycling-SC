package my.subangjaya.recycling;

import java.io.IOException;
import java.util.List;
import java.util.function.UnaryOperator;

/** Stores complete snapshots and applies each edit to the latest committed snapshot. */
interface PickupStore {
    /** Returns the currently committed bookings and collection receipts. */
    List<Pickup> all() throws IOException;

    /** Replaces the current snapshot with the result of applying the edit. */
    void update(UnaryOperator<List<Pickup>> edit) throws IOException;
}
