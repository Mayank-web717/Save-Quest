package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.Transaction;
import com.gamifiedsavings.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    List<Transaction> findByUserOrderByCreatedAtDesc(User user);
    
    List<Transaction> findBySavingsGoalOrderByCreatedAtDesc(SavingsGoal savingsGoal);
    
    @Query("SELECT t FROM Transaction t WHERE t.user = :user AND t.createdAt >= :startDate ORDER BY t.createdAt DESC")
    List<Transaction> findRecentTransactionsByUser(@Param("user") User user, @Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user = :user AND t.type = 'DEPOSIT'")
    BigDecimal getTotalDepositsByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.user = :user AND t.createdAt >= :startDate")
    Long countTransactionsSince(@Param("user") User user, @Param("startDate") LocalDateTime startDate);
}
