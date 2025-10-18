package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class AchievementsPanel extends JPanel {
    private final SavingsTrackerSwingApp mainApp;
    private final List<Achievement> achievements = new ArrayList<>();
    private JPanel achievementsContainer;
    
    // Modern color scheme
    private static final Color PRIMARY_COLOR = new Color(25, 118, 210);
    private static final Color ACCENT_COLOR = new Color(41, 182, 246);
    private static final Color SUCCESS_COLOR = new Color(76, 175, 80);
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    private static final Color GOLD_COLOR = new Color(255, 215, 0);
    private static final Color SILVER_COLOR = new Color(192, 192, 192);
    private static final Color BRONZE_COLOR = new Color(205, 127, 50);
    
    // Fonts
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public AchievementsPanel(SavingsTrackerSwingApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBackground(BACKGROUND_COLOR);
        
        initializeUI();
        loadAchievements();
    }

    private void initializeUI() {
        // Top section with title and back button
        JPanel topPanel = new JPanel(new BorderLayout(15, 0));
        topPanel.setBackground(BACKGROUND_COLOR);
        
        // Create back button and title panel
        JPanel leftPanel = new JPanel(new BorderLayout(10, 0));
        leftPanel.setBackground(BACKGROUND_COLOR);
        
        JButton backButton = createStyledButton("← Back", BACKGROUND_COLOR, TEXT_SECONDARY);
        backButton.addActionListener(e -> mainApp.showPanel("DASHBOARD"));
        leftPanel.add(backButton, BorderLayout.WEST);
        
        JLabel titleLabel = new JLabel("Achievements");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        leftPanel.add(titleLabel, BorderLayout.CENTER);
        
        topPanel.add(leftPanel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        // Progress overview panel
        JPanel progressPanel = createProgressPanel();
        add(progressPanel, BorderLayout.CENTER);
    }

    private JPanel createProgressPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);

        // Create achievements container with scroll
        achievementsContainer = new JPanel();
        achievementsContainer.setLayout(new BoxLayout(achievementsContainer, BoxLayout.Y_AXIS));
        achievementsContainer.setBackground(BACKGROUND_COLOR);

        JScrollPane scrollPane = new JScrollPane(achievementsContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        return mainPanel;
    }

    private void loadAchievements() {
        // Add sample achievements
        addAchievement(new Achievement(
            "First Steps",
            "Create your first savings goal",
            "🎯",
            BRONZE_COLOR,
            true,
            LocalDateTime.now().minusDays(5)
        ));

        addAchievement(new Achievement(
            "Goal Achiever",
            "Complete your first savings goal",
            "🏆",
            SILVER_COLOR,
            true,
            LocalDateTime.now().minusDays(3)
        ));

        addAchievement(new Achievement(
            "Saving Streak",
            "Maintain a saving streak for 7 days",
            "🔥",
            GOLD_COLOR,
            true,
            LocalDateTime.now().minusDays(1)
        ));

        addAchievement(new Achievement(
            "Super Saver",
            "Complete 5 savings goals",
            "💰",
            GOLD_COLOR,
            false,
            null
        ));

        addAchievement(new Achievement(
            "Money Master",
            "Save a total of $10,000",
            "👑",
            GOLD_COLOR,
            false,
            null
        ));
    }

    private void addAchievement(Achievement achievement) {
        achievements.add(achievement);
        achievementsContainer.add(createAchievementCard(achievement));
        achievementsContainer.add(Box.createVerticalStrut(10));
    }

    private JPanel createAchievementCard(Achievement achievement) {
        JPanel card = new JPanel(new BorderLayout(15, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(achievement.isUnlocked() ? achievement.getColor() : Color.LIGHT_GRAY, 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Left panel with emoji
        JLabel emojiLabel = new JLabel(achievement.getEmoji());
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        emojiLabel.setHorizontalAlignment(SwingConstants.CENTER);
        emojiLabel.setPreferredSize(new Dimension(60, 60));
        card.add(emojiLabel, BorderLayout.WEST);

        // Center panel with title and description
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(CARD_COLOR);

        JLabel titleLabel = new JLabel(achievement.getTitle());
        titleLabel.setFont(HEADING_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        centerPanel.add(titleLabel, BorderLayout.NORTH);

        JLabel descLabel = new JLabel(achievement.getDescription());
        descLabel.setFont(BODY_FONT);
        descLabel.setForeground(TEXT_SECONDARY);
        centerPanel.add(descLabel, BorderLayout.CENTER);

        if (achievement.isUnlocked()) {
            JLabel dateLabel = new JLabel("Unlocked: " + 
                achievement.getUnlockDate().format(DateTimeFormatter.ofPattern("MMM d, yyyy")));
            dateLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            dateLabel.setForeground(TEXT_SECONDARY);
            centerPanel.add(dateLabel, BorderLayout.SOUTH);
        }

        card.add(centerPanel, BorderLayout.CENTER);

        // Status indicator
        JLabel statusLabel = new JLabel(achievement.isUnlocked() ? "✓" : "🔒");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        statusLabel.setForeground(achievement.isUnlocked() ? SUCCESS_COLOR : TEXT_SECONDARY);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setPreferredSize(new Dimension(40, 40));
        card.add(statusLabel, BorderLayout.EAST);

        return card;
    }

    private JButton createStyledButton(String text, Color backgroundColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setForeground(textColor);
        button.setBackground(backgroundColor);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private static class Achievement {
        private final String title;
        private final String description;
        private final String emoji;
        private final Color color;
        private final boolean unlocked;
        private final LocalDateTime unlockDate;

        public Achievement(String title, String description, String emoji, Color color, 
                         boolean unlocked, LocalDateTime unlockDate) {
            this.title = title;
            this.description = description;
            this.emoji = emoji;
            this.color = color;
            this.unlocked = unlocked;
            this.unlockDate = unlockDate;
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getEmoji() { return emoji; }
        public Color getColor() { return color; }
        public boolean isUnlocked() { return unlocked; }
        public LocalDateTime getUnlockDate() { return unlockDate; }
    }
}
