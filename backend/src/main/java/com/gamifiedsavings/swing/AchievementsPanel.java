package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;

import com.gamifiedsavings.swing.model.Achievement;
import com.gamifiedsavings.swing.model.Achievement.AchievementCategory;

public class AchievementsPanel extends JPanel {
    private final SavingsTrackerApp app;
    private final List<Achievement> achievements;
    private final Color accentColor = new Color(70, 130, 180);
    private final Color backgroundColor = new Color(245, 245, 250);
    private JPanel achievementsListPanel;

    public AchievementsPanel(SavingsTrackerApp app) {
        this.app = app;
        this.achievements = new ArrayList<>();
        setupUI();
        loadSampleAchievements();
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
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(accentColor);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Achievement stats
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statsPanel.setBackground(backgroundColor);
        headerPanel.add(statsPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Category filter bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setBackground(backgroundColor);
        filterPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        ButtonGroup filterGroup = new ButtonGroup();
        JToggleButton allButton = createFilterButton("All");
        allButton.setSelected(true);
        filterGroup.add(allButton);
        filterPanel.add(allButton);

        for (AchievementCategory category : AchievementCategory.values()) {
            JToggleButton button = createFilterButton(category.getDisplayName());
            filterGroup.add(button);
            filterPanel.add(button);
            
            button.addActionListener(e -> filterAchievements(category));
        }

        allButton.addActionListener(e -> showAllAchievements());

        add(filterPanel, BorderLayout.CENTER);

        // Achievements grid with scroll
        achievementsListPanel = new JPanel(new GridBagLayout());
        achievementsListPanel.setBackground(backgroundColor);

        JScrollPane scrollPane = new JScrollPane(achievementsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(backgroundColor);
        add(scrollPane, BorderLayout.SOUTH);
    }

    private JToggleButton createFilterButton(String text) {
        JToggleButton button = new JToggleButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(70, 70, 70));

        // Custom UI for selected state
        button.addChangeListener(e -> {
            if (button.isSelected()) {
                button.setBackground(accentColor);
                button.setForeground(Color.WHITE);
            } else {
                button.setBackground(Color.WHITE);
                button.setForeground(new Color(70, 70, 70));
            }
        });

        return button;
    }

    private void loadSampleAchievements() {
        // Savings achievements
        achievements.add(Achievement.createSavingsAchievement(
            "First Save", "Make your first savings deposit", 1.0, 50));
        achievements.add(Achievement.createSavingsAchievement(
            "Savings Beginner", "Save your first $100", 100.0, 100));
        achievements.add(Achievement.createSavingsAchievement(
            "Savings Expert", "Save $1,000 in total", 1000.0, 500));
        achievements.add(Achievement.createSavingsAchievement(
            "Savings Master", "Save $5,000 in total", 5000.0, 1000));

        // Goals achievements
        achievements.add(Achievement.createGoalsAchievement(
            "Goal Setter", "Create your first savings goal", 1, 50));
        achievements.add(Achievement.createGoalsAchievement(
            "Goal Achiever", "Complete your first savings goal", 1, 100));
        achievements.add(Achievement.createGoalsAchievement(
            "Goal Master", "Complete 5 savings goals", 5, 500));

        // Streak achievements
        achievements.add(Achievement.createStreakAchievement(
            "Weekly Saver", "Save money 7 days in a row", 7, 100));
        achievements.add(Achievement.createStreakAchievement(
            "Monthly Saver", "Save money 30 days in a row", 30, 500));

        // Unlock some achievements for demo
        achievements.get(0).setProgressValue(1.0); // First Save
        achievements.get(1).setProgressValue(50.0); // Savings Beginner (partial)
        achievements.get(5).setProgressValue(1.0);  // Goal Achiever

        showAllAchievements();
    }

    private void showAllAchievements() {
        updateAchievementsGrid(achievements);
    }

    private void filterAchievements(AchievementCategory category) {
        List<Achievement> filtered = new ArrayList<>();
        for (Achievement achievement : achievements) {
            if (achievement.getCategory() == category) {
                filtered.add(achievement);
            }
        }
        updateAchievementsGrid(filtered);
    }

    private void updateAchievementsGrid(List<Achievement> achievementsToShow) {
        achievementsListPanel.removeAll();
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        int row = 0;
        int col = 0;
        int maxCols = 2;

        for (Achievement achievement : achievementsToShow) {
            gbc.gridx = col;
            gbc.gridy = row;
            
            achievementsListPanel.add(createAchievementCard(achievement), gbc);
            
            col++;
            if (col >= maxCols) {
                col = 0;
                row++;
            }
        }

        // Add empty component to fill remaining space
        gbc.gridx = 0;
        gbc.gridy = row + 1;
        gbc.weighty = 1.0;
        gbc.gridwidth = maxCols;
        achievementsListPanel.add(Box.createVerticalGlue(), gbc);

        achievementsListPanel.revalidate();
        achievementsListPanel.repaint();
    }

    private JPanel createAchievementCard(Achievement achievement) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Header with icon and title
        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setBackground(Color.WHITE);

        // Achievement icon (emoji for demo)
        JLabel iconLabel = new JLabel(getAchievementEmoji(achievement));
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        headerPanel.add(iconLabel, BorderLayout.WEST);

        // Title and status
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(achievement.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titlePanel.add(titleLabel, BorderLayout.NORTH);

        JLabel categoryLabel = new JLabel(achievement.getCategory().getDisplayName());
        categoryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        categoryLabel.setForeground(new Color(100, 100, 100));
        titlePanel.add(categoryLabel, BorderLayout.SOUTH);

        headerPanel.add(titlePanel, BorderLayout.CENTER);

        // XP reward
        JLabel xpLabel = new JLabel("+" + achievement.getExperiencePoints() + " XP");
        xpLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        xpLabel.setForeground(new Color(46, 125, 50));
        headerPanel.add(xpLabel, BorderLayout.EAST);

        // Description
        JLabel descLabel = new JLabel(achievement.getDescription());
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(new Color(70, 70, 70));

        // Progress bar
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue((int) achievement.getProgressPercentage());
        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%.1f%%", achievement.getProgressPercentage()));
        
        if (achievement.isUnlocked()) {
            progressBar.setBackground(new Color(200, 200, 200));
            progressBar.setForeground(new Color(46, 125, 50));
        } else {
            progressBar.setForeground(accentColor);
        }

        // Progress details
        JPanel progressPanel = new JPanel(new BorderLayout(5, 0));
        progressPanel.setBackground(Color.WHITE);
        
        JLabel progressLabel = new JLabel(String.format("%.0f / %.0f", 
            achievement.getProgressValue(), achievement.getTargetValue()));
        progressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        progressLabel.setForeground(new Color(100, 100, 100));
        
        // Unlocked date if completed
        if (achievement.isUnlocked()) {
            String dateStr = achievement.getUnlockedDate().format(
                DateTimeFormatter.ofPattern("MMM d, yyyy"));
            JLabel dateLabel = new JLabel("Completed: " + dateStr);
            dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            dateLabel.setForeground(new Color(46, 125, 50));
            progressPanel.add(dateLabel, BorderLayout.EAST);
        }
        
        progressPanel.add(progressLabel, BorderLayout.WEST);

        // Assemble the card
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(headerPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(descLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(progressBar);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(progressPanel);

        card.add(contentPanel, BorderLayout.CENTER);
        return card;
    }

    private String getAchievementEmoji(Achievement achievement) {
        if (achievement.isUnlocked()) {
            return "🏆";
        }
        
        switch (achievement.getCategory()) {
            case SAVINGS_AMOUNT: return "💰";
            case GOAL_COMPLETION: return "🎯";
            case STREAK: return "🔥";
            case MILESTONE: return "🌟";
            case CONSISTENCY: return "✨";
            case CHALLENGE: return "🏅";
            default: return "🎮";
        }
    }
}