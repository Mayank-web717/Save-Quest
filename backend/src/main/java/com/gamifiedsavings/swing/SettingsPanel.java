package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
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
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class SettingsPanel extends JPanel {
    private final SavingsTrackerApp mainApp;
    private final Color accentColor = new Color(70, 130, 180);
    private JPanel contentPanel;

    public SettingsPanel(SavingsTrackerApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        
        refresh();
    }
    
    public void refresh() {
        removeAll();
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 245, 250));
        headerPanel.setBorder(new EmptyBorder(20, 30, 10, 30));
        
        JLabel titleLabel = new JLabel("⚙️ Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(50, 50, 50));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(245, 245, 250));
        contentPanel.setBorder(new EmptyBorder(10, 30, 30, 30));
        
        // User Profile Section
        contentPanel.add(createUserProfileSection());
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Account Settings Section
        contentPanel.add(createAccountSection());
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // About Section
        contentPanel.add(createAboutSection());
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
        
        revalidate();
        repaint();
    }
    
    private JPanel createUserProfileSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Color.WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(20, 25, 20, 25)
        ));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        
        JLabel sectionTitle = new JLabel("👤 User Profile");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        section.add(sectionTitle, BorderLayout.NORTH);
        
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 0, 8, 20);
        
        com.gamifiedsavings.model.User user = mainApp.getCurrentUser();
        if (user != null) {
            addInfoRow(infoPanel, gbc, 0, "Username:", user.getUsername());
            addInfoRow(infoPanel, gbc, 1, "Email:", user.getEmail());
            addInfoRow(infoPanel, gbc, 2, "Total Points:", String.valueOf(user.getTotalPoints()));
            addInfoRow(infoPanel, gbc, 3, "Current Streak:", user.getCurrentStreak() + " days");
            addInfoRow(infoPanel, gbc, 4, "Longest Streak:", user.getLongestStreak() + " days");
        }
        
        section.add(infoPanel, BorderLayout.CENTER);
        
        return section;
    }
    
    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelComp.setForeground(new Color(100, 100, 100));
        panel.add(labelComp, gbc);
        
        gbc.gridx = 1;
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(valueComp, gbc);
    }
    
    private JPanel createAccountSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Color.WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(20, 25, 20, 25)
        ));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        
        JLabel sectionTitle = new JLabel("🔐 Account Settings");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        section.add(sectionTitle, BorderLayout.NORTH);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton changePasswordBtn = createStyledButton("Change Password", accentColor);
        JButton updateEmailBtn = createStyledButton("Update Email", new Color(76, 175, 80));
        
        buttonPanel.add(changePasswordBtn);
        buttonPanel.add(updateEmailBtn);
        
        section.add(buttonPanel, BorderLayout.CENTER);
        
        return section;
    }
    
    private JPanel createAboutSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Color.WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(20, 25, 20, 25)
        ));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        
        JLabel sectionTitle = new JLabel("ℹ️ About");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        section.add(sectionTitle, BorderLayout.NORTH);
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        
        JLabel appName = new JLabel("💰 Gamified Savings Tracker");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        appName.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel version = new JLabel("Version 1.0.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        version.setForeground(new Color(100, 100, 100));
        version.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel description = new JLabel("Track your savings goals and earn achievements!");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(new Color(120, 120, 120));
        description.setBorder(new EmptyBorder(10, 0, 0, 0));
        description.setAlignmentX(LEFT_ALIGNMENT);
        
        infoPanel.add(appName);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        infoPanel.add(version);
        infoPanel.add(description);
        
        section.add(infoPanel, BorderLayout.CENTER);
        
        return section;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
}