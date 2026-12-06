package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Drives the same Swing content as RecyclingApp and optionally captures evidence of an assertion. */
final class IntegrationDesktop {
    private final JPanel panel;

    IntegrationDesktop(PickupService service, AddressLookup lookup) throws Exception {
        panel = onSwing(() -> RecyclingApp.content(service, lookup));
    }

    static <T> T onSwing(Callable<T> task) throws Exception {
        var future = new FutureTask<>(task);
        SwingUtilities.invokeAndWait(future);
        return future.get();
    }

    void click(String caption) throws Exception {
        onSwing(() -> { button(caption).doClick(0); return null; });
    }

    void enter(String name, String value) throws Exception {
        onSwing(() -> {
            var label = find(JLabel.class, item -> name.equals(item.getText()) && item.getLabelFor() != null);
            ((JTextField) label.getLabelFor()).setText(value);
            return null;
        });
    }

    void material(Material material) throws Exception {
        onSwing(() -> { find(JComboBox.class, item -> true).setSelectedItem(material); return null; });
    }

    void openFirstRecord() throws Exception {
        onSwing(() -> {
            var tabs = find(JTabbedPane.class, item -> true);
            tabs.setSelectedIndex(tabs.indexOfTab("Collection records"));
            find(JTable.class, item -> true).setRowSelectionInterval(0, 0);
            return null;
        });
    }

    String feedback() throws Exception {
        return onSwing(() -> ((JLabel) ((BorderLayout) panel.getLayout()).getLayoutComponent(BorderLayout.SOUTH)).getText());
    }

    boolean labelVisible(String text) throws Exception {
        return onSwing(() -> descendants(panel).filter(JLabel.class::isInstance).map(JLabel.class::cast)
                .anyMatch(label -> text.equals(label.getText()) && visibleInPanel(label)));
    }

    private boolean visibleInPanel(Component item) {
        return item == panel || (item.isVisible() && visibleInPanel(item.getParent()));
    }

    boolean enabled(String caption) throws Exception {
        return onSwing(() -> button(caption).isEnabled());
    }

    String receiptValue(String name) throws Exception {
        return onSwing(() -> {
            var receipt = find(ReceiptPanel.class, item -> true);
            var label = descendants(receipt).filter(JLabel.class::isInstance).map(JLabel.class::cast)
                    .filter(item -> name.equals(item.getText())).findFirst().orElseThrow();
            var siblings = Arrays.asList(label.getParent().getComponents());
            return ((JLabel) siblings.get(siblings.indexOf(label) + 1)).getText();
        });
    }

    String recordStatus() throws Exception {
        return onSwing(() -> {
            var table = find(JTable.class, item -> true);
            return table.getValueAt(0, table.getColumnModel().getColumnIndex("Status")).toString();
        });
    }

    void search(String name) throws Exception {
        enter("Public street or landmark", name);
        click("Find public place");
        long deadline = System.nanoTime() + java.time.Duration.ofSeconds(12).toNanos();
        while (!enabled("Find public place")) {
            if (System.nanoTime() >= deadline) throw new AssertionError("Search did not finish");
            Thread.sleep(15);
        }
    }

    void capture(String id) throws Exception {
        String destination = System.getProperty("recycling.evidenceDir");
        if (destination == null) return;
        onSwing(() -> {
            panel.setSize(880, 425);
            layout(panel);
            var image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
            var graphics = image.createGraphics();
            try { panel.printAll(graphics); } finally { graphics.dispose(); }
            var dir = Files.createDirectories(Path.of(destination));
            ImageIO.write(image, "png", dir.resolve(id + ".png").toFile());
            return null;
        });
    }

    private JButton button(String caption) {
        return find(JButton.class, button -> caption.equals(button.getText()));
    }

    private <T extends Component> T find(Class<T> type, Predicate<T> condition) {
        return descendants(panel).filter(type::isInstance).map(type::cast).filter(condition).findFirst().orElseThrow();
    }

    private static Stream<Component> descendants(Component component) {
        if (!(component instanceof Container parent)) return Stream.of(component);
        return Stream.concat(Stream.of(component), Arrays.stream(parent.getComponents()).flatMap(IntegrationDesktop::descendants));
    }

    private static void layout(Container parent) {
        parent.doLayout();
        for (Component c : parent.getComponents()) if (c instanceof Container child) layout(child);
    }
}
