package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.service.DatabaseServiceLocator;
import com.gamifiedsavings.service.SavingsGoalServiceSwing;

public class StatisticsPanel extends JPanel {
    private final SavingsTrackerApp mainApp;
    private final Color accentColor = new Color(70, 130, 180);
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 24);
    private final Font headerFont = new Font("Segoe UI", Font.BOLD, 18);
    private final Font textFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final SavingsGoalServiceSwing goalService;

    public StatisticsPanel(SavingsTrackerApp app) {
        this.mainApp = app;
        this.goalService = DatabaseServiceLocator.getSavingsGoalService();
        setupUI();
        setupKeyboardShortcuts();
    }
    
    private void setupKeyboardShortcuts() {
        // F5 or Ctrl+R to refresh
        KeyboardShortcuts.addRefreshShortcut(this, this::refresh);
        KeyboardShortcuts.addF5RefreshShortcut(this, this::refresh);
        
        // Ctrl+E to export
        KeyboardShortcuts.addShortcut(this, java.awt.event.KeyEvent.VK_E, 
            java.awt.event.KeyEvent.CTRL_DOWN_MASK, "export", this::exportStatistics);
    }
    
    public void refresh() {
        removeAll();
        setupUI();
        revalidate();
        repaint();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 245, 250));
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel titleLabel = new JLabel("Statistics & Insights");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(accentColor);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Add export button
        JButton exportButton = createStyledButton("Export Data", new Color(70, 130, 180));
        exportButton.addActionListener(e -> exportStatistics());
        headerPanel.add(exportButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Main content with scroll
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(new Color(245, 245, 250));

        // Add overview cards
        mainContent.add(createOverviewSection());
        mainContent.add(Box.createRigidArea(new Dimension(0, 15)));

        // Add goals breakdown
        mainContent.add(createGoalsBreakdownSection());
        mainContent.add(Box.createRigidArea(new Dimension(0, 15)));

        // Add progress chart
        mainContent.add(createProgressChartSection());
        mainContent.add(Box.createRigidArea(new Dimension(0, 15)));

        // Add recent activity
        mainContent.add(createRecentActivitySection());

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(245, 245, 250));
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createOverviewSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(new Color(245, 245, 250));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel sectionTitle = new JLabel("Overview");
        sectionTitle.setFont(headerFont);
        sectionTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        section.add(sectionTitle, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsPanel.setBackground(new Color(245, 245, 250));

        User user = mainApp.getCurrentUser();
        if (user != null) {
            // Calculate statistics
            BigDecimal totalSaved = goalService.getTotalSavings(user);
            List<SavingsGoal> allGoals = goalService.getUserGoals(user);
            List<SavingsGoal> completedGoals = goalService.getCompletedGoals(user);
            List<SavingsGoal> activeGoals = goalService.getActiveGoals(user);

            BigDecimal totalTarget = allGoals.stream()
                .map(SavingsGoal::getTargetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            double overallProgress = totalTarget.compareTo(BigDecimal.ZERO) > 0
                ? totalSaved.divide(totalTarget, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;

            cardsPanel.add(createStatCard("Total Saved", 
                String.format("$%.2f", totalSaved), 
                "Across all goals", 
                new Color(40, 167, 69)));

            cardsPanel.add(createStatCard("Total Goals", 
                String.valueOf(allGoals.size()), 
                completedGoals.size() + " completed", 
                accentColor));

            cardsPanel.add(createStatCard("Active Goals", 
                String.valueOf(activeGoals.size()), 
                "In progress", 
                new Color(255, 152, 0)));

            cardsPanel.add(createStatCard("Overall Progress", 
                String.format("%.1f%%", overallProgress), 
                "Of total target", 
                new Color(156, 39, 176)));
        } else {
            cardsPanel.add(createStatCard("Total Saved", "$0.00", "No data", Color.GRAY));
            cardsPanel.add(createStatCard("Total Goals", "0", "No goals", Color.GRAY));
            cardsPanel.add(createStatCard("Active Goals", "0", "No active goals", Color.GRAY));
            cardsPanel.add(createStatCard("Overall Progress", "0%", "No progress", Color.GRAY));
        }

        section.add(cardsPanel, BorderLayout.CENTER);
        return section;
    }

    private JPanel createGoalsBreakdownSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Color.WHITE);
        section.setBorder(createPanelBorder());
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        JLabel sectionTitle = new JLabel("Goals Breakdown");
        sectionTitle.setFont(headerFont);
        sectionTitle.setBorder(new EmptyBorder(15, 15, 15, 15));
        section.add(sectionTitle, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(0, 15, 15, 15));

        User user = mainApp.getCurrentUser();
        if (user != null) {
            List<SavingsGoal> goals = goalService.getUserGoals(user);
            
            if (goals.isEmpty()) {
                JLabel noDataLabel = new JLabel("No goals yet. Create your first goal!");
                noDataLabel.setFont(textFont);
                noDataLabel.setForeground(Color.GRAY);
                noDataLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                contentPanel.add(noDataLabel);
            } else {
                for (SavingsGoal goal : goals) {
                    contentPanel.add(createGoalProgressBar(goal));
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                }
            }
        }

        section.add(contentPanel, BorderLayout.CENTER);
        return section;
    }

    private JPanel createGoalProgressBar(SavingsGoal goal) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        // Goal name and amount
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(goal.getGoalName());
        nameLabel.setFont(textFont.deriveFont(Font.BOLD));
        infoPanel.add(nameLabel, BorderLayout.WEST);

        JLabel amountLabel = new JLabel(String.format("$%.2f / $%.2f", 
            goal.getCurrentAmount(), goal.getTargetAmount()));
        amountLabel.setFont(textFont);
        amountLabel.setForeground(Color.GRAY);
        infoPanel.add(amountLabel, BorderLayout.EAST);

        panel.add(infoPanel, BorderLayout.NORTH);

        // Progress bar
        JPanel progressPanel = new JPanel(new BorderLayout());
        progressPanel.setBackground(Color.WHITE);
        progressPanel.setPreferredSize(new Dimension(0, 20));

        int progress = goal.getProgressPercentage().intValue();
        javax.swing.JProgressBar progressBar = new javax.swing.JProgressBar(0, 100);
        progressBar.setValue(progress);
        progressBar.setStringPainted(true);
        progressBar.setString(progress + "%");
        progressBar.setForeground(accentColor);

        progressPanel.add(progressBar, BorderLayout.CENTER);
        panel.add(progressPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createProgressChartSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Color.WHITE);
        section.setBorder(createPanelBorder());
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));

        JLabel sectionTitle = new JLabel("Savings Trend");
        sectionTitle.setFont(headerFont);
        sectionTitle.setBorder(new EmptyBorder(15, 15, 15, 15));
        section.add(sectionTitle, BorderLayout.NORTH);

        // Create dataset
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        User user = mainApp.getCurrentUser();
        if (user != null) {
            List<SavingsGoal> goals = goalService.getUserGoals(user);
            
            // Sample data - in a real app, you'd track this over time
            for (int i = 0; i < 6; i++) {
                String month = LocalDate.now().minusMonths(5 - i)
                    .format(DateTimeFormatter.ofPattern("MMM"));
                
                final int monthIndex = i;
                BigDecimal monthTotal = goals.stream()
                    .map(g -> g.getCurrentAmount().multiply(BigDecimal.valueOf((monthIndex + 1) / 6.0)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                dataset.addValue(monthTotal.doubleValue(), "Savings", month);
            }
        }

        // Create chart
        JFreeChart chart = ChartFactory.createBarChart(
            null,
            "Month",
            "Amount ($)",
            dataset,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        );

        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(230, 230, 230));
        plot.getRenderer().setSeriesPaint(0, accentColor);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setPreferredSize(new Dimension(0, 300));

        section.add(chartPanel, BorderLayout.CENTER);
        return section;
    }

    private JPanel createRecentActivitySection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Color.WHITE);
        section.setBorder(createPanelBorder());
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        JLabel sectionTitle = new JLabel("Recent Activity");
        sectionTitle.setFont(headerFont);
        sectionTitle.setBorder(new EmptyBorder(15, 15, 15, 15));
        section.add(sectionTitle, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(0, 15, 15, 15));

        User user = mainApp.getCurrentUser();
        if (user != null) {
            List<SavingsGoal> goals = goalService.getUserGoals(user);
            
            if (goals.isEmpty()) {
                JLabel noDataLabel = new JLabel("No activity yet");
                noDataLabel.setFont(textFont);
                noDataLabel.setForeground(Color.GRAY);
                contentPanel.add(noDataLabel);
            } else {
                // Show recent goals
                int count = 0;
                for (SavingsGoal goal : goals) {
                    if (count >= 5) break;
                    contentPanel.add(createActivityItem(goal));
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                    count++;
                }
            }
        }

        section.add(contentPanel, BorderLayout.CENTER);
        return section;
    }

    private JPanel createActivityItem(SavingsGoal goal) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel iconLabel = new JLabel("💰");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        panel.add(iconLabel, BorderLayout.WEST);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(goal.getGoalName());
        nameLabel.setFont(textFont.deriveFont(Font.BOLD));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detailLabel = new JLabel(String.format("$%.2f saved • %s", 
            goal.getCurrentAmount(), 
            goal.getStatus().toString()));
        detailLabel.setFont(textFont.deriveFont(12f));
        detailLabel.setForeground(Color.GRAY);
        detailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoPanel.add(nameLabel);
        infoPanel.add(detailLabel);

        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(String title, String value, String subtitle, Color valueColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(createPanelBorder());

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(textFont);
        titleLabel.setForeground(new Color(100, 100, 100));
        titleLabel.setBorder(new EmptyBorder(15, 15, 5, 15));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(headerFont.deriveFont(22f));
        valueLabel.setForeground(valueColor);
        valueLabel.setBorder(new EmptyBorder(0, 15, 5, 15));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(textFont.deriveFont(12f));
        subtitleLabel.setForeground(new Color(150, 150, 150));
        subtitleLabel.setBorder(new EmptyBorder(0, 15, 15, 15));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(valueLabel);
        card.add(subtitleLabel);

        return card;
    }

    private javax.swing.border.Border createPanelBorder() {
        return BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1, true),
            new EmptyBorder(0, 0, 0, 0)
        );
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 35));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void exportStatistics() {
        User user = mainApp.getCurrentUser();
        if (user == null) {
            NotificationManager.showWarning(
                SwingUtilities.getWindowAncestor(this),
                "No user data to export"
            );
            return;
        }
        
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Savings Tracker Statistics ===\n\n");
            sb.append("User: ").append(user.getUsername()).append("\n");
            sb.append("Export Date: ").append(LocalDate.now()).append("\n\n");
            
            // Overall stats
            BigDecimal totalSaved = goalService.getTotalSavings(user);
            List<SavingsGoal> allGoals = goalService.getUserGoals(user);
            List<SavingsGoal> completedGoals = goalService.getCompletedGoals(user);
            
            sb.append("--- Overall Statistics ---\n");
            sb.append("Total Saved: $").append(String.format("%.2f", totalSaved)).append("\n");
            sb.append("Total Goals: ").append(allGoals.size()).append("\n");
            sb.append("Completed Goals: ").append(completedGoals.size()).append("\n");
            sb.append("Active Goals: ").append(goalService.getActiveGoals(user).size()).append("\n");
            sb.append("Total Points: ").append(user.getTotalPoints()).append("\n");
            sb.append("Current Streak: ").append(user.getCurrentStreak()).append(" days\n");
            sb.append("Longest Streak: ").append(user.getLongestStreak()).append(" days\n\n");
            
            // Goals breakdown
            sb.append("--- Goals Breakdown ---\n");
            for (SavingsGoal goal : allGoals) {
                sb.append("\nGoal: ").append(goal.getGoalName()).append("\n");
                sb.append("  Status: ").append(goal.getStatus()).append("\n");
                sb.append("  Current: $").append(String.format("%.2f", goal.getCurrentAmount())).append("\n");
                sb.append("  Target: $").append(String.format("%.2f", goal.getTargetAmount())).append("\n");
                sb.append("  Progress: ").append(goal.getProgressPercentage()).append("%\n");
                sb.append("  Target Date: ").append(goal.getTargetDate()).append("\n");
            }
            
            // Copy to clipboard
            java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(sb.toString());
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
            
            NotificationManager.showSuccess(
                SwingUtilities.getWindowAncestor(this),
                "Statistics copied to clipboard!"
            );
        } catch (Exception ex) {
            NotificationManager.showError(
                SwingUtilities.getWindowAncestor(this),
                "Error exporting statistics: " + ex.getMessage()
            );
        }
    }
}
