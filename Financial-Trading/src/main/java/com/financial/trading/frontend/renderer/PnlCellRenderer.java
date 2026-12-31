package com.financial.trading.frontend.renderer;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;

public class PnlCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus,
                row, column);

        setHorizontalAlignment(SwingConstants.RIGHT);

        if (value instanceof BigDecimal amount) {
            setText(amount.toPlainString());

            if (!isSelected) {
                if (amount.compareTo(BigDecimal.ZERO) > 0) {
                    setForeground(new Color(0, 140, 70));
                } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
                    setForeground(Color.RED);
                } else {
                    setForeground(Color.BLACK);
                }
            }
        }

        return this;
    }
}
