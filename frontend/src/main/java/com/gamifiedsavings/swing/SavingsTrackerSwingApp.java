package com.gamifiedsavings.swing;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class SavingsTrackerSwingApp extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    public SavingsTrackerSwingApp() {
        setTitle("Savings Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize panels
        LoginPanel loginPanel = new LoginPanel(this);
        DashboardPanel dashboardPanel = new DashboardPanel(this);
        SavingsGoalsPanel savingsGoalsPanel = new SavingsGoalsPanel(this);
        AchievementsPanel achievementsPanel = new AchievementsPanel(this);

        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(dashboardPanel, "DASHBOARD");
        mainPanel.add(savingsGoalsPanel, "SAVINGS_GOALS");
        mainPanel.add(achievementsPanel, "ACHIEVEMENTS");

        add(mainPanel);

        // Show login panel by default
        cardLayout.show(mainPanel, "LOGIN");
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SavingsTrackerSwingApp app = new SavingsTrackerSwingApp();
            app.setVisible(true);
        });
    }
}