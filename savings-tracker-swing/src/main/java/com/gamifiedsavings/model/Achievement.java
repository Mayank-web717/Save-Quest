package com.gamifiedsavings.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "achievements")
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(name = "icon_path")
    private String iconPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AchievementCategory category;

    @Column(name = "experience_points", nullable = false)
    private int experiencePoints;

    @Column(name = "unlocked_date")
    private LocalDateTime unlockedDate;

    @Column(nullable = false)
    private boolean unlocked;

    @Column(name = "progress_value", nullable = false)
    private double progressValue;

    @Column(name = "target_value", nullable = false)
    private double targetValue;

    // JPA requires a no-args constructor
    protected Achievement() {
    }

    // Constructor
    public Achievement(String title, String description, AchievementCategory category, 
                      int experiencePoints, double targetValue) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.experiencePoints = experiencePoints;
        this.targetValue = targetValue;
        this.progressValue = 0.0;
        this.unlocked = false;
    }

    // Achievement categories
    public enum AchievementCategory {
        SAVINGS("Savings"),
        GOALS("Goals"),
        STREAKS("Streaks"),
        MILESTONES("Milestones"),
        SPECIAL("Special");

        private final String displayName;

        AchievementCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIconPath() { return iconPath; }
    public void setIconPath(String iconPath) { this.iconPath = iconPath; }

    public AchievementCategory getCategory() { return category; }
    public void setCategory(AchievementCategory category) { this.category = category; }

    public int getExperiencePoints() { return experiencePoints; }
    public void setExperiencePoints(int experiencePoints) { this.experiencePoints = experiencePoints; }

    public LocalDateTime getUnlockedDate() { return unlockedDate; }
    public void setUnlockedDate(LocalDateTime unlockedDate) { this.unlockedDate = unlockedDate; }

    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { 
        this.unlocked = unlocked;
        if (unlocked && unlockedDate == null) {
            unlockedDate = LocalDateTime.now();
        }
    }

    public double getProgressValue() { return progressValue; }
    public void setProgressValue(double progressValue) { 
        this.progressValue = progressValue;
        checkUnlock();
    }

    public double getTargetValue() { return targetValue; }
    public void setTargetValue(double targetValue) { this.targetValue = targetValue; }

    // Business logic methods
    public double getProgressPercentage() {
        return (progressValue / targetValue) * 100.0;
    }

    public void updateProgress(double value) {
        this.progressValue = value;
        checkUnlock();
    }

    private void checkUnlock() {
        if (!unlocked && progressValue >= targetValue) {
            setUnlocked(true);
        }
    }

    // Factory methods for common achievements
    public static Achievement createSavingsAchievement(String title, String description, 
                                                     double targetAmount, int xpPoints) {
        return new Achievement(title, description, AchievementCategory.SAVINGS, xpPoints, targetAmount);
    }

    public static Achievement createGoalsAchievement(String title, String description, 
                                                   int targetGoals, int xpPoints) {
        return new Achievement(title, description, AchievementCategory.GOALS, xpPoints, targetGoals);
    }

    public static Achievement createStreakAchievement(String title, String description, 
                                                    int targetDays, int xpPoints) {
        return new Achievement(title, description, AchievementCategory.STREAKS, xpPoints, targetDays);
    }

    public static Achievement createMilestoneAchievement(String title, String description,
                                                       int targetValue, int xpPoints) {
        return new Achievement(title, description, AchievementCategory.MILESTONES, xpPoints, targetValue);
    }
}