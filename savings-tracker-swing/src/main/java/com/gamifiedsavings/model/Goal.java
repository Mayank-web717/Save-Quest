package com.gamifiedsavings.model;

import java.time.LocalDate;

public class Goal {
    private Long id;
    private String userId;
    private String title;
    private String description;
    private double targetAmount;
    private double currentAmount;
    private LocalDate startDate;
    private LocalDate targetDate;
    private boolean completed;
    private GoalCategory category;

    // Constructor
    public Goal(String userId, String title, double targetAmount, LocalDate targetDate) {
        this.userId = userId;
        this.title = title;
        this.targetAmount = targetAmount;
        this.currentAmount = 0.0;
        this.startDate = LocalDate.now();
        this.targetDate = targetDate;
        this.completed = false;
        this.category = GoalCategory.GENERAL;
    }

    // Goal categories
    public enum GoalCategory {
        GENERAL("General"),
        EMERGENCY_FUND("Emergency Fund"),
        RETIREMENT("Retirement"),
        EDUCATION("Education"),
        TRAVEL("Travel"),
        HOME("Home"),
        VEHICLE("Vehicle"),
        DEBT_PAYOFF("Debt Payoff");

        private final String displayName;

        GoalCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }

    public double getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(double currentAmount) { 
        this.currentAmount = currentAmount;
        checkCompletion();
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public GoalCategory getCategory() { return category; }
    public void setCategory(GoalCategory category) { this.category = category; }

    // Business logic methods
    public void addAmount(double amount) {
        this.currentAmount += amount;
        checkCompletion();
    }

    public double getProgressPercentage() {
        return (currentAmount / targetAmount) * 100.0;
    }

    public boolean isOverdue() {
        return !completed && LocalDate.now().isAfter(targetDate);
    }

    private void checkCompletion() {
        if (currentAmount >= targetAmount && !completed) {
            completed = true;
        }
    }

    public long getDaysRemaining() {
        return targetDate.toEpochDay() - LocalDate.now().toEpochDay();
    }

    public double getRequiredDailyAmount() {
        if (completed) return 0.0;
        long daysRemaining = getDaysRemaining();
        if (daysRemaining <= 0) return targetAmount - currentAmount;
        return (targetAmount - currentAmount) / daysRemaining;
    }
}