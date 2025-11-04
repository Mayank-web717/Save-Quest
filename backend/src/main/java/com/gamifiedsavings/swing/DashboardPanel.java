package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BoxLayout;

import javax.swing.BorderFactory;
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

import com.gamifiedsavings.model.User;
import com.gamifiedsavings.swing.SavingsTrackerApp;

public class DashboardPanel extends JPanel {
    private final SavingsTrackerApp mainApp;
    private final Color accentColor = new Color(70, 130, 180);
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 24);
    private final Font headerFont = new Font("Segoe UI", Font.BOLD, 18);
    private final Font textFont = new Font("Segoe UI", Font.PLAIN, 14);

    private JLabel welcomeLabel;

    public DashboardPanel(SavingsTrackerApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Initialize components
        refresh();
        setupKeyboardShortcuts();
    }
    
    private void setupKeyboardShortcuts() {
        // F5 or Ctrl+R to refresh
        KeyboardShortcuts.addRefreshShortcut(this, this::refresh);
        KeyboardShortcuts.addF5RefreshShortcut(this, this::refresh);
    }
    
    public void refresh() {
        try {
            // Remove all components
            removeAll();
            
            // Create a wrapper panel with BorderLayout
            JPanel wrapperPanel = new JPanel(new BorderLayout());
            wrapperPanel.setBackground(getBackground());
            
            // Recreate the welcome section with updated user data
            JPanel welcomeSection = createWelcomeSection();
            wrapperPanel.add(welcomeSection, BorderLayout.NORTH);
            
            // Recreate the main content area
            JPanel mainContent = createMainContent();
            wrapperPanel.add(mainContent, BorderLayout.CENTER);
            
            // Add wrapper panel to the main panel
            add(wrapperPanel, BorderLayout.CENTER);
            
            // Force UI update
            revalidate();
            repaint();
            
            // Log the refresh
            com.gamifiedsavings.model.User user = mainApp.getCurrentUser();
            if (user != null) {
                System.out.println("Dashboard UI refreshed for user: " + user.getUsername() + 
                    " | Points: " + user.getTotalPoints() + 
                    " | Goals: " + (user.getSavingsGoals() != null ? user.getSavingsGoals().size() : 0) +
                    " | Achievements: " + (user.getAchievements() != null ? user.getAchievements().size() : 0));
            }
        } catch (Exception e) {
            System.err.println("Error refreshing dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private JPanel createWelcomeSection() {
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(accentColor);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        com.gamifiedsavings.model.User user = mainApp.getCurrentUser();
        String username = user != null ? user.getUsername() : "User";
        String welcomeText = "Welcome back, " + username + "!";
        
        // Create welcome label with better styling
        welcomeLabel = new JLabel(welcomeText);
        welcomeLabel.setFont(titleFont.deriveFont(28f));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        // Add some decorative elements
        JPanel contentPanel = new JPanel(new BorderLayout(10, 0));
        contentPanel.setOpaque(false);
        
        // Add a decorative icon
        JLabel iconLabel = new JLabel("👋");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setBorder(new EmptyBorder(0, 0, 0, 15));
        
        // Add welcome message and icon to content panel
        contentPanel.add(iconLabel, BorderLayout.WEST);
        contentPanel.add(welcomeLabel, BorderLayout.CENTER);
        
        // Add content to main panel
        welcomePanel.add(contentPanel, BorderLayout.CENTER);
        
        // Add some bottom margin
        welcomePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 0, 10, 0),
            BorderFactory.createLineBorder(new Color(60, 120, 170), 1, true)
        ));

        return welcomePanel;
    }

    private JPanel createMainContent() {
        JPanel mainContentPanel = new JPanel(new GridBagLayout());
        mainContentPanel.setBackground(new Color(245, 245, 250));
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
        mainContentPanel.add(createStatsPanel(), gbc);

        // Quick actions in middle row
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 0.15;
        mainContentPanel.add(createQuickActionsPanel(), gbc);

        // Charts in bottom row
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weighty = 0.65;
        mainContentPanel.add(createSavingsChart(), gbc);

        gbc.gridx = 1;
        mainContentPanel.add(createGoalsPieChart(), gbc);
        
        return mainContentPanel;
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);

        // Get current user data
        com.gamifiedsavings.model.User user = mainApp.getCurrentUser();
        
        // Format user data
        String totalPoints = user != null ? String.valueOf(user.getTotalPoints()) : "0";
        String currentStreak = user != null ? user.getCurrentStreak() + " days" : "0 days";
        String longestStreak = user != null ? "Best: " + user.getLongestStreak() + " days" : "Best: 0 days";
        
        // Get user achievements count
        int achievementCount = 0;
        if (user != null && user.getAchievements() != null) {
            achievementCount = user.getAchievements().size();
        }
        
        // Get active savings goals count (not completed)
        int activeGoals = 0;
        if (user != null && user.getSavingsGoals() != null) {
            activeGoals = (int) user.getSavingsGoals().stream()
                .filter(goal -> goal.getStatus() == com.gamifiedsavings.model.SavingsGoal.GoalStatus.ACTIVE)
                .count();
        }

        // Create stat cards with actual user data
        statsPanel.add(createStatCard("Total Points", totalPoints, "Earn more to level up!", true));
        statsPanel.add(createStatCard("Current Streak", currentStreak, longestStreak, true));
        statsPanel.add(createStatCard("Active Goals", String.valueOf(activeGoals), 
            activeGoals > 0 ? "Keep it up!" : "Add a new goal", true));
        statsPanel.add(createStatCard("Achievements", String.valueOf(achievementCount), 
            achievementCount > 0 ? "Great job!" : "Earn your first achievement!", false));

        return statsPanel;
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

    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 15, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        // Create action buttons
        JPanel addGoalAction = createQuickActionCard("Add New Goal", "🎯", 
            new Color(46, 125, 50), e -> mainApp.showPanel("GOALS"));
        
        JPanel viewStatsAction = createQuickActionCard("View Statistics", "📊", 
            new Color(70, 130, 180), e -> mainApp.showPanel("STATISTICS"));
        
        JPanel achievementsAction = createQuickActionCard("Achievements", "🏆", 
            new Color(156, 39, 176), e -> mainApp.showPanel("ACHIEVEMENTS"));
        
        panel.add(addGoalAction);
        panel.add(viewStatsAction);
        panel.add(achievementsAction);
        
        return panel;
    }
    
    private JPanel createQuickActionCard(String title, String icon, Color color, java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(createPanelBorder());
        card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        
        // Icon
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setBorder(new EmptyBorder(15, 20, 15, 10));
        card.add(iconLabel, BorderLayout.WEST);
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(textFont.deriveFont(Font.BOLD, 15f));
        titleLabel.setForeground(color);
        card.add(titleLabel, BorderLayout.CENTER);
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(color.brighter().brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(Color.WHITE);
            }
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                System.out.println("Quick action clicked: " + title);
                if (action != null) {
                    action.actionPerformed(new java.awt.event.ActionEvent(card, 0, ""));
                }
            }
        });
        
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

        JLabel titleLabel = new JLabel("Savings by Goal");
        titleLabel.setFont(headerFont);
        titlePanel.add(titleLabel, BorderLayout.WEST);

        // Get real data from user goals
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        com.gamifiedsavings.model.User user = mainApp.getCurrentUser();
        
        if (user != null && user.getSavingsGoals() != null && !user.getSavingsGoals().isEmpty()) {
            for (com.gamifiedsavings.model.SavingsGoal goal : user.getSavingsGoals()) {
                String goalName = goal.getGoalName();
                if (goalName.length() > 15) {
                    goalName = goalName.substring(0, 12) + "...";
                }
                dataset.addValue(goal.getCurrentAmount().doubleValue(), "Current", goalName);
                dataset.addValue(goal.getTargetAmount().doubleValue(), "Target", goalName);
            }
        } else {
            // Show placeholder data
            dataset.addValue(0, "Current", "No Goals");
            dataset.addValue(100, "Target", "No Goals");
        }

        // Create chart
        JFreeChart chart = ChartFactory.createBarChart(
            null,
            "Goals",
            "Amount ($)",
            dataset,
            org.jfree.chart.plot.PlotOrientation.VERTICAL,
            true,
            true,
            false
        );

        // Customize chart
        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = (CategoryPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(230, 230, 230));
        plot.setDomainGridlinePaint(new Color(230, 230, 230));
        plot.getRenderer().setSeriesPaint(0, accentColor);
        plot.getRenderer().setSeriesPaint(1, new Color(200, 200, 200));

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

        // Get real data from user
        com.gamifiedsavings.model.User user = mainApp.getCurrentUser();
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        if (user != null && user.getSavingsGoals() != null) {
            long completed = user.getSavingsGoals().stream()
                .filter(g -> g.getStatus() == com.gamifiedsavings.model.SavingsGoal.GoalStatus.COMPLETED)
                .count();
            long active = user.getSavingsGoals().stream()
                .filter(g -> g.getStatus() == com.gamifiedsavings.model.SavingsGoal.GoalStatus.ACTIVE)
                .count();
            long paused = user.getSavingsGoals().stream()
                .filter(g -> g.getStatus() == com.gamifiedsavings.model.SavingsGoal.GoalStatus.PAUSED)
                .count();
            
            if (completed > 0) dataset.setValue("Completed", completed);
            if (active > 0) dataset.setValue("Active", active);
            if (paused > 0) dataset.setValue("Paused", paused);
            
            // If no goals, show placeholder
            if (completed == 0 && active == 0 && paused == 0) {
                dataset.setValue("No Goals", 1);
            }
        } else {
            dataset.setValue("No Goals", 1);
        }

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
        plot.setSectionPaint("Active", accentColor);
        plot.setSectionPaint("Paused", new Color(255, 152, 0));
        plot.setSectionPaint("No Goals", new Color(200, 200, 200));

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
