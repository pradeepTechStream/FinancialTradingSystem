package com.financial.trading.frontend.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TradeEntryPanel extends JPanel {

    private final JTextField symbolField = new JTextField(18);

    private final JComboBox<String> orderType =
            new JComboBox<>(new String[]{"BUY", "SELL"});

    private final JTextField quantityField = new JTextField(18);

    private final JTextField priceField = new JTextField(18);

    private final JButton submitButton =
            new JButton("Submit Order");

    private final JLabel messageLabel = new JLabel(" ");

    public TradeEntryPanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("New Trade Order");

        heading.setFont(new Font("Arial", Font.BOLD, 22));

        add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, "Stock Symbol", symbolField);

        addField(form, gbc, 1, "Order Type", orderType);

        addField(form, gbc, 2, "Quantity", quantityField);

        addField(form, gbc, 3, "Price", priceField);

        submitButton.setPreferredSize(new Dimension(150, 35));

        gbc.gridx = 1;
        gbc.gridy = 4;

        form.add(submitButton, gbc);

        messageLabel.setFont(new Font("Arial", Font.BOLD, 13));

        gbc.gridx = 1;
        gbc.gridy = 5;

        form.add(messageLabel, gbc);

        add(form, BorderLayout.CENTER);
    }

    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JComponent component) {

        gbc.gridx = 0;
        gbc.gridy = row;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;

        panel.add(component, gbc);
    }

    public String getSymbol() {
        return symbolField.getText().trim();
    }

    public String getOrderType() {
        return (String) orderType.getSelectedItem();
    }

    public String getQuantity() {
        return quantityField.getText().trim();
    }

    public String getPrice() {
        return priceField.getText().trim();
    }

    public void addSubmitListener(
            java.awt.event.ActionListener listener) {

        submitButton.addActionListener(listener);
    }

    public void setSubmitEnabled(boolean enabled) {
        submitButton.setEnabled(enabled);
    }

    public void showMessage(String message, boolean success) {

        messageLabel.setForeground(
                success ? new Color(0, 130, 70) : Color.RED
        );

        messageLabel.setText(message);
    }

    public void clearFields() {

        symbolField.setText("");
        quantityField.setText("");
        priceField.setText("");

        orderType.setSelectedIndex(0);
    }
}
