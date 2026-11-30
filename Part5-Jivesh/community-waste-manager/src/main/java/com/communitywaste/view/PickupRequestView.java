package com.communitywaste.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public final class PickupRequestView extends JFrame {
    private static final String HOME = "HOME";
    private static final String FORM = "FORM";
    private static final String RESULT = "RESULT";
    private static final String HISTORY = "HISTORY";
    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final JTextField residentNameField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JComboBox<String> materialBox = new JComboBox<>(new String[]{"PAPER", "PLASTIC", "GLASS", "METAL", "BULKY_WASTE"});
    private final JTextField pickupDateField = new JTextField("2026-12-01");
    private final JLabel resultTitle = new JLabel("", SwingConstants.CENTER);
    private final JTextArea resultDetails = new JTextArea();
    private final JTextArea historyDetails = new JTextArea();
    private final JLabel dashboardPoints = new JLabel("Reward points: 0", SwingConstants.CENTER);
    private final JLabel dashboardStatus = new JLabel("No pickup request submitted yet.", SwingConstants.CENTER);
    private final JButton submitButton = new JButton("Submit Pickup Request");
    private ActionListener demoAction = event -> { };

    public PickupRequestView() {
        super("Community Waste and Recycling Manager"); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setSize(720, 470); setLocationRelativeTo(null);
        screens.add(homeScreen(), HOME); screens.add(formScreen(), FORM); screens.add(resultScreen(), RESULT); screens.add(historyScreen(), HISTORY); add(screens); cards.show(screens, HOME);
    }
    private JPanel homeScreen() {
        JPanel panel = basePanel(); JLabel title = new JLabel("Community Waste & Recycling", SwingConstants.CENTER); title.setFont(new Font("SansSerif", Font.BOLD, 28)); title.setForeground(new Color(27, 94, 32));
        JLabel intro = new JLabel("<html><center>Schedule a waste pickup and earn reward points<br>for responsible recycling.</center></html>", SwingConstants.CENTER); intro.setFont(new Font("SansSerif", Font.PLAIN, 16)); dashboardPoints.setFont(new Font("SansSerif", Font.BOLD, 18)); dashboardPoints.setForeground(new Color(46, 125, 50)); dashboardStatus.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JButton start = new JButton("Create Pickup Request"); start.setFont(new Font("SansSerif", Font.BOLD, 16)); start.addActionListener(e -> cards.show(screens, FORM)); JButton history = new JButton("View API Response History"); history.addActionListener(e -> cards.show(screens, HISTORY)); JButton demo = new JButton("Run API Status Demonstration"); demo.addActionListener(e -> demoAction.actionPerformed(e));
        JPanel content = new JPanel(); content.setOpaque(false); content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS)); for (JComponent c : new JComponent[]{title,intro,dashboardPoints,dashboardStatus,start,history,demo}) c.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(title); content.add(Box.createVerticalStrut(18)); content.add(intro); content.add(Box.createVerticalStrut(22)); content.add(dashboardPoints); content.add(Box.createVerticalStrut(8)); content.add(dashboardStatus); content.add(Box.createVerticalStrut(30)); content.add(start); content.add(Box.createVerticalStrut(10)); content.add(history); content.add(Box.createVerticalStrut(10)); content.add(demo); panel.add(content, BorderLayout.CENTER); return panel;
    }
    private JPanel formScreen() {
        JPanel panel = basePanel(); JLabel heading = new JLabel("New Pickup Request"); heading.setFont(new Font("SansSerif", Font.BOLD, 24)); heading.setForeground(new Color(27, 94, 32)); JPanel form = new JPanel(new GridLayout(4, 2, 12, 12)); form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); form.setBackground(Color.WHITE); form.add(new JLabel("Resident name:")); form.add(residentNameField); form.add(new JLabel("Address:")); form.add(addressField); form.add(new JLabel("Waste type:")); form.add(materialBox); form.add(new JLabel("Pickup date (YYYY-MM-DD):")); form.add(pickupDateField);
        JButton back = new JButton("Back"); back.addActionListener(e -> cards.show(screens, HOME)); JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.setOpaque(false); actions.add(back); actions.add(submitButton); panel.add(heading, BorderLayout.NORTH); panel.add(form, BorderLayout.CENTER); panel.add(actions, BorderLayout.SOUTH); return panel;
    }
    private JPanel resultScreen() {
        JPanel panel = basePanel(); resultTitle.setFont(new Font("SansSerif", Font.BOLD, 26)); resultDetails.setEditable(false); resultDetails.setLineWrap(true); resultDetails.setWrapStyleWord(true); resultDetails.setFont(new Font("SansSerif", Font.PLAIN, 16)); resultDetails.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18)); JButton home = new JButton("Back to Dashboard"); home.addActionListener(e -> cards.show(screens, HOME)); JButton another = new JButton("Create Another Request"); another.addActionListener(e -> { clearForm(); cards.show(screens, FORM); }); JButton history = new JButton("View API History"); history.addActionListener(e -> cards.show(screens, HISTORY)); JPanel actions = new JPanel(); actions.setOpaque(false); actions.add(home); actions.add(another); actions.add(history); panel.add(resultTitle, BorderLayout.NORTH); panel.add(new JScrollPane(resultDetails), BorderLayout.CENTER); panel.add(actions, BorderLayout.SOUTH); return panel;
    }
    private JPanel historyScreen() {
        JPanel panel = basePanel(); JLabel heading = new JLabel("External API Response History", SwingConstants.CENTER); heading.setFont(new Font("SansSerif", Font.BOLD, 24)); heading.setForeground(new Color(27, 94, 32)); historyDetails.setEditable(false); historyDetails.setLineWrap(false); historyDetails.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13)); historyDetails.setText("No API responses recorded yet. Submit a request to create JSON history.\n"); JButton back = new JButton("Back to Dashboard"); back.addActionListener(e -> cards.show(screens, HOME)); JButton clear = new JButton("Clear History"); clear.addActionListener(e -> historyDetails.setText("History cleared.\n")); JPanel actions = new JPanel(); actions.setOpaque(false); actions.add(back); actions.add(clear); panel.add(heading, BorderLayout.NORTH); panel.add(new JScrollPane(historyDetails), BorderLayout.CENTER); panel.add(actions, BorderLayout.SOUTH); return panel;
    }
    private JPanel basePanel() { JPanel panel = new JPanel(new BorderLayout(18, 18)); panel.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36)); panel.setBackground(new Color(245, 250, 245)); return panel; }
    public String residentName() { return residentNameField.getText().trim(); } public String address() { return addressField.getText().trim(); } public String materialType() { return (String) materialBox.getSelectedItem(); } public String pickupDate() { return pickupDateField.getText().trim(); }
    public void setSubmitAction(ActionListener listener) { submitButton.addActionListener(listener); } public void setDemoAction(ActionListener listener) { demoAction = listener; }
    public void updateDashboard(int points, String status) { dashboardPoints.setText("Reward points: " + points); dashboardStatus.setText(status); }
    public void appendApiHistory(String json) { if (historyDetails.getText().startsWith("No API responses")) historyDetails.setText(""); historyDetails.append("----------------------------------------\n"); historyDetails.append(json); historyDetails.append("\n"); }
    public void showSuccess(String message) { showResult("Pickup Request Submitted", message, new Color(27, 94, 32)); } public void showError(String message) { showResult("Please Check Your Details", message, new Color(183, 28, 28)); }
    private void showResult(String title, String message, Color color) { resultTitle.setText(title); resultTitle.setForeground(color); resultDetails.setText(message); cards.show(screens, RESULT); }
    private void clearForm() { residentNameField.setText(""); addressField.setText(""); materialBox.setSelectedIndex(0); pickupDateField.setText("2026-12-01"); }
}
