package com.financial.trading.frontend.view;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class OrderBookTable extends JTable {

    private final Color evenColor = Color.WHITE;

    private final Color oddColor =
            new Color(238, 243, 249);

    private final Color selectedColor =
            new Color(190, 215, 240);

    public OrderBookTable(
            javax.swing.table.TableModel model) {

        super(model);

        setRowHeight(30);

        setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        setShowGrid(true);

        setGridColor(new Color(220, 225, 230));

        setFillsViewportHeight(true);
    }

    @Override
    public Component prepareRenderer(
            TableCellRenderer renderer,
            int row,
            int column) {

        Component component = super.prepareRenderer(
                renderer, row, column
        );

        if (isRowSelected(row)) {

            component.setBackground(selectedColor);
            component.setForeground(Color.BLACK);

        } else {

            component.setBackground(
                    row % 2 == 0 ? evenColor : oddColor
            );

            component.setForeground(Color.BLACK);
        }

        return component;
    }
}
