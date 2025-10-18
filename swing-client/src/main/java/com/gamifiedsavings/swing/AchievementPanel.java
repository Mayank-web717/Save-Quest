package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import com.gamifiedsavings.model.Achievement;

public class AchievementPanel extends JPanel {
    private final SavingsTrackerSwingApp mainApp;
    private final List<Achievement> achievements = new ArrayList<>();
    private JPanel achievementsListPanel;
    
    // Modern color scheme
    private static final Color PRIMARY_COLOR = new Color(25, 118, 210);
    private static final Color ACCENT_COLOR = new Color(41, 182, 246);
    private static final Color SUCCESS_COLOR = new Color(76, 175, 80);
    private static final Color WARNING_COLOR = new Color(255, 152, 0);
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    
    // Fonts
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public AchievementPanel(SavingsTrackerSwingApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBackground(BACKGROUND_COLOR);
        
        initializeUI();
        loadAchievements();
    }

    private void initializeUI() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("Achievements");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Achievements grid
        achievementsListPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        achievementsListPanel.setBackground(BACKGROUND_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(achievementsListPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(BACKGROUND_COLOR);
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadAchievements() {
        // Sample achievements
        addAchievement("First Save", "Make your first savings deposit", "🌟", false);
        addAchievement("Goal Setter", "Create your first savings goal", "🎯", false);
        addAchievement("Milestone Master", "Reach 50% of a savings goal", "📈", false);
        addAchievement("Goal Achiever", "Complete a savings goal", "🏆", false);
        addAchievement("Streak Starter", "Maintain a 7-day saving streak", "🔥", false);
        addAchievement("Money Maven", "Save $1000 in total", "💰", false);
        addAchievement("Super Saver", "Complete 5 savings goals", "🌟", false);
        addAchievement("Consistency King", "Maintain a 30-day saving streak", "👑", false);
        addAchievement("Budget Master", "Stay under budget for 3 months", "📊", false);
    }

    private void addAchievement(String title, String description, String emoji, boolean unlocked) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0, 0, 0, 20), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        // Emoji icon
        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        emojiLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(emojiLabel, BorderLayout.NORTH);

        // Achievement info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(CARD_COLOR);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(HEADING_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea descLabel = new JTextArea(description);
        descLabel.setFont(BODY_FONT);
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setLineWrap(true);
        descLabel.setWrapStyleWord(true);
        descLabel.setEditable(false);
        descLabel.setBackground(CARD_COLOR);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(descLabel);

        card.add(infoPanel, BorderLayout.CENTER);

        // Status label
        JLabel statusLabel = new JLabel(unlocked ? "Unlocked! 🎉" : "Locked 🔒");
        statusLabel.setFont(BODY_FONT);
        statusLabel.setForeground(unlocked ? SUCCESS_COLOR : TEXT_SECONDARY);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);

        if (!unlocked) {
            card.setBackground(new Color(245, 245, 245));
            infoPanel.setBackground(new Color(245, 245, 245));
            descLabel.setBackground(new Color(245, 245, 245));
        }

        achievementsListPanel.add(card);
    }

    public void unlockAchievement(String title) {
        // Find the achievement card and update its status
        for (Component component : achievementsListPanel.getComponents()) {
            if (component instanceof JPanel) {
                JPanel card = (JPanel) component;
                JPanel infoPanel = (JPanel) card.getComponent(1);
                JLabel titleLabel = (JLabel) infoPanel.getComponent(0);
                
                if (titleLabel.getText().equals(title)) {
                    card.setBackground(CARD_COLOR);
                    infoPanel.setBackground(CARD_COLOR);
                    for (Component c : infoPanel.getComponents()) {
                        if (c instanceof JTextArea) {
                            c.setBackground(CARD_COLOR);
                        }
                    }
                    
                    JLabel statusLabel = (JLabel) card.getComponent(2);
                    statusLabel.setText("Unlocked! 🎉");
                    statusLabel.setForeground(SUCCESS_COLOR);
                    
                    showUnlockAnimation(card);
                    break;
                }
            }
        }
    }

    private void showUnlockAnimation(JPanel card) {
        Timer timer = new Timer(50, null);
        final int[] frame = {0};
        final Color originalColor = card.getBackground();
        
        timer.addActionListener(e -> {
            frame[0]++;
            float progress = frame[0] / 20f; // 20 frames animation
            
            if (progress <= 1.0f) {
                // Pulse effect
                float scale = 1.0f + (float) (Math.sin(progress * Math.PI) * 0.05);
                card.setSize((int)(card.getWidth() * scale), (int)(card.getHeight() * scale));
                
                // Color animation
                Color color = interpolateColor(originalColor, SUCCESS_COLOR, progress);
                card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(color, 2, true),
                    new EmptyBorder(18, 18, 18, 18)
                ));
            } else {
                timer.stop();
                card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(0, 0, 0, 20), 1, true),
                    new EmptyBorder(20, 20, 20, 20)
                ));
            }
        });
        
        timer.start();
    }

    private Color interpolateColor(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);
        return new Color(r, g, b);
    }
}