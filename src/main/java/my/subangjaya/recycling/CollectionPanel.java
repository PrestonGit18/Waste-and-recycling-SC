package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Displays saved records and lets a collector complete the selected booking. */
final class CollectionPanel extends JPanel {
    private static final String[] COLUMNS = {"Resident", "Address", "Material", "Notes", "Status",
            "Collector", "Time (UTC)", "kg", "Points"};
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        /** Collection records can be changed only through the completion action. */
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField collector = new JTextField();
    private final JTextField weight = new JTextField();
    private final PickupService service;
    private final Consumer<String> feedback;
    private List<Pickup> rows = List.of();

    CollectionPanel(PickupService service, Consumer<String> feedback, Consumer<Pickup> showReceipt) {
        super(new BorderLayout());
        this.service = service;
        this.feedback = feedback;
        var form = new PickupForm(feedback);
        form.field("Collector ID", collector);
        form.field("Measured kg (bulky items may be 0)", weight);
        form.action("Complete selected pickup", this::complete);
        form.action("Refresh records", this::refresh);
        form.action("View receipt", () -> viewReceipt(showReceipt));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);
    }

    private void viewReceipt(Consumer<Pickup> showReceipt) {
        var pickup = selectedPickup("Select a completed pickup to view its receipt.");
        if (pickup.pending()) {
            throw new IllegalStateException("Complete this pickup before viewing its receipt.");
        }
        showReceipt.accept(pickup);
    }

    void refresh() throws IOException {
        rows = service.pickups();
        model.setRowCount(0);
        rows.forEach(pickup -> model.addRow(row(pickup)));
    }

    private Object[] row(Pickup pickup) {
        var request = pickup.request();
        var receipt = pickup.receipt();
        return new Object[]{request.resident(), request.address(), request.material(), request.notes(),
                pickup.pending() ? "Pending" : "Complete", receipt == null ? "" : receipt.collector(),
                receipt == null ? "" : Instant.ofEpochMilli(receipt.collectedAtMillis()),
                receipt == null ? "" : receipt.kilograms(), receipt == null ? "" : receipt.points()};
    }

    private void complete() throws IOException {
        var pickup = selectedPickup("Select a pickup to complete.");
        service.complete(pickup.id(), collector.getText(), measuredWeight());
        refresh();
        for (int row = 0; row < rows.size(); row++) {
            if (rows.get(row).id().equals(pickup.id())) {
                int viewRow = table.convertRowIndexToView(row);
                table.setRowSelectionInterval(viewRow, viewRow);
                break;
            }
        }
        feedback.accept("Collection recorded for " + pickup.request().resident() + ".");
    }

    private Pickup selectedPickup(String prompt) {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException(prompt);
        }
        return rows.get(table.convertRowIndexToModel(row));
    }

    private BigDecimal measuredWeight() {
        try {
            return new BigDecimal(weight.getText().strip());
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException("Enter a numeric weight in kilograms.", invalid);
        }
    }
}
