package com.gamifiedsavings.swing;

import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.gamifiedsavings.model.Achievement;
import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;

public class AchievementManager {
    private static AchievementManager instance;
    private final List<Achievement> achievements;
    private User currentUser;

    private AchievementManager() {
        this.achievements = new ArrayList<>();
        initializeAchievements();
    }

    public static AchievementManager getInstance() {
        if (instance == null) {
            instance = new AchievementManager();
        }
        return instance;
    }

    private void initializeAchievements() {
        // Savings Achievements
        achievements.add(Achievement.createSavingsAchievement(
            "First Save", "Make your first savings deposit", 1.0, 50));
        achievements.add(Achievement.createSavingsAchievement(
            "Savings Beginner", "Save your first $100", 100.0, 100));
        achievements.add(Achievement.createSavingsAchievement(
            "Savings Expert", "Save $1,000 in total", 1000.0, 500));
        achievements.add(Achievement.createSavingsAchievement(
            "Savings Master", "Save $5,000 in total", 5000.0, 1000));

        // Goals Achievements
        achievements.add(Achievement.createGoalsAchievement(
            "Goal Setter", "Create your first savings goal", 1, 50));
        achievements.add(Achievement.createGoalsAchievement(
            "Goal Achiever", "Complete your first savings goal", 1, 100));
        achievements.add(Achievement.createGoalsAchievement(
            "Goal Master", "Complete 5 savings goals", 5, 500));

        // Streak Achievements
        achievements.add(Achievement.createStreakAchievement(
            "Weekly Saver", "Save money 7 days in a row", 7, 100));
        achievements.add(Achievement.createStreakAchievement(
            "Monthly Saver", "Save money 30 days in a row", 30, 500));
        achievements.add(Achievement.createStreakAchievement(
            "Savings Warrior", "Save money 100 days in a row", 100, 2000));

        // Milestone Achievements
        achievements.add(Achievement.createMilestoneAchievement(
            "Bronze Saver", "Reach level 5", 5, 200));
        achievements.add(Achievement.createMilestoneAchievement(
            "Silver Saver", "Reach level 10", 10, 500));
        achievements.add(Achievement.createMilestoneAchievement(
            "Gold Saver", "Reach level 20", 20, 1000));
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadUserProgress();
    }

    public List<Achievement> getAllAchievements() {
        return new ArrayList<>(achievements);
    }

    private void loadUserProgress() {
        if (currentUser == null) return;
        
        // Reset progress
        achievements.forEach(a -> a.setProgressValue(0.0));
        
        // Update savings achievements
        double totalSavings = currentUser.getTotalSavings();
        achievements.stream()
            .filter(a -> a.getCategory() == Achievement.AchievementCategory.SAVINGS)
            .forEach(a -> a.setProgressValue(totalSavings));
            
        // Update goals achievements
        int completedGoals = (int) currentUser.getSavingsGoals().stream()
            .filter(SavingsGoal::isCompleted)
            .count();
        achievements.stream()
            .filter(a -> a.getCategory() == Achievement.AchievementCategory.GOALS)
            .forEach(a -> a.setProgressValue(completedGoals));

        // Update milestone achievements based on user level
        achievements.stream()
            .filter(a -> a.getCategory() == Achievement.AchievementCategory.MILESTONES)
            .forEach(a -> a.setProgressValue(currentUser.getLevel()));
    }

    public void checkAndUpdateAchievements() {
        if (currentUser == null) return;

        loadUserProgress();
        achievements.stream()
            .filter(a -> !a.isUnlocked() && a.getProgressValue() >= a.getTargetValue())
            .forEach(a -> {
                a.setUnlocked(true);
                currentUser.addExperience(a.getExperiencePoints());
                showAchievementUnlockedDialog(a);
            });
    }

    private void showAchievementUnlockedDialog(Achievement achievement) {
        SwingUtilities.invokeLater(() -> {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            
            JLabel titleLabel = new JLabel("Achievement Unlocked!");
            titleLabel.setFont(titleLabel.getFont().deriveFont(16.0f));
            titleLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            
            JLabel nameLabel = new JLabel(achievement.getTitle());
            nameLabel.setFont(nameLabel.getFont().deriveFont(14.0f));
            nameLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            
            JLabel xpLabel = new JLabel("+" + achievement.getExperiencePoints() + " XP");
            xpLabel.setForeground(new java.awt.Color(46, 125, 50));
            xpLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            
            panel.add(Box.createVerticalStrut(10));
            panel.add(titleLabel);
            panel.add(Box.createVerticalStrut(10));
            panel.add(nameLabel);
            panel.add(Box.createVerticalStrut(5));
            panel.add(xpLabel);
            panel.add(Box.createVerticalStrut(10));
            
            JOptionPane.showMessageDialog(
                null,
                panel,
                "Achievement Unlocked",
                JOptionPane.INFORMATION_MESSAGE
            );
        });
    }

    public List<Achievement> getUnlockedAchievements() {
        return achievements.stream()
            .filter(Achievement::isUnlocked)
            .toList();
    }

    public int getCompletedAchievementsCount() {
        return (int) achievements.stream()
            .filter(Achievement::isUnlocked)
            .count();
    }

    public int getTotalAchievementsCount() {
        return achievements.size();
    }

    public int getTotalExperienceFromAchievements() {
        return achievements.stream()
            .filter(Achievement::isUnlocked)
            .mapToInt(Achievement::getExperiencePoints)
            .sum();
    }
}