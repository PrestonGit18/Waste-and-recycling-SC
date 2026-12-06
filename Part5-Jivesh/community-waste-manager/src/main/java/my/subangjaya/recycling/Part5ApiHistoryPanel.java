package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/** Shows the address lookup result and a user-friendly API status summary. */
final class Part5ApiHistoryPanel extends JPanel {
    private final Part5Controller controller;
    private final JTextField query = new JTextField();
    private final JTextArea history = new JTextArea();
    private final JButton search = new JButton("Search Nominatim");

    Part5ApiHistoryPanel(Part5Controller controller) {
        super(new BorderLayout(8, 8));
        this.controller = controller;
        history.setEditable(false);
        history.setText("Search a public street or landmark in Subang Jaya.\n");
        search.addActionListener(this::search);
        JPanel controls = new JPanel(new BorderLayout(8, 8));
        controls.add(query, BorderLayout.CENTER);
        controls.add(search, BorderLayout.EAST);
        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(history), BorderLayout.CENTER);
    }

    private void search(ActionEvent event) {
        search.setEnabled(false);
        String value = query.getText();
        new SwingWorker<Part5Controller.AddressResult, Void>() {
            @Override
            protected Part5Controller.AddressResult doInBackground() {
                return controller.findPublicPlace(value);
            }

            @Override
            protected void done() {
                try {
                    append(get());
                } catch (Exception failure) {
                    history.append("Lookup failed. You can enter the address manually.\n");
                } finally {
                    search.setEnabled(true);
                }
            }
        }.execute();
    }

    private void append(Part5Controller.AddressResult result) {
        history.append("HTTP status: " + result.statusCode() + " (" + result.category() + ")\n");
        result.place().ifPresent(place -> history.append("Result: " + place + "\n"));
        history.append("Message: " + result.userMessage() + "\n\n");
    }
}
