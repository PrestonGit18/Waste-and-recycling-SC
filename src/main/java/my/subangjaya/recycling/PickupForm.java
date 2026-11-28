package my.subangjaya.recycling;

import java.awt.GridLayout;
import java.io.IOException;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** A two-column form with accessible labels and shared validation feedback. */
final class PickupForm extends JPanel {
    private static final int AUTO_ROWS = 0;
    private static final int COLUMNS = 2;
    private static final int GAP = 6;
    private final Consumer<String> feedback;

    PickupForm(Consumer<String> feedback) {
        super(new GridLayout(AUTO_ROWS, COLUMNS, GAP, GAP));
        this.feedback = feedback;
    }

    void field(String name, JComponent control) {
        var label = new JLabel(name);
        label.setLabelFor(control);
        add(label);
        add(control);
    }

    void action(String name, Task task) {
        var button = new JButton(name);
        button.addActionListener(event -> run(task));
        add(button);
    }

    private void run(Task task) {
        try {
            task.run();
        } catch (IOException | IllegalArgumentException | IllegalStateException problem) {
            feedback.accept(problem.getMessage());
        }
    }

    @FunctionalInterface
    interface Task {
        /** Performs the form action and propagates a storage or lookup error. */
        void run() throws IOException;
    }
}
