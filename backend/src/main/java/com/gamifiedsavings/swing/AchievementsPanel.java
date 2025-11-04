package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import com.gamifiedsavings.model.User;
import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.service.DatabaseServiceLocator;
import com.gamifiedsavings.service.SavingsGoalServiceSwing;

public class AchievementsPanel extends JPanel {
    private final SavingsTrackerApp app;
    private final Color accentColor = new Color(70, 130, 180);
    private final Color backgroundColor = new Color(245, 245, 250);
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 24);
    private final Font headerFont = new Font("Segoe UI", Font.BOLD, 18);
    private final Font textFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final SavingsGoalServiceSwing goalService;
    private JPanel achievementsListPanel;

    // Achievement definitions
    private static class AchievementDef {
        String name;
        String description;
        String icon;
        int requiredValue;
        String type; // "savings", "goals", "streak"
        Color color;

        AchievementDef(String name, String description, String icon, int requiredValue, String type, Color color) {
            this.name = name;
            this.description = description;
            this.icon = icon;
            this.requiredValue = requiredValue;
            this.type = type;
            this.color = color;
        }
    }

    private final List<AchievementDef> achievementDefs = new ArrayList<>();

    public AchievementsPanel(SavingsTrackerApp app) {
        this.app = app;
        this.goalService = DatabaseServiceLocator.getSavingsGoalService();
        initializeAchievements();
        setupUI();
        setupKeyboardShortcuts();
    }
    
    private void setupKeyboardShortcuts() {
        // F5 or Ctrl+R to refresh
        KeyboardShortcuts.addRefreshShortcut(this, this::refreshAchievements);
        KeyboardShortcuts.addF5RefreshShortcut(this, this::refreshAchievements);
    }

    private void initializeAchievements() {
        // Savings Amount Achievements
        achievementDefs.add(new AchievementDef("First Saver", "Save your first dollar", "💰", 1, "savings", new Color(205, 127, 50)));
        achievementDefs.add(new AchievementDef("Getting Started", "Save $50", "💵", 50, "savings", new Color(192, 192, 192)));
        achievementDefs.add(new AchievementDef("Century Club", "Save $100", "💸", 100, "savings", new Color(255, 215, 0)));
        achievementDefs.add(new AchievementDef("Half Way There", "Save $500", "🏦", 500, "savings", new Color(70, 130, 180)));
        achievementDefs.add(new AchievementDef("Grand Saver", "Save $1,000", "💎", 1000, "savings", new Color(138, 43, 226)));
        achievementDefs.add(new AchievementDef("Master Saver", "Save $5,000", "👑", 5000, "savings", new Color(255, 20, 147)));

        // Goal Completion Achievements
        achievementDefs.add(new AchievementDef("Goal Getter", "Complete your first goal", "🎯", 1, "goals", new Color(46, 125, 50)));
        achievementDefs.add(new AchievementDef("Goal Crusher", "Complete 3 goals", "🏆", 3, "goals", new Color(255, 152, 0)));
        achievementDefs.add(new AchievementDef("Goal Master", "Complete 5 goals", "🌟", 5, "goals", new Color(156, 39, 176)));
        achievementDefs.add(new AchievementDef("Goal Legend", "Complete 10 goals", "⭐", 10, "goals", new Color(244, 67, 54)));

        // Streak Achievements
        achievementDefs.add(new AchievementDef("Streak Starter", "Maintain a 3-day streak", "🔥", 3, "streak", new Color(255, 87, 34)));
        achievementDefs.add(new AchievementDef("Week Warrior", "Maintain a 7-day streak", "⚡", 7, "streak", new Color(255, 193, 7)));
        achievementDefs.add(new AchievementDef("Consistency King", "Maintain a 30-day streak", "👑", 30, "streak", new Color(233, 30, 99)));
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(backgroundColor);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header section
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(backgroundColor);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel titleLabel = new JLabel("Achievements");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(accentColor);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Stats summary
        JPanel statsPanel = createStatsPanel();
        headerPanel.add(statsPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Achievements list section
        achievementsListPanel = new JPanel();
        achievementsListPanel.setLayout(new BoxLayout(achievementsListPanel, BoxLayout.Y_AXIS));
        achievementsListPanel.setBackground(backgroundColor);

        refreshAchievements();

        JScrollPane scrollPane = new JScrollPane(achievementsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(backgroundColor);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refresh() {
        refreshAchievements();
    }

    private void refreshAchievements() {
        achievementsListPanel.removeAll();

        User user = app.getCurrentUser();
        if (user == null) {
            JLabel noUserLabel = new JLabel("Please log in to view achievements");
            noUserLabel.setFont(textFont);
            noUserLabel.setForeground(Color.GRAY);
            achievementsListPanel.add(noUserLabel);
            achievementsListPanel.revalidate();
            achievementsListPanel.repaint();
            return;
        }

        // Get user stats
        BigDecimal totalSaved = goalService.getTotalSavings(user);
        List<SavingsGoal> completedGoals = goalService.getCompletedGoals(user);
        int currentStreak = user.getCurrentStreak() != null ? user.getCurrentStreak() : 0;

        // Group achievements by category
        achievementsListPanel.add(createCategoryHeader("💰 Savings Milestones"));
        for (AchievementDef def : achievementDefs) {
            if (def.type.equals("savings")) {
                boolean unlocked = totalSaved.compareTo(BigDecimal.valueOf(def.requiredValue)) >= 0;
                int progress = Math.min(100, (int)(totalSaved.doubleValue() / def.requiredValue * 100));
                achievementsListPanel.add(createAchievementCard(def, unlocked, progress, totalSaved.intValue(), def.requiredValue));
                achievementsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        achievementsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        achievementsListPanel.add(createCategoryHeader("🎯 Goal Achievements"));
        for (AchievementDef def : achievementDefs) {
            if (def.type.equals("goals")) {
                boolean unlocked = completedGoals.size() >= def.requiredValue;
                int progress = Math.min(100, (int)((double)completedGoals.size() / def.requiredValue * 100));
                achievementsListPanel.add(createAchievementCard(def, unlocked, progress, completedGoals.size(), def.requiredValue));
                achievementsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        achievementsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        achievementsListPanel.add(createCategoryHeader("🔥 Streak Achievements"));
        for (AchievementDef def : achievementDefs) {
            if (def.type.equals("streak")) {
                boolean unlocked = currentStreak >= def.requiredValue;
                int progress = Math.min(100, (int)((double)currentStreak / def.requiredValue * 100));
                achievementsListPanel.add(createAchievementCard(def, unlocked, progress, currentStreak, def.requiredValue));
                achievementsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        achievementsListPanel.revalidate();
        achievementsListPanel.repaint();
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 0));
        panel.setBackground(backgroundColor);

        User user = app.getCurrentUser();
        if (user != null) {
            BigDecimal totalSaved = goalService.getTotalSavings(user);
            List<SavingsGoal> completedGoals = goalService.getCompletedGoals(user);
            int currentStreak = user.getCurrentStreak() != null ? user.getCurrentStreak() : 0;

            // Count unlocked achievements
            int unlockedCount = 0;
            if (totalSaved.compareTo(BigDecimal.ONE) >= 0) unlockedCount++;
            if (totalSaved.compareTo(BigDecimal.valueOf(50)) >= 0) unlockedCount++;
            if (totalSaved.compareTo(BigDecimal.valueOf(100)) >= 0) unlockedCount++;
            if (totalSaved.compareTo(BigDecimal.valueOf(500)) >= 0) unlockedCount++;
            if (totalSaved.compareTo(BigDecimal.valueOf(1000)) >= 0) unlockedCount++;
            if (totalSaved.compareTo(BigDecimal.valueOf(5000)) >= 0) unlockedCount++;
            if (completedGoals.size() >= 1) unlockedCount++;
            if (completedGoals.size() >= 3) unlockedCount++;
            if (completedGoals.size() >= 5) unlockedCount++;
            if (completedGoals.size() >= 10) unlockedCount++;
            if (currentStreak >= 3) unlockedCount++;
            if (currentStreak >= 7) unlockedCount++;
            if (currentStreak >= 30) unlockedCount++;

            panel.add(createStatBadge("Unlocked", unlockedCount + "/" + achievementDefs.size(), new Color(46, 125, 50)));
            panel.add(createStatBadge("Total Points", String.valueOf(user.getTotalPoints()), accentColor));
            panel.add(createStatBadge("Progress", String.format("%.0f%%", (double)unlockedCount / achievementDefs.size() * 100), new Color(255, 152, 0)));
        }

        return panel;
    }

    private JPanel createStatBadge(String label, String value, Color color) {
        JPanel badge = new JPanel();
        badge.setLayout(new BoxLayout(badge, BoxLayout.Y_AXIS));
        badge.setBackground(Color.WHITE);
        badge.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1, true),
            new EmptyBorder(10, 15, 10, 15)
        ));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(headerFont.deriveFont(20f));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(textFont.deriveFont(12f));
        labelLabel.setForeground(Color.GRAY);
        labelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        badge.add(valueLabel);
        badge.add(labelLabel);

        return badge;
    }

    private JPanel createCategoryHeader(String title) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(backgroundColor);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(headerFont.deriveFont(16f));
        titleLabel.setForeground(new Color(80, 80, 80));
        header.add(titleLabel);

        return header;
    }

    private JPanel createAchievementCard(AchievementDef def, boolean unlocked, int progress, int current, int required) {
        JPanel card = new JPanel(new BorderLayout(15, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(unlocked ? def.color : new Color(200, 200, 200), 2, true),
            new EmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (unlocked) {
                    card.setBackground(def.color.brighter().brighter());
                } else {
                    card.setBackground(new Color(250, 250, 250));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(Color.WHITE);
            }
        });
        
        // Add tooltip with more details
        String tooltip = String.format("<html><b>%s</b><br>%s<br>Progress: %d/%d</html>", 
            def.name, def.description, current, required);
        card.setToolTipText(tooltip);

        // Icon panel
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        iconPanel.setBackground(unlocked ? def.color.brighter() : new Color(240, 240, 240));
        iconPanel.setPreferredSize(new Dimension(80, 80));
        iconPanel.setBorder(BorderFactory.createLineBorder(unlocked ? def.color : new Color(200, 200, 200), 2, true));

        JLabel iconLabel = new JLabel(def.icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        if (!unlocked) {
            iconLabel.setForeground(new Color(180, 180, 180));
        }
        iconPanel.add(iconLabel);
        card.add(iconPanel, BorderLayout.WEST);

        // Info panel
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        // Name and status
        JPanel namePanel = new JPanel(new BorderLayout());
        namePanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(def.name);
        nameLabel.setFont(textFont.deriveFont(Font.BOLD, 16f));
        nameLabel.setForeground(unlocked ? def.color : new Color(100, 100, 100));
        namePanel.add(nameLabel, BorderLayout.WEST);

        JLabel statusLabel = new JLabel(unlocked ? "✓ UNLOCKED" : "LOCKED");
        statusLabel.setFont(textFont.deriveFont(Font.BOLD, 11f));
        statusLabel.setForeground(unlocked ? new Color(46, 125, 50) : new Color(150, 150, 150));
        namePanel.add(statusLabel, BorderLayout.EAST);

        infoPanel.add(namePanel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Description
        JLabel descLabel = new JLabel(def.description);
        descLabel.setFont(textFont.deriveFont(13f));
        descLabel.setForeground(new Color(100, 100, 100));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(descLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // Progress bar
        if (!unlocked) {
            JPanel progressPanel = new JPanel(new BorderLayout(5, 0));
            progressPanel.setBackground(Color.WHITE);
            progressPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));

            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setValue(progress);
            progressBar.setStringPainted(true);
            progressBar.setString(String.format("%d / %d", current, required));
            progressBar.setForeground(def.color);
            progressBar.setBackground(new Color(230, 230, 230));
            progressBar.setPreferredSize(new Dimension(0, 20));

            progressPanel.add(progressBar, BorderLayout.CENTER);
            infoPanel.add(progressPanel);
        } else {
            JLabel completedLabel = new JLabel(String.format("Completed: %d / %d", current, required));
            completedLabel.setFont(textFont.deriveFont(12f));
            completedLabel.setForeground(def.color);
            completedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            infoPanel.add(completedLabel);
        }

        card.add(infoPanel, BorderLayout.CENTER);

        return card;
    }
}
