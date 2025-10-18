package com.gamifiedsavings.dto;

import com.gamifiedsavings.model.SavingsGoal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SavingsGoalRequest {
    
    @NotBlank
    private String goalName;
    
    private String description;
    
    @NotNull
    @Positive
    private BigDecimal targetAmount;
    
    @NotNull
    private LocalDate targetDate;
    
    private SavingsGoal.Priority priority = SavingsGoal.Priority.MEDIUM;
    
    public SavingsGoalRequest() {}
    
    public SavingsGoalRequest(String goalName, BigDecimal targetAmount, LocalDate targetDate) {
        this.goalName = goalName;
        this.targetAmount = targetAmount;
        this.targetDate = targetDate;
    }
    
    public String getGoalName() {
        return goalName;
    }
    
    public void setGoalName(String goalName) {
        this.goalName = goalName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getTargetAmount() {
        return targetAmount;
    }
    
    public void setTargetAmount(BigDecimal targetAmount) {
        this.targetAmount = targetAmount;
    }
    
    public LocalDate getTargetDate() {
        return targetDate;
    }
    
    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }
    
    public SavingsGoal.Priority getPriority() {
        return priority;
    }
    
    public void setPriority(SavingsGoal.Priority priority) {
        this.priority = priority;
    }
}
