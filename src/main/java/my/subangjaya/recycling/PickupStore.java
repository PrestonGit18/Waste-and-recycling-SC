package my.subangjaya.recycling;

import java.io.IOException;
import java.util.List;
import java.util.function.UnaryOperator;

/** Stores complete snapshots and applies each edit to the latest committed snapshot. */
interface PickupStore {
    List<Pickup> all() throws IOException;

    void update(UnaryOperator<List<Pickup>> edit) throws IOException;
}
