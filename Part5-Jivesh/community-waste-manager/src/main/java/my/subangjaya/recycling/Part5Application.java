package my.subangjaya.recycling;

import java.awt.BorderLayout;
import java.net.URI;
import java.nio.file.Path;
import java.time.Clock;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/** Part 5 launch point, composed from the Part 4 system and its existing screens. */
public final class Part5Application {
    private static final int STANDARD_MULTIPLIER = 1;

    private Part5Application() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Part5Application::open);
    }

    private static void open() {
        var clock = Clock.systemUTC();
        var file = Path.of(System.getProperty("user.home"), ".community-recycling", "pickups.json");
        int multiplier = Integer.getInteger("recycling.campaignMultiplier", STANDARD_MULTIPLIER);
        var policy = new CampaignRewards(new MaterialRewards(), multiplier);
        var service = new PickupService(new JsonPickupStore(file), policy, clock);
        var endpoint = URI.create(System.getProperty("recycling.lookupEndpoint", AddressLookup.PUBLIC_ENDPOINT));
        var lookup = new AddressLookup(endpoint, clock);

        var status = new JLabel("Part 5 is using the Part 4 pickup and collection services.");
        var tabs = new JTabbedPane();
        tabs.addTab("Community Waste Manager", RecyclingApp.content(service, lookup));
        tabs.addTab("API response history", new Part5ApiHistoryPanel(new Part5Controller(service, lookup)));
        var panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(tabs, BorderLayout.CENTER);
        panel.add(status, BorderLayout.SOUTH);

        var frame = new JFrame("Community Waste and Recycling Manager - Part 5");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(panel);
        frame.setSize(1100, 520);
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
    }
}
