package com.financial.trading.frontend.view;

import com.financial.trading.frontend.model.TradeOrder;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class ModifyTradeDialog {

    public static TradeOrder showDialog(
            Component parent,
            TradeOrder existingTrade) {

        JTextField symbolField =
                new JTextField(existingTrade.getSymbol());

        JComboBox<String> orderTypeCombo =
                new JComboBox<>(new String[]{"BUY", "SELL"});

        orderTypeCombo.setSelectedItem(
                existingTrade.getOrderType()
        );

        JTextField quantityField =
                new JTextField(
                        String.valueOf(existingTrade.getQuantity())
                );

        JTextField priceField =
                new JTextField(
                        existingTrade.getPrice().toPlainString()
                );

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));

        panel.add(new JLabel("Symbol:"));
        panel.add(symbolField);

        panel.add(new JLabel("Order Type:"));
        panel.add(orderTypeCombo);

        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);

        panel.add(new JLabel("Price:"));
        panel.add(priceField);

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                    parent,
                    panel,
                    "Modify Trade Order",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            try {

                String symbol = symbolField.getText()
                        .trim().toUpperCase();

                String orderType =
                        (String) orderTypeCombo.getSelectedItem();

                int quantity = Integer.parseInt(
                        quantityField.getText().trim()
                );

                BigDecimal price = new BigDecimal(
                        priceField.getText().trim()
                );

                if (symbol.isBlank()) {
                    throw new IllegalArgumentException(
                            "Symbol cannot be empty."
                    );
                }

                if (quantity < 1 || quantity > 10000) {
                    throw new IllegalArgumentException(
                            "Quantity must be between 1 and 10000."
                    );
                }

                if (price.compareTo(
                        new BigDecimal("0.01")) < 0) {
                    throw new IllegalArgumentException(
                            "Price must be at least 0.01."
                    );
                }

                TradeOrder updatedTrade = new TradeOrder();

                updatedTrade.setSymbol(symbol);
                updatedTrade.setOrderType(orderType);
                updatedTrade.setQuantity(quantity);
                updatedTrade.setPrice(price);

                return updatedTrade;

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        parent,
                        "Please enter a valid quantity and price.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                );

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        parent,
                        ex.getMessage(),
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
