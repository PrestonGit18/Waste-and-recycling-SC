package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/** An optional, user-triggered public place search with manual address entry available. */
final class LandmarkPanel extends JPanel {
    private final JTextField query = new JTextField();
    private final JButton search = new JButton("Find public place");
    private final JButton use = new JButton("Use result as address");
    private final JLabel result = new JLabel(" ");
    private final JLabel response = new JLabel(" ");
    private final AddressLookup lookup;
    private final Consumer<String> feedback;

    LandmarkPanel(AddressLookup lookup, Consumer<String> useAddress, Consumer<String> feedback) {
        super(new BorderLayout());
        this.lookup = lookup;
        this.feedback = feedback;
        setBorder(BorderFactory.createTitledBorder("Optional public place lookup"));
        var form = new PickupForm(feedback);
        form.field("Public street or landmark", query);
        form.add(search);
        form.add(use);
        use.setEnabled(false);
        use.addActionListener(event -> useAddress.accept(result.getText()));
        search.addActionListener(event -> search());
        add(form, BorderLayout.NORTH);
        var answer = new JPanel(new java.awt.GridLayout(0, 1));
        result.putClientProperty("html.disable", true);
        answer.add(response);
        answer.add(result);
        add(answer, BorderLayout.CENTER);
        add(new JLabel("Map data © OpenStreetMap contributors · openstreetmap.org/copyright"), BorderLayout.SOUTH);
    }

    private void search() {
        String place = query.getText();
        response.setText("Searching…");
        result.setText(" ");
        search.setEnabled(false);
        use.setEnabled(false);
        new SwingWorker<AddressLookup.Result, Void>() {
            @Override
            protected AddressLookup.Result doInBackground() throws Exception {
                return lookup.search(place);
            }

            @Override
            protected void done() {
                display(this);
            }
        }.execute();
    }

    private void showResult(AddressLookup.Result answer) {
        String origin = answer.cached() ? "Cached result from this session" : "Nominatim search";
        response.setText(origin + " · HTTP " + answer.status()
                + (answer.displayName().isPresent() ? " · display_name" : " · no matches"));
        result.setText(answer.displayName().orElse("No matching public place. Enter the collection address above."));
        use.setEnabled(answer.displayName().isPresent());
        feedback.accept(answer.cached() ? "Showing the last result for this search." : "Address search complete.");
    }

    private void display(SwingWorker<AddressLookup.Result, Void> worker) {
        search.setEnabled(true);
        try {
            showResult(worker.get());
        } catch (ExecutionException failure) {
            result.setText(" ");
            response.setText("Lookup unsuccessful");
            var cause = failure.getCause();
            String message = cause instanceof java.io.IOException || cause instanceof IllegalArgumentException
                    ? cause.getMessage() : "Address lookup is unavailable. Enter the address manually.";
            feedback.accept(message);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
