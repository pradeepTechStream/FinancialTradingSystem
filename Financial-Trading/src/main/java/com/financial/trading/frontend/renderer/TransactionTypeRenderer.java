package com.financial.trading.frontend.renderer;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class TransactionTypeRenderer
        extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        super.getTableCellRendererComponent(
                table, value, isSelected,
                hasFocus, row, column
        );

        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(getFont().deriveFont(Font.BOLD));

        if (!isSelected) {

            if ("BUY".equalsIgnoreCase(String.valueOf(value))) {
                setForeground(new Color(0, 140, 70));

            } else if ("SELL".equalsIgnoreCase(String.valueOf(value))) {
                setForeground(Color.RED);

            } else {
                setForeground(Color.BLACK);
            }

        } else {
            setForeground(Color.BLACK);
        }

        return this;
    }
}
