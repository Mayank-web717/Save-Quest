package com.gamifiedsavings.service;

import com.gamifiedsavings.model.Achievement;
import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.model.UserAchievement;
import com.gamifiedsavings.repository.UserRepositorySwing;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing achievements and awarding them to users
 */
public class AchievementService {
    
    private final SessionFactory sessionFactory;
    private final UserRepositorySwing userRepository;
    
    public AchievementService(SessionFactory sessionFactory, UserRepositorySwing userRepository) {
        this.sessionFactory = sessionFactory;
        this.userRepository = userRepository;
    }
    
    /**
     * Check and award all applicable achievements for a user
     */
    public List<Achievement> checkAndAwardAchievements(User user) {
        List<Achievement> newlyEarned = new ArrayList<>();
        
        try (Session session = sessionFactory.openSession()) {
            // Get all achievements (don't filter by isActive to avoid bit(1) issues)
            List<Achievement> allAchievements = session.createQuery(
                "FROM Achievement", Achievement.class)
                .getResultList();
            
            // Get user's existing achievements
            List<Long> earnedAchievementIds = session.createQuery(
                "SELECT ua.achievement.id FROM UserAchievement ua WHERE ua.user.id = :userId", Long.class)
                .setParameter("userId", user.getId())
                .getResultList();
            
            // Calculate user stats
            BigDecimal totalSaved = calculateTotalSaved(session, user);
            int completedGoals = countCompletedGoals(session, user);
            int currentStreak = user.getCurrentStreak() != null ? user.getCurrentStreak() : 0;
            
            System.out.println("=== Checking Achievements ===");
            System.out.println("User: " + user.getUsername());
            System.out.println("Total Saved: $" + totalSaved);
            System.out.println("Completed Goals: " + completedGoals);
            System.out.println("Current Streak: " + currentStreak);
            System.out.println("Already Earned: " + earnedAchievementIds.size() + " achievements");
            
            // Check each achievement
            for (Achievement achievement : allAchievements) {
                // Skip if already earned
                if (earnedAchievementIds.contains(achievement.getId())) {
                    continue;
                }
                
                // Check if user qualifies
                boolean qualifies = false;
                switch (achievement.getCategory()) {
                    case SAVINGS_AMOUNT:
                        qualifies = totalSaved.compareTo(BigDecimal.valueOf(achievement.getRequirementValue())) >= 0;
                        break;
                    case GOAL_COMPLETION:
                        qualifies = completedGoals >= achievement.getRequirementValue();
                        break;
                    case STREAK:
                        qualifies = currentStreak >= achievement.getRequirementValue();
                        break;
                    default:
                        break;
                }
                
                if (qualifies) {
                    System.out.println("✓ Earned: " + achievement.getName());
                    awardAchievement(user, achievement);
                    newlyEarned.add(achievement);
                }
            }
            
            System.out.println("Newly earned: " + newlyEarned.size() + " achievements");
            System.out.println("============================");
            
        } catch (Exception e) {
            System.err.println("Error checking achievements: " + e.getMessage());
            e.printStackTrace();
        }
        
        return newlyEarned;
    }
    
    /**
     * Award a specific achievement to a user
     */
    private void awardAchievement(User user, Achievement achievement) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // Create UserAchievement record
            UserAchievement userAchievement = new UserAchievement();
            userAchievement.setUser(user);
            userAchievement.setAchievement(achievement);
            userAchievement.setEarnedAt(LocalDateTime.now());
            userAchievement.setPointsEarned(achievement.getPoints());
            
            session.persist(userAchievement);
            
            // Award points to user
            User managedUser = session.get(User.class, user.getId());
            int currentPoints = managedUser.getTotalPoints() != null ? managedUser.getTotalPoints() : 0;
            managedUser.setTotalPoints(currentPoints + achievement.getPoints());
            session.merge(managedUser);
            
            transaction.commit();
            
            // Update the user object in memory
            user.setTotalPoints(managedUser.getTotalPoints());
            
            System.out.println("Awarded '" + achievement.getName() + "' (" + achievement.getPoints() + " points) to " + user.getUsername());
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Error awarding achievement: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    
    /**
     * Calculate total amount saved by user across all goals
     */
    private BigDecimal calculateTotalSaved(Session session, User user) {
        Query<BigDecimal> query = session.createQuery(
            "SELECT SUM(sg.currentAmount) FROM SavingsGoal sg WHERE sg.user.id = :userId",
            BigDecimal.class);
        query.setParameter("userId", user.getId());
        BigDecimal result = query.uniqueResult();
        return result != null ? result : BigDecimal.ZERO;
    }
    
    /**
     * Count completed goals for user
     */
    private int countCompletedGoals(Session session, User user) {
        Query<Long> query = session.createQuery(
            "SELECT COUNT(sg) FROM SavingsGoal sg WHERE sg.user.id = :userId AND sg.status = :status",
            Long.class);
        query.setParameter("userId", user.getId());
        query.setParameter("status", SavingsGoal.GoalStatus.COMPLETED);
        Long result = query.uniqueResult();
        return result != null ? result.intValue() : 0;
    }
    
    /**
     * Get all achievements earned by a user
     */
    public List<UserAchievement> getUserAchievements(User user) {
        try (Session session = sessionFactory.openSession()) {
            Query<UserAchievement> query = session.createQuery(
                "FROM UserAchievement ua WHERE ua.user.id = :userId ORDER BY ua.earnedAt DESC",
                UserAchievement.class);
            query.setParameter("userId", user.getId());
            return query.getResultList();
        } catch (Exception e) {
            System.err.println("Error getting user achievements: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
