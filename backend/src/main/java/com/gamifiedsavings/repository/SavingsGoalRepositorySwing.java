package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SavingsGoalRepositorySwing {
    
    List<SavingsGoal> findByUserOrderByCreatedAtDesc(User user);
    
    List<SavingsGoal> findActiveGoalsByUser(User user);
    
    List<SavingsGoal> findCompletedGoalsByUser(User user);
    
    Long countCompletedGoalsByUser(User user);
    
    BigDecimal getTotalSavedByUser(User user);
    
    SavingsGoal save(SavingsGoal goal);
    
    Optional<SavingsGoal> findById(Long id);
    
    void deleteById(Long id);
}