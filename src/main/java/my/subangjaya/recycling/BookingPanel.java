package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.io.IOException;
import java.time.Clock;
import java.util.function.Consumer;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Resident booking and balance enquiries. */
final class BookingPanel extends JPanel {
    private final JTextField resident = new JTextField();
    private final JTextField address = new JTextField();
    private final JTextField notes = new JTextField();
    private final JComboBox<Material> material = new JComboBox<>(Material.values());
    private final PickupService service;
    private final Consumer<String> feedback;

    BookingPanel(PickupService service, AddressLookup lookup, Consumer<String> feedback) {
        this(service, lookup, feedback, new ApiResponseHistoryPanel(Clock.systemDefaultZone()));
    }

    BookingPanel(PickupService service, AddressLookup lookup, Consumer<String> feedback,
            ApiResponseHistoryPanel history) {
        super(new BorderLayout());
        this.service = service;
        this.feedback = feedback;
        var form = new PickupForm(feedback);
        form.field("Resident ID", resident);
        form.field("Collection address", address);
        form.field("Material or bulky item", material);
        form.field("Collection notes (optional)", notes);
        form.action("Book pickup", this::book);
        form.action("Show my points", () -> feedback.accept("Points balance: " + service.balance(resident.getText())));
        add(form, BorderLayout.NORTH);
        add(new LandmarkPanel(lookup, address::setText, feedback, history), BorderLayout.SOUTH);
    }

    private void book() throws IOException {
        var request = PickupRequest.builder(resident.getText(), address.getText(), (Material) material.getSelectedItem())
                .notes(notes.getText())
                .build();
        var id = service.book(request);
        feedback.accept("Booked pickup " + id);
        notes.setText("");
    }
}
