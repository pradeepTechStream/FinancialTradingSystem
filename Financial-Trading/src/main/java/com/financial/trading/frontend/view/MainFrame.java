package com.financial.trading.frontend.view;

import com.financial.trading.frontend.Main;
import com.financial.trading.frontend.controller.MarketDashboardController;
import com.financial.trading.frontend.controller.TradeController;
import com.financial.trading.frontend.security.UserSession;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    JButton logoutButton = new JButton("Logout");
    OrderBookPanel orderBookPanel;
    JTabbedPane tabbedPane = new JTabbedPane();

    AuditPanel auditPanel;

    private MarketDashboardPanel marketDashboardPanel;

    private MarketDashboardController marketDashboardController;
    TradeController tradeController;
    public MainFrame(
            TradeEntryPanel tradeEntryPanel,
            OrderBookPanel orderBookPanel,
            PortfolioPanel portfolioPanel,
            TransactionPanel transactionPanel,
            AuditPanel auditPanel,
            TradeController tradeController) {
        this.orderBookPanel = orderBookPanel;
        this.auditPanel = auditPanel;
        this.tradeController = tradeController;

        marketDashboardPanel = new MarketDashboardPanel();

        /*marketDashboardController =
                new MarketDashboardController(marketDashboardPanel);
*/
        marketDashboardController =
                new MarketDashboardController(marketDashboardPanel,tradeController::loadPortfolio);


        setTitle("FINANCIAL TRADING SYSTEM-1");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        marketDashboardController.connect();
        logoutButton.addActionListener(event -> {

            UserSession.logout();

            dispose();

            // Return to the login screen.
            SwingUtilities.invokeLater(() -> {
                Main.showLoginScreen();
            });
        });



        tabbedPane.addTab("Trade Entry", tradeEntryPanel);
        tabbedPane.addTab("Order Book", orderBookPanel);
        tabbedPane.addTab("Portfolio", portfolioPanel);
        tabbedPane.addTab("Transaction History", transactionPanel);
        tabbedPane.addTab("Audit History", auditPanel);
        tabbedPane.addTab("Market Dashboard", marketDashboardPanel);
        configureRoleBasedTabs();

        add(logoutButton,BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private void configureRoleBasedTabs() {

        boolean isAdmin = UserSession.isAdmin();

        // Audit History tab
        int auditTabIndex = tabbedPane.indexOfComponent(auditPanel);

        if (auditTabIndex != -1) {
            tabbedPane.setEnabledAt(auditTabIndex, isAdmin);
        }
    }

    @Override
    public void dispose() {
        if (marketDashboardController != null) {
            marketDashboardController.disconnect();
        }
        super.dispose();
    }
}
