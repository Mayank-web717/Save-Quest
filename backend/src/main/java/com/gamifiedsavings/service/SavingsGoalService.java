package com.gamifiedsavings.service;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.Transaction;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.repository.SavingsGoalRepository;
import com.gamifiedsavings.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SavingsGoalService {
    
    @Autowired
    private SavingsGoalRepository savingsGoalRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private GamificationService gamificationService;
    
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
    
    public Transaction addSavings(Long goalId, BigDecimal amount, String description, User user) {
        Optional<SavingsGoal> goalOpt = savingsGoalRepository.findById(goalId);
        if (goalOpt.isEmpty()) {
            throw new RuntimeException("Savings goal not found");
        }
        
        SavingsGoal goal = goalOpt.get();
        
        // Verify the goal belongs to the user
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to savings goal");
        }
        
        // Create transaction
        Transaction transaction = new Transaction(amount, description, user, goal);
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        
        // Update goal amount
        goal.setCurrentAmount(goal.getCurrentAmount().add(amount));
        
        // Check if goal is completed
        if (goal.isCompleted() && goal.getStatus() == SavingsGoal.GoalStatus.ACTIVE) {
            goal.setStatus(SavingsGoal.GoalStatus.COMPLETED);
        }
        
        // Save transaction and goal
        Transaction savedTransaction = transactionRepository.save(transaction);
        savingsGoalRepository.save(goal);
        
        // Process gamification
        gamificationService.processTransaction(savedTransaction);
        
        return savedTransaction;
    }
    
    public Transaction withdrawSavings(Long goalId, BigDecimal amount, String description, User user) {
        Optional<SavingsGoal> goalOpt = savingsGoalRepository.findById(goalId);
        if (goalOpt.isEmpty()) {
            throw new RuntimeException("Savings goal not found");
        }
        
        SavingsGoal goal = goalOpt.get();
        
        // Verify the goal belongs to the user
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to savings goal");
        }
        
        // Check if withdrawal is possible
        if (goal.getCurrentAmount().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds in savings goal");
        }
        
        // Create transaction
        Transaction transaction = new Transaction(amount, description, user, goal);
        transaction.setType(Transaction.TransactionType.WITHDRAWAL);
        
        // Update goal amount
        goal.setCurrentAmount(goal.getCurrentAmount().subtract(amount));
        
        // If goal was completed but now isn't, change status back to active
        if (goal.getStatus() == SavingsGoal.GoalStatus.COMPLETED && !goal.isCompleted()) {
            goal.setStatus(SavingsGoal.GoalStatus.ACTIVE);
        }
        
        // Save transaction and goal
        Transaction savedTransaction = transactionRepository.save(transaction);
        savingsGoalRepository.save(goal);
        
        return savedTransaction;
    }
    
    public List<Transaction> getGoalTransactions(Long goalId, User user) {
        Optional<SavingsGoal> goalOpt = savingsGoalRepository.findById(goalId);
        if (goalOpt.isEmpty()) {
            throw new RuntimeException("Savings goal not found");
        }
        
        SavingsGoal goal = goalOpt.get();
        
        // Verify the goal belongs to the user
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to savings goal");
        }
        
        return transactionRepository.findBySavingsGoalOrderByCreatedAtDesc(goal);
    }
    
    public BigDecimal getTotalSavings(User user) {
        BigDecimal total = savingsGoalRepository.getTotalSavedByUser(user);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public List<SavingsGoal> getCompletedGoals(User user) {
        return savingsGoalRepository.findCompletedGoalsByUser(user);
    }
}
