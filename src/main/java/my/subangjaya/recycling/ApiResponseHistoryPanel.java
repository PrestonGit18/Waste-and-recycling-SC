package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Shows OpenStreetMap lookup attempts and their HTTP/API outcomes for this app session. */
final class ApiResponseHistoryPanel extends JPanel {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Clock clock;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] {"Time", "Search", "HTTP status", "Outcome", "Response"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    ApiResponseHistoryPanel(Clock clock) {
        super(new BorderLayout(8, 8));
        this.clock = Objects.requireNonNull(clock, "clock");
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        var table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        var clear = new JButton("Clear history");
        clear.addActionListener(event -> model.setRowCount(0));
        var controls = new JPanel(new BorderLayout());
        controls.add(clear, BorderLayout.EAST);
        add(controls, BorderLayout.SOUTH);
    }

    void record(String query, AddressLookup.LookupResult result) {
        Objects.requireNonNull(result, "result");
        String status = result.httpStatus() == 0 ? "N/A" : Integer.toString(result.httpStatus());
        model.insertRow(0, new Object[] {
                TIME_FORMAT.format(LocalDateTime.now(clock)),
                query == null || query.isBlank() ? "(empty)" : query.strip(),
                status,
                result.outcome().name(),
                result.message()
        });
    }
}
