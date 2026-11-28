package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class PickupPanelsTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-12T10:00:00Z"), ZoneOffset.UTC);
    private static final String COMPLETE = "Complete selected pickup";
    private static final String WEIGHT = "Measured kg (bulky items may be 0)";
    @TempDir Path directory;
    private Path file;
    private PickupService service;
    private JPanel desktop;

    @BeforeEach
    void openEmptyStore() {
        file = directory.resolve("records.json");
        service = new PickupService(new JsonPickupStore(file), new MaterialRewards(), CLOCK);
    }

    @Test
    void book_manualAddress_savesRequestAndClearsNotes() throws Throwable {
        onDesktop(() -> {
            field("Resident ID").setText("R1");
            field("Collection address").setText("SS15");
            field("Collection notes (optional)").setText("Side gate");
            click("Book pickup");
            var saved = service.pickups().get(0);
            assertAll(() -> assertEquals("SS15", saved.request().address()),
                    () -> assertEquals("Side gate", saved.request().notes()),
                    () -> assertEquals("Booked pickup " + saved.id(), feedback()),
                    () -> assertEquals("", field("Collection notes (optional)").getText()));
        });
    }

    @Test
    void book_missingAddress_reportsErrorWithoutSaving() throws Throwable {
        onDesktop(() -> {
            field("Resident ID").setText("R1");
            click("Book pickup");
            assertEquals("Collection address is required.", feedback());
            assertTrue(service.pickups().isEmpty());
        });
    }

    @Test
    void balance_existingReceipt_displaysResidentPoints() throws Throwable {
        service.complete(seedPaper(), "C1", BigDecimal.ONE);
        onDesktop(() -> {
            field("Resident ID").setText("R1");
            click("Show my points");
            assertEquals("Points balance: 2", feedback());
        });
    }

    @Test
    void refresh_pendingBooking_showsReadOnlyRow() throws Throwable {
        seedPaper();
        onDesktop(() -> {
            JTable table = openRecords();
            assertAll(() -> assertEquals(1, table.getRowCount()),
                    () -> assertEquals("Pending", cell(table, "Status")),
                    () -> assertEquals("", cell(table, "Points")),
                    () -> assertFalse(table.isCellEditable(0, 0)));
        });
    }

    @Test
    void complete_noSelection_promptsForPickup() throws Throwable {
        seedPaper();
        onDesktop(() -> {
            openRecords();
            click(COMPLETE);
            assertEquals("Select a pickup to complete.", feedback());
            assertTrue(service.pickups().get(0).pending());
        });
    }

    @Test
    void complete_nonNumericWeight_preservesPendingRow() throws Throwable {
        seedPaper();
        onDesktop(() -> {
            openRecords().setRowSelectionInterval(0, 0);
            field("Collector ID").setText("C1");
            field(WEIGHT).setText("two");
            click(COMPLETE);
            assertEquals("Enter a numeric weight in kilograms.", feedback());
            assertTrue(service.pickups().get(0).pending());
        });
    }

    @Test
    void complete_selectedBooking_displaysVerifiedReceipt() throws Throwable {
        seedPaper();
        onDesktop(() -> {
            JTable table = openRecords();
            table.setRowSelectionInterval(0, 0);
            field("Collector ID").setText("C1");
            field(WEIGHT).setText(" 2.5 ");
            click(COMPLETE);
            assertAll(() -> assertEquals("Complete", cell(table, "Status")),
                    () -> assertEquals("C1", cell(table, "Collector")),
                    () -> assertEquals(CLOCK.instant(), cell(table, "Time (UTC)")),
                    () -> assertEquals(new BigDecimal("2.5"), cell(table, "kg")),
                    () -> assertEquals(5L, cell(table, "Points")),
                    () -> assertEquals("Collection recorded for R1.", feedback()));
        });
    }

    @Test
    void refresh_corruptSnapshot_displaysStorageError() throws Throwable {
        Files.writeString(file, "{broken");
        onDesktop(() -> {
            JTable table = openRecords();
            assertEquals("Invalid pickup data in " + file, feedback());
            assertEquals(0, table.getRowCount());
        });
    }

    private UUID seedPaper() throws IOException {
        return service.book(PickupRequest.builder("R1", "SS15", Material.PAPER).build());
    }

    private void onDesktop(PanelCheck check) throws Throwable {
        var task = new FutureTask<Void>(() -> {
            var lookup = new AddressLookup(URI.create("urn:offline"), CLOCK);
            desktop = RecyclingApp.content(service, lookup);
            check.run();
            return null;
        });
        SwingUtilities.invokeAndWait(task);
        try {
            task.get();
        } catch (ExecutionException failure) {
            throw failure.getCause();
        }
    }

    private JTable openRecords() {
        var tabs = find(JTabbedPane.class, pane -> pane.indexOfTab("Collection records") >= 0);
        tabs.setSelectedIndex(tabs.indexOfTab("Collection records"));
        return find(JTable.class, JTable::isVisible);
    }

    private static Object cell(JTable table, String column) {
        return table.getValueAt(0, table.getColumnModel().getColumnIndex(column));
    }

    private String feedback() {
        var layout = (BorderLayout) desktop.getLayout();
        return ((JLabel) layout.getLayoutComponent(BorderLayout.SOUTH)).getText();
    }

    private JTextField field(String caption) {
        return (JTextField) find(JLabel.class, label -> caption.equals(label.getText())).getLabelFor();
    }

    private void click(String caption) {
        find(JButton.class, button -> caption.equals(button.getText())).doClick(0);
    }

    private <T extends Component> T find(Class<T> type, Predicate<T> match) {
        return descendants(desktop).filter(type::isInstance).map(type::cast)
                .filter(match).findFirst().orElseThrow();
    }

    private static Stream<Component> descendants(Component component) {
        if (!(component instanceof Container container)) {
            return Stream.of(component);
        }
        return Stream.concat(Stream.of(component), Arrays.stream(container.getComponents())
                .flatMap(PickupPanelsTest::descendants));
    }

    @FunctionalInterface
    private interface PanelCheck {
        void run() throws Exception;
    }
}
