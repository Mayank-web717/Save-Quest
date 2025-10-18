package com.gamifiedsavings.swing.model;

import java.time.LocalDate;

public class SavingsGoal {
    private String name;
    private double targetAmount;
    private double currentAmount;
    private LocalDate targetDate;
    
    public SavingsGoal(String name, double targetAmount, LocalDate targetDate) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.targetDate = targetDate;
        this.currentAmount = 0;
    }
    
    public String getName() {
        return name;
    }
    
    public double getTargetAmount() {
        return targetAmount;
    }
    
    public double getCurrentAmount() {
        return currentAmount;
    }
    
    public void addAmount(double amount) {
        this.currentAmount += amount;
    }
    
    public LocalDate getTargetDate() {
        return targetDate;
    }
    
    public double getProgressPercentage() {
        return Math.min(100, (currentAmount / targetAmount) * 100);
    }
    
    public boolean isCompleted() {
        return currentAmount >= targetAmount;
    }
}