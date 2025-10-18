package com.gamifiedsavings.dto;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.UserAchievement;

import java.math.BigDecimal;
import java.util.List;

public class DashboardResponse {
    
    private UserResponse user;
    private BigDecimal totalSavings;
    private List<SavingsGoal> activeGoals;
    private List<SavingsGoal> completedGoals;
    private List<UserAchievement> recentAchievements;
    
    public DashboardResponse() {}
    
    public DashboardResponse(UserResponse user, BigDecimal totalSavings, 
                           List<SavingsGoal> activeGoals, List<SavingsGoal> completedGoals,
                           List<UserAchievement> recentAchievements) {
        this.user = user;
        this.totalSavings = totalSavings;
        this.activeGoals = activeGoals;
        this.completedGoals = completedGoals;
        this.recentAchievements = recentAchievements;
    }
    
    // Getters and Setters
    public UserResponse getUser() { return user; }
    public void setUser(UserResponse user) { this.user = user; }
    
    public BigDecimal getTotalSavings() { return totalSavings; }
    public void setTotalSavings(BigDecimal totalSavings) { this.totalSavings = totalSavings; }
    
    public List<SavingsGoal> getActiveGoals() { return activeGoals; }
    public void setActiveGoals(List<SavingsGoal> activeGoals) { this.activeGoals = activeGoals; }
    
    public List<SavingsGoal> getCompletedGoals() { return completedGoals; }
    public void setCompletedGoals(List<SavingsGoal> completedGoals) { this.completedGoals = completedGoals; }
    
    public List<UserAchievement> getRecentAchievements() { return recentAchievements; }
    public void setRecentAchievements(List<UserAchievement> recentAchievements) { this.recentAchievements = recentAchievements; }
}
