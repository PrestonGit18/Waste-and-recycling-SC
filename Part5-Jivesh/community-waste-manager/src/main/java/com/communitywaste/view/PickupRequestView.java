package com.communitywaste.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public final class PickupRequestView extends JFrame {
    private final JTextField residentNameField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JComboBox<String> materialBox = new JComboBox<>(new String[]{"PAPER", "PLASTIC", "GLASS", "METAL", "BULKY_WASTE"});
    private final JTextField pickupDateField = new JTextField("2026-12-01");
    private final JButton submitButton = new JButton("Submit Pickup Request");

    public PickupRequestView() {
        super("Community Waste and Recycling Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 330);
        setLocationRelativeTo(null);
        buildLayout();
    }

    private void buildLayout() {
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        form.add(new JLabel("Resident name:")); form.add(residentNameField);
        form.add(new JLabel("Address:")); form.add(addressField);
        form.add(new JLabel("Waste type:")); form.add(materialBox);
        form.add(new JLabel("Pickup date (YYYY-MM-DD):")); form.add(pickupDateField);
        form.add(new JLabel()); form.add(submitButton);
        add(form, BorderLayout.CENTER);
    }

    public String residentName() { return residentNameField.getText().trim(); }
    public String address() { return addressField.getText().trim(); }
    public String materialType() { return (String) materialBox.getSelectedItem(); }
    public String pickupDate() { return pickupDateField.getText().trim(); }
    public void setSubmitAction(ActionListener listener) { submitButton.addActionListener(listener); }
    public void showSuccess(String message) { JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE); }
    public void showError(String message) { JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE); }
}
