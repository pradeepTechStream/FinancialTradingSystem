package com.financial.trading.frontend.view;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private final JTextField usernameField =
            new JTextField(20);

    private final JPasswordField passwordField =
            new JPasswordField(20);

    private final JButton loginButton =
            new JButton("Login");

    private final JLabel messageLabel =
            new JLabel(" ");

    public LoginPanel() {

        setLayout(new GridBagLayout());

        JPanel form = new JPanel(
                new GridLayout(3, 2, 10, 10)
        );

        form.setBorder(
                BorderFactory.createTitledBorder(
                        "Financial Trading System Login"
                )
        );

        form.add(new JLabel("Username:"));
        form.add(usernameField);

        form.add(new JLabel("Password:"));
        form.add(passwordField);

        form.add(new JLabel(""));
        form.add(loginButton);

        messageLabel.setForeground(Color.RED);

        JPanel container = new JPanel(
                new BorderLayout(5, 10)
        );

        container.add(form, BorderLayout.CENTER);
        container.add(messageLabel, BorderLayout.SOUTH);

        add(container);
    }

    public String getUsername() {
        return usernameField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public void addLoginListener(
            java.awt.event.ActionListener listener) {

        loginButton.addActionListener(listener);
    }

    public void setLoginEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
    }

    public void showMessage(String message) {
        messageLabel.setText(message);
    }
}
