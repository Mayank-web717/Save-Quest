package com.gamifiedsavings.swing.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Achievement {
    private String title;
    private String description;
    private int experiencePoints;
    private double progressValue;
    private double targetValue;
    private boolean unlocked;
    private LocalDateTime unlockedDate;
    private AchievementCategory category;

    public enum AchievementCategory {
        SAVINGS_AMOUNT("Savings"),
        GOAL_COMPLETION("Goals"),
        STREAK("Streaks"),
        MILESTONE("Milestones"),
        CONSISTENCY("Consistency"),
        CHALLENGE("Challenges");
        
        private final String displayName;
        
        AchievementCategory(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }

    public static Achievement createSavingsAchievement(String title, String description, double targetValue, int xp) {
        Achievement achievement = new Achievement();
        achievement.setTitle(title);
        achievement.setDescription(description);
        achievement.setTargetValue(targetValue);
        achievement.setExperiencePoints(xp);
        achievement.setCategory(AchievementCategory.SAVINGS_AMOUNT);
        return achievement;
    }

    public static Achievement createGoalsAchievement(String title, String description, int targetValue, int xp) {
        Achievement achievement = new Achievement();
        achievement.setTitle(title);
        achievement.setDescription(description);
        achievement.setTargetValue(targetValue);
        achievement.setExperiencePoints(xp);
        achievement.setCategory(AchievementCategory.GOAL_COMPLETION);
        return achievement;
    }


    
    public static Achievement createStreakAchievement(String title, String description, int targetValue, int xp) {
        Achievement achievement = new Achievement();
        achievement.setTitle(title);
        achievement.setDescription(description);
        achievement.setTargetValue(targetValue);
        achievement.setExperiencePoints(xp);
        achievement.setCategory(AchievementCategory.STREAK);
        return achievement;
    }
    
    public static Achievement createMilestoneAchievement(String title, String description, int targetValue, int xp) {
        Achievement achievement = new Achievement();
        achievement.setTitle(title);
        achievement.setDescription(description);
        achievement.setTargetValue(targetValue);
        achievement.setExperiencePoints(xp);
        achievement.setCategory(AchievementCategory.MILESTONE);
        return achievement;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getExperiencePoints() {
        return experiencePoints;
    }

    public void setExperiencePoints(int experiencePoints) {
        this.experiencePoints = experiencePoints;
    }

    public double getProgressValue() {
        return progressValue;
    }
    
    public void setProgressValue(double progressValue) {
        this.progressValue = progressValue;
        if (progressValue >= targetValue) {
            this.unlocked = true;
            this.unlockedDate = LocalDateTime.now();
        }
    }

    public double getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(double targetValue) {
        this.targetValue = targetValue;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
        if (unlocked) {
            this.unlockedDate = LocalDateTime.now();
        }
    }

    public LocalDateTime getUnlockedDate() {
        return unlockedDate;
    }

    public void setUnlockedDate(LocalDateTime unlockedDate) {
        this.unlockedDate = unlockedDate;
    }

    public AchievementCategory getCategory() {
        return category;
    }

    public void setCategory(AchievementCategory category) {
        this.category = category;
    }

    public double getProgressPercentage() {
        if (targetValue == 0) return 0;
        return Math.min(100, (progressValue / targetValue) * 100);
    }
}