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
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class ProfilePanel extends JPanel {
    private SavingsTrackerSwingApp mainApp;
    private final ApiClient apiClient;
    private JTextField usernameField;
    private JTextField emailField;
    private JTextField phoneField;

    // Modern color scheme (matching DashboardPanel)
    private static final Color PRIMARY_COLOR = new Color(25, 118, 210);
    private static final Color ACCENT_COLOR = new Color(41, 182, 246);
    private static final Color SUCCESS_COLOR = new Color(76, 175, 80);
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    
    // Fonts
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public ProfilePanel(SavingsTrackerSwingApp app, ApiClient apiClient) {
        this.mainApp = app;
        this.apiClient = apiClient;
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBackground(BACKGROUND_COLOR);

        initializeUIComponents();
    }

    private void initializeUIComponents() {
        // Top Navigation Panel
        add(createModernTopPanel(), BorderLayout.NORTH);

        // Main Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Profile Header
        JLabel titleLabel = createStyledLabel("Profile Settings", TITLE_FONT, TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(titleLabel, gbc);

        // Profile Card
        JPanel profileCard = createProfileCard();
        gbc.gridy = 1;
        gbc.weighty = 1.0;
        contentPanel.add(profileCard, gbc);

        // Statistics Card
        JPanel statsCard = createStatsCard();
        gbc.gridy = 2;
        contentPanel.add(statsCard, gbc);

        add(new JScrollPane(contentPanel), BorderLayout.CENTER);
    }

    private JPanel createModernTopPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);
        
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        navPanel.setBackground(BACKGROUND_COLOR);
        
        // Navigation buttons
        JButton dashboardBtn = createNavButton("Dashboard", false);
        JButton goalsBtn = createNavButton("Savings Goals", false);
        JButton achievementsBtn = createNavButton("Achievements", false);
        JButton profileBtn = createNavButton("Profile", true);

        profileBtn.setEnabled(false); // Current page
        dashboardBtn.addActionListener(e -> mainApp.showPanel("DASHBOARD"));
        goalsBtn.addActionListener(e -> mainApp.showPanel("SAVINGS_GOALS"));
        achievementsBtn.addActionListener(e -> mainApp.showPanel("ACHIEVEMENTS"));

        navPanel.add(dashboardBtn);
        navPanel.add(goalsBtn);
        navPanel.add(achievementsBtn);
        navPanel.add(profileBtn);

        panel.add(Box.createVerticalStrut(10));
        panel.add(navPanel);
        panel.add(Box.createVerticalStrut(20));

        return panel;
    }

    private JButton createNavButton(String text, boolean isActive) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(isActive ? ACCENT_COLOR : Color.DARK_GRAY);
        button.setBackground(CARD_COLOR);
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(isActive ? ACCENT_COLOR : Color.LIGHT_GRAY, 1, true),
            new EmptyBorder(8, 15, 8, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!isActive) {
                    button.setBackground(new Color(245, 245, 245));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!isActive) {
                    button.setBackground(CARD_COLOR);
                }
            }
        });
        
        return button;
    }

    private JPanel createProfileCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0, 0, 0, 20), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridwidth = 1;

        // Profile icon placeholder
        JLabel avatarLabel = new JLabel("👤");
        avatarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        avatarLabel.setForeground(TEXT_SECONDARY);
        avatarLabel.setBorder(new LineBorder(Color.LIGHT_GRAY, 1, true));
        avatarLabel.setPreferredSize(new Dimension(100, 100));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 3;
        card.add(avatarLabel, gbc);

        // Profile Fields
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(createFormField("Username", usernameField = new JTextField(20)), gbc);

        gbc.gridy = 1;
        card.add(createFormField("Email", emailField = new JTextField(20)), gbc);

        gbc.gridy = 2;
        card.add(createFormField("Phone", phoneField = new JTextField(20)), gbc);

        // Save Button
        JButton saveButton = new JButton("Save Changes");
        saveButton.setFont(BODY_FONT);
        saveButton.setBackground(PRIMARY_COLOR);
        saveButton.setForeground(Color.WHITE);
        saveButton.setBorder(new EmptyBorder(8, 15, 8, 15));
        gbc.gridy = 3;
        card.add(saveButton, gbc);

        return card;
    }

    private JPanel createFormField(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(CARD_COLOR);
        
        JLabel label = new JLabel(labelText);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT_SECONDARY);
        
        field.setFont(BODY_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(Color.LIGHT_GRAY, 1, true),
            new EmptyBorder(5, 8, 5, 8)
        ));
        
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createStatsCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0, 0, 0, 20), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Stats Header
        JLabel statsTitle = createStyledLabel("Your Statistics", HEADING_FONT, TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(statsTitle, gbc);

        // Stats Grid
        String[][] stats = {
            {"Total Savings", "$0"},
            {"Goals Completed", "0"},
            {"Current Streak", "0 days"},
            {"Achievements", "0"}
        };

        gbc.gridwidth = 1;
        for (int i = 0; i < stats.length; i++) {
            gbc.gridx = i % 2;
            gbc.gridy = (i / 2) + 1;
            card.add(createStatItem(stats[i][0], stats[i][1]), gbc);
        }

        return card;
    }

    private JPanel createStatItem(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(ACCENT_COLOR);

        JLabel descLabel = new JLabel(label);
        descLabel.setFont(BODY_FONT);
        descLabel.setForeground(TEXT_SECONDARY);

        panel.add(valueLabel, BorderLayout.NORTH);
        panel.add(descLabel, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createStyledLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public void loadUserProfile(String username, String email, String phone) {
        usernameField.setText(username);
        emailField.setText(email);
        phoneField.setText(phone);
    }
}