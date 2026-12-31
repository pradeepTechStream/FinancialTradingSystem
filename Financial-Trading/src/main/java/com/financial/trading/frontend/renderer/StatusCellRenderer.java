package com.financial.trading.frontend.renderer;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class StatusCellRenderer extends DefaultTableCellRenderer {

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

        String status = value == null ? "" : value.toString();

        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(getFont().deriveFont(Font.BOLD));

        if (selected) {
            setForeground(Color.BLACK);
        } else {
            switch (status.toUpperCase()) {

                case "NEW" ->
                        setForeground(new Color(30, 100, 190));

                case "EXECUTED" ->
                        setForeground(new Color(0, 140, 70));

                case "REJECTED" ->
                        setForeground(new Color(190, 45, 45));

                case "CANCELLED" ->
                        setForeground(Color.GRAY);

                default ->
                        setForeground(Color.BLACK);
            }
        }

        return this;
    }
}
