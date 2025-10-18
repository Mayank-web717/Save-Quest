package com.gamifiedsavings.model;

import java.time.LocalDateTime;

public class UserProfile {
    private Long id;
    private String username;
    private String displayName;
    private String email;
    private double totalSavings;
    private int level;
    private int experiencePoints;
    private LocalDateTime joinDate;
    private String avatarPath;
    private int achievementCount;
    private int completedGoalsCount;

    // Constructor
    public UserProfile(String username, String displayName, String email) {
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.level = 1;
        this.experiencePoints = 0;
        this.joinDate = LocalDateTime.now();
        this.totalSavings = 0.0;
        this.achievementCount = 0;
        this.completedGoalsCount = 0;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getTotalSavings() { return totalSavings; }
    public void setTotalSavings(double totalSavings) { this.totalSavings = totalSavings; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public int getExperiencePoints() { return experiencePoints; }
    public void setExperiencePoints(int experiencePoints) { 
        this.experiencePoints = experiencePoints;
        updateLevel();
    }

    public LocalDateTime getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDateTime joinDate) { this.joinDate = joinDate; }

    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }

    public int getAchievementCount() { return achievementCount; }
    public void setAchievementCount(int achievementCount) { this.achievementCount = achievementCount; }

    public int getCompletedGoalsCount() { return completedGoalsCount; }
    public void setCompletedGoalsCount(int completedGoalsCount) { this.completedGoalsCount = completedGoalsCount; }

    // Level calculation
    private void updateLevel() {
        // Simple level calculation: level = 1 + (XP / 1000)
        this.level = 1 + (this.experiencePoints / 1000);
    }

    // Add experience points
    public void addExperience(int points) {
        this.experiencePoints += points;
        updateLevel();
    }

    // Add savings amount
    public void addSavings(double amount) {
        this.totalSavings += amount;
        // Award experience points for savings (1 point per dollar saved)
        addExperience((int)amount);
    }

    // Increment completed goals count
    public void incrementCompletedGoals() {
        this.completedGoalsCount++;
        // Award experience points for completing a goal
        addExperience(100);
    }

    // Increment achievements count
    public void incrementAchievements() {
        this.achievementCount++;
        // Award experience points for earning an achievement
        addExperience(200);
    }
}