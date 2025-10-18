package com.gamifiedsavings.swing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import com.formdev.flatlaf.FlatLightLaf;

public class DashboardPanel extends JPanel {
    private SavingsTrackerSwingApp mainApp;
    private final ApiClient apiClient;
    private JLabel welcomeLabel;
    private JLabel pointsLabel;
    private JLabel levelLabel;
    private JPanel statsPanel;
    private JPanel goalsPanel;
    private ChartPanel savingsChartPanel;
    private ChartPanel progressChartPanel;

    // Modern color scheme
    private static final Color PRIMARY_COLOR = new Color(25, 118, 210);     // Material Blue
    private static final Color ACCENT_COLOR = new Color(41, 182, 246);      // Material Light Blue
    private static final Color SUCCESS_COLOR = new Color(76, 175, 80);      // Material Green
    private static final Color WARNING_COLOR = new Color(255, 152, 0);      // Material Orange
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245); // Light Gray
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);        // Dark Gray
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);   // Medium Gray
    
    // Fonts
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font CARD_VALUE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font CARD_LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    
    // Constructor
    public DashboardPanel(SavingsTrackerSwingApp app, ApiClient apiClient) {
        this.mainApp = app;
        this.apiClient = apiClient;
        FlatLightLaf.setup(); // Modern look and feel
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBackground(BACKGROUND_COLOR);

        // Initialize UI components
        initializeUIComponents();
        
        // Check for achievements
        checkAchievements();
    }

    private void checkAchievements() {
        // TODO: Add achievement checks based on user progress
        // For example:
        // - First login achievement
        // - Create first goal achievement
        // - Complete first goal achievement
        // - Reach saving streak achievements
    }

    private void initializeUIComponents() {
        // Create top panel with modern navigation
        JPanel topPanel = createModernTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Create main content panel with GridBagLayout for flexibility
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(contentPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;

        // Add welcome message
        welcomeLabel = createStyledLabel("Welcome to Your Dashboard", TITLE_FONT, TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        contentPanel.add(welcomeLabel, gbc);

        // Add stats panel
        statsPanel = createStatsPanel();
        gbc.gridy = 1;
        gbc.weighty = 0.4;
        contentPanel.add(statsPanel, gbc);

        // Add charts panel
        JPanel chartsPanel = createChartsPanel();
        gbc.gridy = 2;
        gbc.weighty = 0.6;
        contentPanel.add(chartsPanel, gbc);

        // Add logout button at bottom
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(CARD_LABEL_FONT);
        logoutButton.setBackground(CARD_COLOR);
        logoutButton.setForeground(TEXT_PRIMARY);
        logoutButton.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0, 0, 0, 20), 1, true),
            new EmptyBorder(8, 15, 8, 15)
        ));
        logoutButton.addActionListener(e -> handleLogout());
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(BACKGROUND_COLOR);
        bottomPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Initialize with neutral data; will refresh after login
        setWelcome("Welcome");
        setPoints(0);
    }

    private JPanel createModernTopPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND_COLOR);
        
        // Navigation panel
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        navPanel.setBackground(BACKGROUND_COLOR);
        
        // Create modern buttons
        JButton dashboardBtn = createNavButton("Dashboard", true);
        JButton goalsBtn = createNavButton("Savings Goals", false);
        JButton achievementsBtn = createNavButton("Achievements", false);
        JButton profileBtn = createNavButton("Profile", false);

        dashboardBtn.setEnabled(false); // Current page
        goalsBtn.addActionListener(e -> mainApp.showPanel("SAVINGS_GOALS"));
        achievementsBtn.addActionListener(e -> mainApp.showPanel("ACHIEVEMENTS"));
        profileBtn.addActionListener(e -> mainApp.showPanel("PROFILE"));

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
        
        // Hover effect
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

    public void setWelcome(String name) {
        if (welcomeLabel != null) {
            welcomeLabel.setText("Welcome, " + name);
        }
    }

    public void setPoints(int points) {
        if (pointsLabel != null) {
            pointsLabel.setText(String.valueOf(points));
        }
    }

    public void refreshFromServer() {
        try {
            org.json.JSONObject dashboard = apiClient.getDashboard();
            org.json.JSONObject user = dashboard.optJSONObject("user");
            if (user != null) {
                setWelcome(user.optString("firstName", user.optString("username", "User")));
                setPoints(user.optInt("totalPoints", 0));
            }
            // Future: update streak/goals using dashboard fields
        } catch (Exception ex) {
            // keep defaults if failed
        }
    }

    private JPanel createStatsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        JLabel titleLabel = createStyledLabel("Your Progress", HEADING_FONT, TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Create grid for stat cards
        JPanel statsGrid = new JPanel(new GridLayout(2, 2, 15, 15));
        statsGrid.setBackground(BACKGROUND_COLOR);

        // Create and initialize value labels
        pointsLabel = createStyledLabel("1,250", CARD_VALUE_FONT, ACCENT_COLOR);
        levelLabel = createStyledLabel("5", CARD_VALUE_FONT, SUCCESS_COLOR);
        
        // Create stat cards with different accent colors
        JPanel pointsCard = createStatCard("Total Points", pointsLabel, ACCENT_COLOR);
        JPanel levelCard = createStatCard("Current Level", levelLabel, SUCCESS_COLOR);
        JPanel streakCard = createStatCard("Saving Streak", "7 days", WARNING_COLOR);
        JPanel goalsCard = createStatCard("Active Goals", "3/5", PRIMARY_COLOR);

        // Add cards to grid
        statsGrid.add(pointsCard);
        statsGrid.add(levelCard);
        statsGrid.add(streakCard);
        statsGrid.add(goalsCard);
        
        mainPanel.add(statsGrid, BorderLayout.CENTER);

        return mainPanel;
    }

    private JLabel createStyledLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JPanel createStyledCard(String title, Component content) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_COLOR);
        
        // Card title
        JLabel titleLabel = createStyledLabel(title, HEADING_FONT, TEXT_PRIMARY);
        titleLabel.setBorder(new EmptyBorder(10, 15, 5, 15));
        card.add(titleLabel, BorderLayout.NORTH);
        
        // Card content
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(CARD_COLOR);
        contentPanel.setBorder(new EmptyBorder(5, 15, 15, 15));
        contentPanel.add(content, BorderLayout.CENTER);
        card.add(contentPanel, BorderLayout.CENTER);
        
        // Add shadow and border effects
        card.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(5, 5, 5, 5),
            BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0, 0, 0, 20), 1, true),
                new EmptyBorder(0, 0, 0, 0)
            )
        ));
        
        return card;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 5));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Title with icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        titlePanel.setBackground(CARD_COLOR);
        
        JLabel titleLabel = createStyledLabel(title, CARD_LABEL_FONT, TEXT_SECONDARY);
        titlePanel.add(titleLabel);

        // Value (using passed label)
        valueLabel.setFont(CARD_VALUE_FONT);
        valueLabel.setForeground(accentColor);

        card.add(titlePanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createStatCard(String title, String value, Color accentColor) {
        JLabel valueLabel = createStyledLabel(value, CARD_VALUE_FONT, accentColor);
        return createStatCard(title, valueLabel, accentColor);
    }

    private JPanel createChartsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Title section
        JLabel titleLabel = createStyledLabel("Performance Overview", HEADING_FONT, TEXT_PRIMARY);
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(BACKGROUND_COLOR);
        titlePanel.add(titleLabel, BorderLayout.WEST);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Charts container
        JPanel chartsContainer = new JPanel(new GridLayout(1, 2, 15, 0));
        chartsContainer.setBackground(BACKGROUND_COLOR);
        
        // Savings Progress Chart
        DefaultCategoryDataset savingsDataset = new DefaultCategoryDataset();
        savingsDataset.addValue(1000, "Savings", "Jan");
        savingsDataset.addValue(2200, "Savings", "Feb");
        savingsDataset.addValue(3100, "Savings", "Mar");
        savingsDataset.addValue(4500, "Savings", "Apr");
        savingsDataset.addValue(5200, "Savings", "May");
        savingsDataset.addValue(6100, "Savings", "Jun");
        
        JFreeChart savingsChart = ChartFactory.createLineChart(
            null, // No title, we'll use the card title instead
            "Month",
            "Amount ($)",
            savingsDataset
        );
        // Style the line chart
        savingsChart.setBackgroundPaint(CARD_COLOR);
        org.jfree.chart.plot.CategoryPlot plot = savingsChart.getCategoryPlot();
        plot.setBackgroundPaint(CARD_COLOR);
        plot.setRangeGridlinePaint(new Color(230, 230, 230));
        plot.setDomainGridlinePaint(new Color(230, 230, 230));
        plot.getRenderer().setSeriesPaint(0, ACCENT_COLOR);
        plot.getRenderer().setSeriesStroke(0, new BasicStroke(2.0f));

        // Style the axes
        plot.getDomainAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
        plot.getRangeAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
        plot.getDomainAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        plot.getRangeAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 12));
        
        savingsChartPanel = new ChartPanel(savingsChart);
        JPanel savingsCardPanel = createStyledCard("Monthly Savings", savingsChartPanel);
        
        // Goals Progress Pie Chart
        DefaultPieDataset<String> goalsDataset = new DefaultPieDataset<>();
        goalsDataset.setValue("Completed", 3.0);
        goalsDataset.setValue("In Progress", 2.0);
        goalsDataset.setValue("Not Started", 1.0);
        
        JFreeChart goalsChart = ChartFactory.createPieChart(
            "Goals Status",
            goalsDataset,
            true,
            true,
            false
        );
        // Style the pie chart
        goalsChart.setBackgroundPaint(CARD_COLOR);
        goalsChart.getPlot().setBackgroundPaint(CARD_COLOR);
        goalsChart.getTitle().setFont(HEADING_FONT);
        goalsChart.getTitle().setPaint(TEXT_PRIMARY);
        
        progressChartPanel = new ChartPanel(goalsChart);
        JPanel goalsCardPanel = createStyledCard("Goals Status", progressChartPanel);

        chartsContainer.add(savingsCardPanel);
        chartsContainer.add(goalsCardPanel);
        mainPanel.add(chartsContainer, BorderLayout.CENTER);
        
        return mainPanel;
    }

    private JPanel createGoalsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = createStyledLabel("Active Goals", HEADING_FONT, TEXT_PRIMARY);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Goals list
        JPanel goalsListPanel = new JPanel();
        goalsListPanel.setLayout(new BoxLayout(goalsListPanel, BoxLayout.Y_AXIS));
        goalsListPanel.setBackground(CARD_COLOR);
        goalsListPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Add dummy goals (replace with real data later)
        addGoalItem(goalsListPanel, "Save $500 by end of month");
        addGoalItem(goalsListPanel, "Reduce daily expenses by 20%");
        addGoalItem(goalsListPanel, "Create emergency fund");
        
        panel.add(goalsListPanel, BorderLayout.CENTER);
        return panel;
    }
    
    private void addGoalItem(JPanel container, String goalText) {
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setBackground(CARD_COLOR);
        itemPanel.setBorder(new EmptyBorder(5, 0, 5, 0));
        
        JLabel goalLabel = createStyledLabel(goalText, CARD_LABEL_FONT, TEXT_PRIMARY);
        itemPanel.add(goalLabel, BorderLayout.CENTER);
        
        container.add(itemPanel);
        container.add(Box.createVerticalStrut(10));
    }

    public void updateStats(String username, int points, int level) {
        welcomeLabel.setText("Welcome back, " + username + "!");
        pointsLabel.setText(String.valueOf(points));
        levelLabel.setText(String.valueOf(level));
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