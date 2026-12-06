package my.subangjaya.recycling;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Shows OpenStreetMap lookup attempts and their HTTP/API outcomes as formatted JSON. */
final class ApiResponseHistoryPanel extends JPanel {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Clock clock;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final List<HistoryEntry> entries = new ArrayList<>();
    private final JTextArea json = new JTextArea("[]");

    ApiResponseHistoryPanel(Clock clock) {
        super(new BorderLayout(8, 8));
        this.clock = Objects.requireNonNull(clock, "clock");
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        json.setEditable(false);
        json.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        json.setLineWrap(false);
        add(new JScrollPane(json), BorderLayout.CENTER);
        var clear = new JButton("Clear history");
        clear.addActionListener(event -> {
            entries.clear();
            refreshJson();
        });
        var controls = new JPanel(new BorderLayout());
        controls.add(clear, BorderLayout.EAST);
        add(controls, BorderLayout.SOUTH);
    }

    void record(String query, AddressLookup.LookupResult result) {
        Objects.requireNonNull(result, "result");
        entries.add(0, new HistoryEntry(
                TIME_FORMAT.format(LocalDateTime.now(clock)),
                query == null || query.isBlank() ? "(empty)" : query.strip(),
                result.httpStatus(),
                result.outcome().name(),
                result.message()));
        refreshJson();
    }

    private void refreshJson() {
        json.setText(gson.toJson(entries));
        json.setCaretPosition(0);
    }

    private record HistoryEntry(String time, String search, int httpStatus, String outcome, String response) {}
}
