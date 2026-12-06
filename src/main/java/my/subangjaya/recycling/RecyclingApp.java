package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Clock;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/** Desktop entry point for the Community Waste and Recycling Manager pilot. */
public final class RecyclingApp {
    private static final int MARGIN = 12;
    private static final int WINDOW_WIDTH = 1040;
    private static final int WINDOW_HEIGHT = 460;
    private static final int STANDARD_MULTIPLIER = 1;

    private RecyclingApp() {}

    /**
     * Opens the desktop pilot with the current user's pickup file.
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(RecyclingApp::open);
    }

    private static void open() {
        var clock = Clock.systemUTC();
        var file = Path.of(System.getProperty("user.home"), ".community-recycling", "pickups.json");
        int multiplier = Integer.getInteger("recycling.campaignMultiplier", STANDARD_MULTIPLIER);
        var policy = new CampaignRewards(new MaterialRewards(), multiplier);
        var service = new PickupService(new JsonPickupStore(file), policy, clock);
        var endpoint = URI.create(System.getProperty("recycling.lookupEndpoint", AddressLookup.PUBLIC_ENDPOINT));
        var window = new JFrame("Community Waste and Recycling Manager");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setContentPane(content(service, new AddressLookup(endpoint, clock)));
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setLocationByPlatform(true);
        window.setVisible(true);
    }

    static JPanel content(PickupService service, AddressLookup lookup) {
        var status = new JLabel("Ready");
        var tabs = screens(service, lookup, status);
        var panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(MARGIN, MARGIN, MARGIN, MARGIN));
        panel.add(tabs, BorderLayout.CENTER);
        panel.add(status, BorderLayout.SOUTH);
        return panel;
    }

    private static JTabbedPane screens(PickupService service, AddressLookup lookup, JLabel status) {
        var tabs = new JTabbedPane();
        var receipt = new ReceiptPanel(() -> tabs.setSelectedIndex(tabs.indexOfTab("Collection records")));
        var collections = new CollectionPanel(service, status::setText, pickup -> {
            receipt.display(pickup);
            tabs.setEnabledAt(tabs.indexOfComponent(receipt), true);
            tabs.setSelectedComponent(receipt);
            status.setText("Receipt for booking " + pickup.id());
        });
        tabs.addTab("Resident", new BookingPanel(new BookingController(service), lookup, status::setText));
        tabs.addTab("Collection records", collections);
        tabs.addTab("Receipt", receipt);
        tabs.setEnabledAt(tabs.indexOfComponent(receipt), false);
        tabs.addChangeListener(event -> {
            if (tabs.getSelectedComponent() == collections) {
                refresh(collections, status);
            }
        });
        return tabs;
    }

    private static void refresh(CollectionPanel collections, JLabel status) {
        try {
            collections.refresh();
        } catch (IOException failure) {
            status.setText(failure.getMessage());
        }
    }
}
