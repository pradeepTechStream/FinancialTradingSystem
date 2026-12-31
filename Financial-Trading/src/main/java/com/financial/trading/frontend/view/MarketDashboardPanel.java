package com.financial.trading.frontend.view;

import com.financial.trading.frontend.model.MarketPriceUpdate;
import com.financial.trading.frontend.table.MarketDataTableModel;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class MarketDashboardPanel extends JPanel {

    private final MarketDataTableModel tableModel =
            new MarketDataTableModel();

    private final JTable marketTable = new JTable(tableModel);

    private final JLabel connectionLabel =
            new JLabel("Market feed: Disconnected");

    private final JLabel lastUpdateLabel =
            new JLabel("Waiting for market updates...");

    public MarketDashboardPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel header = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Real-Time Market Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 20));

        connectionLabel.setForeground(Color.RED);

        header.add(title, BorderLayout.WEST);
        header.add(connectionLabel, BorderLayout.EAST);

        marketTable.setRowHeight(28);
        marketTable.setAutoCreateRowSorter(true);

        marketTable.getColumnModel()
                .getColumn(3)
                .setCellRenderer(new ChangeRenderer());

        marketTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(new ChangeRenderer());

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(lastUpdateLabel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(marketTable), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    public void updateMarketPrice(MarketPriceUpdate update) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(
                    () -> updateMarketPrice(update));
            return;
        }

        tableModel.updatePrice(update);
        lastUpdateLabel.setText(
                "Last update: " + update.timestamp());
    }

    public void setConnected(boolean connected) {

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(
                    () -> setConnected(connected));
            return;
        }

        connectionLabel.setText(
                connected
                        ? "Market feed: Connected"
                        : "Market feed: Disconnected"
        );

        connectionLabel.setForeground(
                connected ? new Color(0, 140, 0) : Color.RED
        );
    }

    private static class ChangeRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column) {

            Component component =
                    super.getTableCellRendererComponent(
                            table, value, selected,
                            focused, row, column);

            if (!selected && value != null) {

                try {
                    double change = Double.parseDouble(
                            value.toString().replace("%", ""));

                    if (change > 0) {
                        component.setForeground(
                                new Color(0, 140, 0));
                    } else if (change < 0) {
                        component.setForeground(Color.RED);
                    } else {
                        component.setForeground(Color.BLACK);
                    }

                } catch (NumberFormatException ignored) {
                    component.setForeground(Color.BLACK);
                }
            }

            return component;
        }
    }
}