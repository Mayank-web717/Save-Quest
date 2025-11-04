package com.gamifiedsavings.service;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.repository.SavingsGoalRepositorySwing;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class SavingsGoalServiceSwing {
    
    private SavingsGoalRepositorySwing savingsGoalRepository;
    
    public void setSavingsGoalRepository(SavingsGoalRepositorySwing savingsGoalRepository) {
        this.savingsGoalRepository = savingsGoalRepository;
    }
    
    public SavingsGoal createGoal(SavingsGoal goal) {
        return savingsGoalRepository.save(goal);
    }
    
    public List<SavingsGoal> getUserGoals(User user) {
        return savingsGoalRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<SavingsGoal> getActiveGoals(User user) {
        return savingsGoalRepository.findActiveGoalsByUser(user);
    }
    
    public Optional<SavingsGoal> getGoalById(Long id) {
        return savingsGoalRepository.findById(id);
    }
    
    public SavingsGoal updateGoal(SavingsGoal goal) {
        return savingsGoalRepository.save(goal);
    }
    
    public void deleteGoal(Long id) {
        savingsGoalRepository.deleteById(id);
    }
    
    public BigDecimal getTotalSavings(User user) {
        BigDecimal total = savingsGoalRepository.getTotalSavedByUser(user);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public List<SavingsGoal> getCompletedGoals(User user) {
        return savingsGoalRepository.findCompletedGoalsByUser(user);
    }
    
    public SavingsGoal addSavings(Long goalId, BigDecimal amount, String description, User user) {
        Optional<SavingsGoal> goalOpt = savingsGoalRepository.findById(goalId);
        if (goalOpt.isEmpty()) {
            throw new RuntimeException("Savings goal not found");
        }
        
        SavingsGoal goal = goalOpt.get();
        
        // Verify the goal belongs to the user
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Goal does not belong to user");
        }
        
        // Add the amount to current savings
        BigDecimal newAmount = goal.getCurrentAmount().add(amount);
        goal.setCurrentAmount(newAmount);
        
        // Check if goal is completed
        boolean wasCompleted = goal.getStatus() == SavingsGoal.GoalStatus.COMPLETED;
        if (goal.isCompleted() && !wasCompleted) {
            goal.setStatus(SavingsGoal.GoalStatus.COMPLETED);
            System.out.println("🎉 Goal '" + goal.getGoalName() + "' completed!");
        }
        
        // Save the goal
        SavingsGoal savedGoal = savingsGoalRepository.save(goal);
        
        // Check and award achievements
        try {
            AchievementService achievementService = DatabaseServiceLocator.getAchievementService();
            List<com.gamifiedsavings.model.Achievement> newAchievements = achievementService.checkAndAwardAchievements(user);
            if (!newAchievements.isEmpty()) {
                System.out.println("🏆 Earned " + newAchievements.size() + " new achievement(s)!");
            }
        } catch (Exception e) {
            System.err.println("Error checking achievements: " + e.getMessage());
        }
        
        return savedGoal;
    }
}