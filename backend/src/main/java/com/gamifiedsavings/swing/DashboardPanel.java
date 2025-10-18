package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class DashboardPanel extends JPanel {
    private final SavingsTrackerApp mainApp;
    private final Color accentColor = new Color(70, 130, 180);
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 24);
    private final Font headerFont = new Font("Segoe UI", Font.BOLD, 18);
    private final Font textFont = new Font("Segoe UI", Font.PLAIN, 14);

    private JLabel welcomeLabel;
    private JPanel statsPanel;
    private ChartPanel savingsChartPanel;
    private ChartPanel goalsPieChartPanel;

    public DashboardPanel(SavingsTrackerApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Create components
        createWelcomeSection();
        createMainContent();
    }

    private void createWelcomeSection() {
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(Color.WHITE);
        welcomePanel.setBorder(createPanelBorder());

        String username = mainApp.getCurrentUser() != null ? mainApp.getCurrentUser().getUsername() : "User";
        welcomeLabel = new JLabel("Welcome back, " + username + "!");
        welcomeLabel.setFont(titleFont);
        welcomeLabel.setBorder(new EmptyBorder(15, 20, 15, 20));
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);

        add(welcomePanel, BorderLayout.NORTH);
    }

    private void createMainContent() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 245, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 15, 15);

        // Stats cards in top row
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 0.2;
        mainPanel.add(createStatsPanel(), gbc);

        // Charts in bottom row
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weighty = 0.8;
        mainPanel.add(createSavingsChart(), gbc);

        gbc.gridx = 1;
        mainPanel.add(createGoalsPieChart(), gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));
        panel.setOpaque(false);

        // Create stat cards
        panel.add(createStatCard("Total Savings", "$5,280", "↑ $420 this month", true));
        panel.add(createStatCard("Active Goals", "3", "2 nearly complete", true));
        panel.add(createStatCard("Achievements", "12", "Silver rank", false));
        panel.add(createStatCard("Saving Streak", "7 days", "Personal best: 15", true));

        return panel;
    }

    private JPanel createStatCard(String title, String value, String subtitle, boolean positive) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(createPanelBorder());

        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(textFont);
        titleLabel.setForeground(new Color(100, 100, 100));
        titleLabel.setBorder(new EmptyBorder(15, 15, 5, 15));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Value
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(headerFont);
        valueLabel.setForeground(accentColor);
        valueLabel.setBorder(new EmptyBorder(0, 15, 5, 15));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Subtitle
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(textFont);
        subtitleLabel.setForeground(positive ? new Color(40, 167, 69) : new Color(100, 100, 100));
        subtitleLabel.setBorder(new EmptyBorder(0, 15, 15, 15));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(valueLabel);
        card.add(subtitleLabel);

        return card;
    }

    private JPanel createSavingsChart() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(createPanelBorder());

        // Create chart title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Savings Progress");
        titleLabel.setFont(headerFont);
        titlePanel.add(titleLabel, BorderLayout.WEST);

        // Create sample data
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(1000, "Savings", "Jan");
        dataset.addValue(2200, "Savings", "Feb");
        dataset.addValue(3100, "Savings", "Mar");
        dataset.addValue(4500, "Savings", "Apr");
        dataset.addValue(5280, "Savings", "May");

        // Create chart
        JFreeChart chart = ChartFactory.createLineChart(
            null,                   // chart title
            "Month",               // x axis label
            "Amount ($)",          // y axis label
            dataset
        );

        // Customize chart
        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = (CategoryPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(230, 230, 230));
        plot.setDomainGridlinePaint(new Color(230, 230, 230));

        // Create chart panel
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);

        container.add(titlePanel, BorderLayout.NORTH);
        container.add(chartPanel, BorderLayout.CENTER);

        return container;
    }

    private JPanel createGoalsPieChart() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(createPanelBorder());

        // Create chart title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Goals Status");
        titleLabel.setFont(headerFont);
        titlePanel.add(titleLabel, BorderLayout.WEST);

        // Create sample data
        DefaultPieDataset dataset = new DefaultPieDataset();
        dataset.setValue("Completed", 2);
        dataset.setValue("In Progress", 3);
        dataset.setValue("Not Started", 1);

        // Create chart
        JFreeChart chart = ChartFactory.createPieChart(
            null,
            dataset,
            true,
            true,
            false
        );

        // Customize chart
        chart.setBackgroundPaint(Color.WHITE);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setSectionPaint("Completed", new Color(40, 167, 69));
        plot.setSectionPaint("In Progress", accentColor);
        plot.setSectionPaint("Not Started", new Color(200, 200, 200));

        // Create chart panel
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);

        container.add(titlePanel, BorderLayout.NORTH);
        container.add(chartPanel, BorderLayout.CENTER);

        return container;
    }

    private Border createPanelBorder() {
        return BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1, true),
            new EmptyBorder(0, 0, 0, 0)
        );
    }

    public void updateUserInfo(String username) {
        String displayName = username != null ? username : "User";
        welcomeLabel.setText("Welcome back, " + displayName + "!");
    }
}