package com.financial.trading.frontend.controller;

import com.financial.trading.frontend.model.MarketPriceUpdate;
import com.financial.trading.frontend.service.MarketWebSocketClient;
import com.financial.trading.frontend.view.MarketDashboardPanel;

import javax.swing.*;
import java.net.http.WebSocket;

public class MarketDashboardController {

    private final MarketDashboardPanel dashboardPanel;
    private final MarketWebSocketClient webSocketClient;

    private javax.swing.Timer portfolioRefreshTimer;


    public void connect() {
        webSocketClient.connect();
    }

    private void onMarketPriceReceived(
            MarketPriceUpdate update) {

        dashboardPanel.updateMarketPrice(update);
        dashboardPanel.setConnected(true);
    }

    public void disconnect() {
        webSocketClient.disconnect();
        dashboardPanel.setConnected(false);
    }

    public MarketDashboardController(
            MarketDashboardPanel dashboardPanel,
            Runnable refreshPortfolio) {

        this.dashboardPanel = dashboardPanel;

        // Refresh portfolio once after a burst of price updates.
        this.portfolioRefreshTimer = new Timer(
                1000,
                event -> refreshPortfolio.run()
        );

        portfolioRefreshTimer.setRepeats(false);

        this.webSocketClient = new MarketWebSocketClient(

                // Market price received
                update -> {
                    dashboardPanel.updateMarketPrice(update);

                    SwingUtilities.invokeLater(
                            () -> portfolioRefreshTimer.restart()
                    );
                },

                // WebSocket connection status
                connected -> {
                    dashboardPanel.setConnected(connected);
                }
        );

    }

}