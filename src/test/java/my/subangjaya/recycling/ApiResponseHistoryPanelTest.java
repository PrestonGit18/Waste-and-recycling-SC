package my.subangjaya.recycling;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiResponseHistoryPanelTest {
    @Test
    void recordsLookupTimeQueryStatusOutcomeAndResponse() {
        var clock = Clock.fixed(Instant.parse("2026-12-06T12:00:00Z"), ZoneOffset.UTC);
        var history = new ApiResponseHistoryPanel(clock);
        history.record("  Taylor Lakeside  ", new AddressLookup.LookupResult(
                AddressLookup.Outcome.FOUND,
                Optional.of("Taylor's University, Selangor"),
                200,
                "Address found: Taylor's University, Selangor"));

        var table = (JTable) ((JScrollPane) history.getComponent(0)).getViewport().getView();
        assertEquals(1, table.getRowCount());
        assertEquals("2026-12-06 12:00:00", table.getValueAt(0, 0));
        assertEquals("Taylor Lakeside", table.getValueAt(0, 1));
        assertEquals("200", table.getValueAt(0, 2));
        assertEquals("FOUND", table.getValueAt(0, 3));
        assertEquals("Address found: Taylor's University, Selangor", table.getValueAt(0, 4));
    }
}
