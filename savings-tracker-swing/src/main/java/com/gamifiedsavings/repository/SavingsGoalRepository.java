package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {
    List<SavingsGoal> findByUser(User user);
    List<SavingsGoal> findByUserAndCompletedTrue(User user);
    List<SavingsGoal> findByUserAndCompletedFalse(User user);
}