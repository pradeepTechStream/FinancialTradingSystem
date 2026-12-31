package com.financial.trading.frontend.renderer;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class OrderTypeCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean selected,
            boolean hasFocus,
            int row,
            int column) {

        super.getTableCellRendererComponent(
                table, value, selected, hasFocus, row, column
        );

        String type = value == null ? "" : value.toString();

        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(getFont().deriveFont(Font.BOLD));

        if (selected) {
            setForeground(Color.BLACK);
        } else if ("BUY".equalsIgnoreCase(type)) {
            setForeground(new Color(0, 130, 65));
        } else if ("SELL".equalsIgnoreCase(type)) {
            setForeground(new Color(190, 45, 45));
        } else {
            setForeground(Color.BLACK);
        }

        return this;
    }
}
