package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {
    
    List<SavingsGoal> findByUserOrderByCreatedAtDesc(User user);
    
    List<SavingsGoal> findByUserAndStatus(User user, SavingsGoal.GoalStatus status);
    
    @Query("SELECT sg FROM SavingsGoal sg WHERE sg.user = :user AND sg.status = 'ACTIVE'")
    List<SavingsGoal> findActiveGoalsByUser(@Param("user") User user);
    
    @Query("SELECT sg FROM SavingsGoal sg WHERE sg.user = :user AND sg.currentAmount >= sg.targetAmount")
    List<SavingsGoal> findCompletedGoalsByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(sg) FROM SavingsGoal sg WHERE sg.user = :user AND sg.status = 'COMPLETED'")
    Long countCompletedGoalsByUser(@Param("user") User user);
    
    @Query("SELECT SUM(sg.currentAmount) FROM SavingsGoal sg WHERE sg.user = :user")
    BigDecimal getTotalSavedByUser(@Param("user") User user);
    
    @Query("SELECT sg FROM SavingsGoal sg WHERE sg.targetDate < :date AND sg.status = 'ACTIVE'")
    List<SavingsGoal> findOverdueGoals(@Param("date") LocalDate date);
}
