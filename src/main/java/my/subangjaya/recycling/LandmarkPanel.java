package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.time.Clock;
import java.util.Optional;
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
    private final AddressLookup lookup;
    private final Consumer<String> feedback;
    private final ApiResponseHistoryPanel history;
    private String selectedAddress;

    LandmarkPanel(AddressLookup lookup, Consumer<String> useAddress, Consumer<String> feedback) {
        this(lookup, useAddress, feedback, new ApiResponseHistoryPanel(Clock.systemDefaultZone()));
    }

    LandmarkPanel(AddressLookup lookup, Consumer<String> useAddress, Consumer<String> feedback,
            ApiResponseHistoryPanel history) {
        super(new BorderLayout());
        this.lookup = lookup;
        this.feedback = feedback;
        this.history = history;
        setBorder(BorderFactory.createTitledBorder("Optional public place lookup"));
        var form = new PickupForm(feedback);
        form.field("Public street or landmark", query);
        form.add(search);
        form.add(use);
        use.setEnabled(false);
        use.addActionListener(event -> {
            if (selectedAddress != null) {
                useAddress.accept(selectedAddress);
            }
        });
        search.addActionListener(event -> search());
        add(form, BorderLayout.NORTH);
        add(result, BorderLayout.CENTER);
        add(new JLabel("Map data © OpenStreetMap contributors · openstreetmap.org/copyright"), BorderLayout.SOUTH);
    }

    private void search() {
        String place = query.getText();
        search.setEnabled(false);
        use.setEnabled(false);
        selectedAddress = null;
        result.setText("Searching OpenStreetMap...");
        new SwingWorker<AddressLookup.LookupResult, Void>() {
            @Override
            protected AddressLookup.LookupResult doInBackground() throws Exception {
                return lookup.lookup(place);
            }

            @Override
            protected void done() {
                display(this, place);
            }
        }.execute();
    }

    private void display(SwingWorker<AddressLookup.LookupResult, Void> worker, String place) {
        search.setEnabled(true);
        try {
            AddressLookup.LookupResult lookupResult = worker.get();
            history.record(place, lookupResult);
            result.setText(lookupResult.message());
            selectedAddress = lookupResult.canUseAsAddress()
                    ? lookupResult.displayName().orElseThrow() : null;
            use.setEnabled(selectedAddress != null);
            feedback.accept(lookupResult.message());
        } catch (ExecutionException failure) {
            result.setText("Address lookup could not be completed. Enter the collection address manually.");
            history.record(place, new AddressLookup.LookupResult(AddressLookup.Outcome.UNAVAILABLE,
                    Optional.empty(), 0, result.getText()));
            feedback.accept(result.getText());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            result.setText("Address lookup was interrupted. Enter the collection address manually.");
            history.record(place, new AddressLookup.LookupResult(AddressLookup.Outcome.UNAVAILABLE,
                    Optional.empty(), 0, result.getText()));
            feedback.accept(result.getText());
        }
    }
}
