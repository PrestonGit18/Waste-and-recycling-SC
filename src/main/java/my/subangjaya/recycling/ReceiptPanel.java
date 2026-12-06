package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Instant;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Read-only proof of a completed collection, populated from its stored receipt. */
final class ReceiptPanel extends JPanel {
    private static final int PADDING = 16;
    private final JPanel details = new JPanel(new GridLayout(0, 2, PADDING, 4));

    ReceiptPanel(Runnable back) {
        super(new BorderLayout(0, PADDING));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        var title = new JLabel("Collection receipt");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);
        add(details, BorderLayout.CENTER);
        var button = new JButton("Back to collection records");
        button.addActionListener(event -> back.run());
        var actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING));
        actions.add(button);
        add(actions, BorderLayout.SOUTH);
    }

    void display(Pickup pickup) {
        var receipt = pickup.receipt();
        details.removeAll();
        field("Booking reference", pickup.id());
        field("Resident ID", pickup.request().resident());
        field("Collection address", pickup.request().address());
        field("Material", pickup.request().material());
        field("Collector ID", receipt.collector());
        field("Collected (UTC)", Instant.ofEpochMilli(receipt.collectedAtMillis()));
        field("Measured weight (kg)", receipt.kilograms());
        field("Points awarded", receipt.points());
        details.revalidate();
        details.repaint();
    }

    private void field(String label, Object value) {
        details.add(new JLabel(label));
        var text = new JLabel(value.toString());
        text.putClientProperty("html.disable", true);
        details.add(text);
    }
}
