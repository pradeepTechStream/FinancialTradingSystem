package com.financial.trading.frontend.renderer;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class AuditActionRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean selected,
            boolean focus,
            int row,
            int column) {

        super.getTableCellRendererComponent(
                table, value, selected, focus, row, column);

        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(getFont().deriveFont(Font.BOLD));

        if (value != null) {

            String action = String.valueOf(value);

            if (action.contains("CREATED")) {
                setForeground(new Color(30, 100, 190));

            } else if (action.contains("EXECUTED")) {
                setForeground(new Color(0, 140, 70));

            } else if (action.contains("CANCELLED")) {
                setForeground(Color.RED);

            } else if (action.contains("MODIFIED")) {

                setForeground(new Color(180, 120, 0));

            }else {
                setForeground(Color.BLACK);
            }
        } else {
            setForeground(Color.BLACK);
        }

        return this;
    }
}