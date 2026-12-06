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
        window.setContentPane(content(service, new AddressLookup(endpoint, clock), clock));
        window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        window.setLocationByPlatform(true);
        window.setVisible(true);
    }

    static JPanel content(PickupService service, AddressLookup lookup) {
        return content(service, lookup, Clock.systemDefaultZone());
    }

    static JPanel content(PickupService service, AddressLookup lookup, Clock clock) {
        var status = new JLabel("Ready");
        var collections = new CollectionPanel(service, status::setText);
        var history = new ApiResponseHistoryPanel(clock);
        var booking = new BookingPanel(service, lookup, status::setText, history);
        var managerTabs = new JTabbedPane();
        managerTabs.addTab("Resident", booking);
        managerTabs.addTab("Collection records", collections);
        managerTabs.addChangeListener(event -> {
            if (managerTabs.getSelectedComponent() == collections) {
                refresh(collections, status);
            }
        });
        var tabs = new JTabbedPane();
        tabs.addTab("Community Waste Manager", managerTabs);
        tabs.addTab("API response history", history);
        var panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(MARGIN, MARGIN, MARGIN, MARGIN));
        panel.add(tabs, BorderLayout.CENTER);
        panel.add(status, BorderLayout.SOUTH);
        return panel;
    }

    private static void refresh(CollectionPanel collections, JLabel status) {
        try {
            collections.refresh();
        } catch (IOException failure) {
            status.setText(failure.getMessage());
        }
    }
}
