package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.io.IOException;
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
    private final BookingController controller;
    private final Consumer<String> feedback;

    BookingPanel(BookingController controller, AddressLookup lookup, Consumer<String> feedback) {
        super(new BorderLayout());
        this.controller = controller;
        this.feedback = feedback;
        var form = new PickupForm(feedback);
        form.field("Resident ID", resident);
        form.field("Collection address", address);
        form.field("Material or bulky item", material);
        form.field("Collection notes (optional)", notes);
        form.action("Book pickup", this::book);
        form.action("Show my points", () -> feedback.accept("Points balance: " + controller.balance(resident.getText())));
        add(form, BorderLayout.NORTH);
        add(new LandmarkPanel(lookup, address::setText, feedback), BorderLayout.SOUTH);
    }

    private void book() throws IOException {
        var id = controller.book(resident.getText(), address.getText(),
                (Material) material.getSelectedItem(), notes.getText());
        feedback.accept("Booked pickup " + id);
        notes.setText("");
    }
}
