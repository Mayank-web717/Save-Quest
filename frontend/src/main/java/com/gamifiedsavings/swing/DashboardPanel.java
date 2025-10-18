package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class DashboardPanel extends JPanel {
    private SavingsTrackerSwingApp mainApp;
    private JLabel welcomeLabel;
    private JLabel pointsLabel;
    private JLabel levelLabel;
    private JPanel statsPanel;
    private JPanel goalsPanel;

    public DashboardPanel(SavingsTrackerSwingApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Create top panel with navigation
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Create main content panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Welcome section
        welcomeLabel = new JLabel("Welcome back!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        contentPanel.add(welcomeLabel, gbc);

        // Stats panel
        statsPanel = createStatsPanel();
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;
        contentPanel.add(statsPanel, gbc);

        // Goals panel
        goalsPanel = createGoalsPanel();
        gbc.gridx = 1;
        gbc.gridy = 1;
        contentPanel.add(goalsPanel, gbc);

        // Add content panel to center
        add(contentPanel, BorderLayout.CENTER);

        // Add logout button at bottom
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> handleLogout());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Initialize with dummy data (replace with real data later)
        updateStats("User", 1000, 5);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton dashboardBtn = new JButton("Dashboard");
        JButton goalsBtn = new JButton("Savings Goals");
        JButton achievementsBtn = new JButton("Achievements");

        dashboardBtn.setEnabled(false); // Current page
        goalsBtn.addActionListener(e -> mainApp.showPanel("SAVINGS_GOALS"));
        achievementsBtn.addActionListener(e -> mainApp.showPanel("ACHIEVEMENTS"));

        panel.add(dashboardBtn);
        panel.add(goalsBtn);
        panel.add(achievementsBtn);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Your Stats"));

        pointsLabel = new JLabel("Points: 0");
        levelLabel = new JLabel("Level: 1");

        panel.add(Box.createVerticalStrut(10));
        panel.add(pointsLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(levelLabel);
        panel.add(Box.createVerticalStrut(10));

        return panel;
    }

    private JPanel createGoalsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Active Goals"));

        // Add dummy goals (replace with real data later)
        panel.add(new JLabel("Save $500 by end of month"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Reduce daily expenses by 20%"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Create emergency fund"));

        return panel;
    }

    public void updateStats(String username, int points, int level) {
        welcomeLabel.setText("Welcome back, " + username + "!");
        pointsLabel.setText("Points: " + points);
        levelLabel.setText("Level: " + level);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            mainApp.showPanel("LOGIN");
        }
    }
}