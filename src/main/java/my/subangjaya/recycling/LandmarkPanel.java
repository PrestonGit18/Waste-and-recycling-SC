package my.subangjaya.recycling;

import java.awt.BorderLayout;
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
        add(result, BorderLayout.CENTER);
        add(new JLabel("Map data © OpenStreetMap contributors · openstreetmap.org/copyright"), BorderLayout.SOUTH);
    }

    private void search() {
        String place = query.getText();
        search.setEnabled(false);
        use.setEnabled(false);
        new SwingWorker<Optional<String>, Void>() {
            @Override
            protected Optional<String> doInBackground() throws Exception {
                return lookup.search(place);
            }

            @Override
            protected void done() {
                display(this);
            }
        }.execute();
    }

    private void display(SwingWorker<Optional<String>, Void> worker) {
        search.setEnabled(true);
        try {
            Optional<String> match = worker.get();
            result.setText(match.orElse("No matching public place. Enter the collection address above."));
            use.setEnabled(match.isPresent());
        } catch (ExecutionException failure) {
            result.setText(" ");
            feedback.accept(failure.getCause().getMessage());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
