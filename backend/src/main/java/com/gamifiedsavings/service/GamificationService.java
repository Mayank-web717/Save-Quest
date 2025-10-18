package com.gamifiedsavings.service;

import com.gamifiedsavings.model.*;
import com.gamifiedsavings.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class GamificationService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AchievementRepository achievementRepository;
    
    @Autowired
    private UserAchievementRepository userAchievementRepository;
    
    @Autowired
    private SavingsGoalRepository savingsGoalRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    public void processTransaction(Transaction transaction) {
        User user = transaction.getUser();
        
        // Award points for the transaction
        int points = calculatePointsForTransaction(transaction);
        transaction.setPointsEarned(points);
        user.setTotalPoints(user.getTotalPoints() + points);
        
        // Update streak
        updateUserStreak(user);
        
        // Check for achievements
        checkAndAwardAchievements(user);
        
        userRepository.save(user);
    }
    
    private int calculatePointsForTransaction(Transaction transaction) {
        BigDecimal amount = transaction.getAmount();
        
        // Base points: 1 point per dollar
        int basePoints = amount.intValue();
        
        // Bonus points for larger amounts
        if (amount.compareTo(BigDecimal.valueOf(100)) >= 0) {
            basePoints += 10; // $100+ bonus
        }
        if (amount.compareTo(BigDecimal.valueOf(500)) >= 0) {
            basePoints += 25; // $500+ bonus
        }
        if (amount.compareTo(BigDecimal.valueOf(1000)) >= 0) {
            basePoints += 50; // $1000+ bonus
        }
        
        return basePoints;
    }
    
    private void updateUserStreak(User user) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastActivity = user.getLastActivity();
        
        if (lastActivity == null) {
            // First activity
            user.setCurrentStreak(1);
            user.setLongestStreak(1);
        } else {
            long daysBetween = ChronoUnit.DAYS.between(lastActivity.toLocalDate(), now.toLocalDate());
            
            if (daysBetween == 1) {
                // Consecutive day
                user.setCurrentStreak(user.getCurrentStreak() + 1);
                if (user.getCurrentStreak() > user.getLongestStreak()) {
                    user.setLongestStreak(user.getCurrentStreak());
                }
            } else if (daysBetween > 1) {
                // Streak broken
                user.setCurrentStreak(1);
            }
            // Same day = no change to streak
        }
        
        user.setLastActivity(now);
    }
    
    private void checkAndAwardAchievements(User user) {
        List<Achievement> allAchievements = achievementRepository.findByIsActiveTrue();
        
        for (Achievement achievement : allAchievements) {
            if (!userAchievementRepository.existsByUserAndAchievement(user, achievement)) {
                if (isAchievementEarned(user, achievement)) {
                    awardAchievement(user, achievement);
                }
            }
        }
    }
    
    private boolean isAchievementEarned(User user, Achievement achievement) {
        switch (achievement.getCategory()) {
            case SAVINGS_AMOUNT:
                BigDecimal totalSaved = savingsGoalRepository.getTotalSavedByUser(user);
                return totalSaved != null && totalSaved.compareTo(BigDecimal.valueOf(achievement.getRequirementValue())) >= 0;
                
            case GOAL_COMPLETION:
                Long completedGoals = savingsGoalRepository.countCompletedGoalsByUser(user);
                return completedGoals >= achievement.getRequirementValue();
                
            case STREAK:
                return user.getCurrentStreak() >= achievement.getRequirementValue();
                
            case CONSISTENCY:
                // Check if user has made transactions for X consecutive weeks
                LocalDateTime thirtyDaysAgo = LocalDateTime.now().minus(30, ChronoUnit.DAYS);
                Long recentTransactions = transactionRepository.countTransactionsSince(user, thirtyDaysAgo);
                return recentTransactions >= achievement.getRequirementValue();
                
            case MILESTONE:
                return user.getTotalPoints() >= achievement.getRequirementValue();
                
            default:
                return false;
        }
    }
    
    private void awardAchievement(User user, Achievement achievement) {
        UserAchievement userAchievement = new UserAchievement(user, achievement);
        userAchievementRepository.save(userAchievement);
        
        // Award points for the achievement
        user.setTotalPoints(user.getTotalPoints() + achievement.getPoints());
    }
    
    public List<UserAchievement> getUserAchievements(User user) {
        return userAchievementRepository.findByUserOrderByEarnedAtDesc(user);
    }
    
    public List<Achievement> getAvailableAchievements(User user) {
        return achievementRepository.findByIsActiveTrue();
    }
}
