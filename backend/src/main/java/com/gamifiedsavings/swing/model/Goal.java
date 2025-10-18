package com.gamifiedsavings.swing.model;

import java.time.LocalDate;

public class Goal {
    private String name;
    private double targetAmount;
    private double currentAmount;
    private LocalDate targetDate;
    private LocalDate createdDate;
    private GoalStatus status;
    private String description = "";
    private String category = "Other";
    
    public enum GoalStatus {
        IN_PROGRESS, COMPLETED, FAILED
    }
    
    public Goal() {
        this.createdDate = LocalDate.now();
        this.status = GoalStatus.IN_PROGRESS;
        this.currentAmount = 0;
    }
    
    public Goal(String name, double targetAmount, LocalDate targetDate) {
        this();
        this.name = name;
        this.targetAmount = targetAmount;
        this.targetDate = targetDate;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getTitle() {
        return name;
    }
    
    public void setTitle(String title) {
        this.name = title;
    }
    
    public double getTargetAmount() {
        return targetAmount;
    }
    
    public void setTargetAmount(double targetAmount) {
        this.targetAmount = targetAmount;
    }
    
    public double getCurrentAmount() {
        return currentAmount;
    }
    
    public void setCurrentAmount(double currentAmount) {
        this.currentAmount = currentAmount;
        updateStatus();
    }
    
    public void addAmount(double amount) {
        this.currentAmount += amount;
        updateStatus();
    }
    
    public LocalDate getTargetDate() {
        return targetDate;
    }
    
    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }
    
    public LocalDate getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }
    
    public GoalStatus getStatus() {
        return status;
    }
    
    public void setStatus(GoalStatus status) {
        this.status = status;
    }
    
    public double getProgressPercentage() {
        if (targetAmount == 0) return 0;
        return Math.min(100, (currentAmount / targetAmount) * 100);
    }
    
    public boolean isCompleted() {
        return status == GoalStatus.COMPLETED;
    }
    
    public int getDaysRemaining() {
        if (targetDate == null) return 0;
        return (int) LocalDate.now().until(targetDate).getDays();
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public double getRequiredDailyAmount() {
        int daysLeft = getDaysRemaining();
        if (daysLeft <= 0) return 0;
        return (targetAmount - currentAmount) / daysLeft;
    }
    
    private void updateStatus() {
        if (currentAmount >= targetAmount) {
            status = GoalStatus.COMPLETED;
        } else if (LocalDate.now().isAfter(targetDate) && currentAmount < targetAmount) {
            status = GoalStatus.FAILED;
        } else {
            status = GoalStatus.IN_PROGRESS;
        }
    }
}