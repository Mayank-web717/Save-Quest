package com.gamifiedsavings.service;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

import com.gamifiedsavings.model.Achievement;
import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.Transaction;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.repository.AchievementRepository;
import com.gamifiedsavings.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AchievementService {
    private final AchievementRepository achievementRepository;
    private final UserRepository userRepository;
    private User currentUser;

    @Autowired
    public AchievementService(AchievementRepository achievementRepository, UserRepository userRepository) {
        this.achievementRepository = achievementRepository;
        this.userRepository = userRepository;
        ensureDefaultAchievementsExist();
    }

    private void ensureDefaultAchievementsExist() {
        if (achievementRepository.findByUser(null).isEmpty()) {
            // Savings Achievements
            achievementRepository.save(Achievement.createSavingsAchievement(
                "First Save", "Make your first savings deposit", 1.0, 50));
            achievementRepository.save(Achievement.createSavingsAchievement(
                "Savings Beginner", "Save your first $100", 100.0, 100));
            achievementRepository.save(Achievement.createSavingsAchievement(
                "Savings Expert", "Save $1,000 in total", 1000.0, 500));
            achievementRepository.save(Achievement.createSavingsAchievement(
                "Savings Master", "Save $5,000 in total", 5000.0, 1000));

            // Goals Achievements
            achievementRepository.save(Achievement.createGoalsAchievement(
                "Goal Setter", "Create your first savings goal", 1, 50));
            achievementRepository.save(Achievement.createGoalsAchievement(
                "Goal Achiever", "Complete your first savings goal", 1, 100));
            achievementRepository.save(Achievement.createGoalsAchievement(
                "Goal Master", "Complete 5 savings goals", 5, 500));

            // Streak Achievements
            achievementRepository.save(Achievement.createStreakAchievement(
                "Weekly Saver", "Save money 7 days in a row", 7, 100));
            achievementRepository.save(Achievement.createStreakAchievement(
                "Monthly Saver", "Save money 30 days in a row", 30, 500));
            achievementRepository.save(Achievement.createStreakAchievement(
                "Savings Warrior", "Save money 100 days in a row", 100, 2000));

            // Milestone Achievements
            achievementRepository.save(Achievement.createMilestoneAchievement(
                "Bronze Saver", "Reach level 5", 5, 200));
            achievementRepository.save(Achievement.createMilestoneAchievement(
                "Silver Saver", "Reach level 10", 10, 500));
            achievementRepository.save(Achievement.createMilestoneAchievement(
                "Gold Saver", "Reach level 20", 20, 1000));
        }
    }

    private void createUserAchievements(User user) {
        List<Achievement> templates = achievementRepository.findByUser(null);
        for (Achievement template : templates) {
            Achievement userAchievement = new Achievement(
                template.getTitle(),
                template.getDescription(),
                template.getCategory(),
                template.getExperiencePoints(),
                template.getTargetValue()
            );
            userAchievement.setUser(user);
            achievementRepository.save(userAchievement);
        }
    }

    public List<Achievement> getAllAchievements() {
        if (currentUser == null) {
            return new ArrayList<>();
        }
        return achievementRepository.findByUser(currentUser);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (user != null) {
            // Copy template achievements for new user if they don't have any
            if (achievementRepository.findByUser(user).isEmpty()) {
                createUserAchievements(user);
            }
            // Load user's achievement progress
            loadUserProgress();
        }
    }

    private void loadUserProgress() {
        if (currentUser == null) return;
        
        List<Achievement> userAchievements = achievementRepository.findByUser(currentUser);
        
        // Reset progress
        userAchievements.forEach(a -> {
            a.setProgressValue(0.0);
            achievementRepository.save(a);
        });
        
        // Calculate total savings
        double totalSavings = currentUser.getTransactions().stream()
            .mapToDouble(Transaction::getAmount)
            .sum();
            
        // Update savings achievements
        updateSavingsProgress(totalSavings);
        
        // Update goals achievements
        int completedGoals = (int) currentUser.getSavingsGoals().stream()
            .filter(SavingsGoal::isCompleted)
            .count();
        updateGoalsProgress(completedGoals);
        
        // Update streak achievements
        int currentStreak = calculateCurrentStreak();
        updateStreakProgress(currentStreak);
        
        // Update milestone achievements
        updateMilestoneProgress(currentUser.getLevel());
    }

    private void updateSavingsProgress(double totalSavings) {
        if (currentUser == null) return;
        achievementRepository.findByUserAndCategory(
            currentUser, 
            Achievement.AchievementCategory.SAVINGS
        ).forEach(a -> {
            a.setProgressValue(totalSavings);
            achievementRepository.save(a);
        });
    }

    private void updateGoalsProgress(int completedGoals) {
        if (currentUser == null) return;
        achievementRepository.findByUserAndCategory(
            currentUser, 
            Achievement.AchievementCategory.GOALS
        ).forEach(a -> {
            a.setProgressValue(completedGoals);
            achievementRepository.save(a);
        });
    }

    private void updateStreakProgress(int currentStreak) {
        if (currentUser == null) return;
        achievementRepository.findByUserAndCategory(
            currentUser, 
            Achievement.AchievementCategory.STREAKS
        ).forEach(a -> {
            a.setProgressValue(currentStreak);
            achievementRepository.save(a);
        });
    }

    private void updateMilestoneProgress(int level) {
        if (currentUser == null) return;
        achievementRepository.findByUserAndCategory(
            currentUser, 
            Achievement.AchievementCategory.MILESTONES
        ).forEach(a -> {
            a.setProgressValue(level);
            achievementRepository.save(a);
        });
    }

    private int calculateCurrentStreak() {
        if (currentUser == null || currentUser.getTransactions().isEmpty()) {
            return 0;
        }
        
        // TODO: Implement streak calculation based on daily savings
        return 0;
    }

    public List<Achievement> getUnlockedAchievements() {
        if (currentUser == null) {
            return new ArrayList<>();
        }
        return achievementRepository.findByUserAndUnlockedTrue(currentUser);
    }

    public Optional<Achievement> checkForNewAchievements() {
        if (currentUser == null) {
            return Optional.empty();
        }
        List<Achievement> unlockedAchievements = achievementRepository.findByUserAndUnlockedTrue(currentUser);
        
        for (Achievement achievement : achievementRepository.findByUser(currentUser)) {
            if (!unlockedAchievements.contains(achievement) && 
                achievement.getProgressPercentage() >= 100.0) {
                achievement.setUnlocked(true);
                currentUser.addExperience(achievement.getExperiencePoints());
                userRepository.save(currentUser);
                achievementRepository.save(achievement);
                return Optional.of(achievement);
            }
        }
        return Optional.empty();
    }

    public int getTotalAchievements() {
        if (currentUser == null) {
            return 0;
        }
        return achievementRepository.findByUser(currentUser).size();
    }

    public int getUnlockedCount() {
        if (currentUser == null) {
            return 0;
        }
        return achievementRepository.findByUserAndUnlockedTrue(currentUser).size();
    }

    public int getTotalExperienceFromAchievements() {
        if (currentUser == null) {
            return 0;
        }
        return achievementRepository.findByUserAndUnlockedTrue(currentUser)
            .stream()
            .mapToInt(Achievement::getExperiencePoints)
            .sum();
    }

    private void createUserAchievements(User user) {
        List<Achievement> templates = achievementRepository.findByUserId(null);
        for (Achievement template : templates) {
            Achievement userAchievement = new Achievement(
                template.getTitle(),
                template.getDescription(),
                template.getCategory(),
                template.getExperiencePoints(),
                template.getTargetValue()
            );
            userAchievement.setUserId(user.getId().toString());
            achievementRepository.save(userAchievement);
        }
    }

    public List<Achievement> getAllAchievements() {
        if (currentUser == null) {
            return new ArrayList<>();
        }
        return achievementRepository.findByUserId(currentUser.getId().toString());
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (user != null) {
            // Copy template achievements for new user if they don't have any
            if (achievementRepository.findByUserId(user.getId().toString()).isEmpty()) {
                createUserAchievements(user);
            }
            // Load user's achievement progress
            loadUserProgress();
        }
    }

    private void loadUserProgress() {
        if (currentUser == null) return;
        
        String userId = currentUser.getId().toString();
        List<Achievement> userAchievements = achievementRepository.findByUserId(userId);
        
        // Reset progress
        userAchievements.forEach(a -> {
            a.setProgressValue(0.0);
            achievementRepository.save(a);
        });
        
        // Calculate total savings
        double totalSavings = currentUser.getTransactions().stream()
            .mapToDouble(Transaction::getAmount)
            .sum();
            
        // Update savings achievements
        updateSavingsProgress(totalSavings);
        
        // Update goals achievements
        int completedGoals = (int) currentUser.getSavingsGoals().stream()
            .filter(SavingsGoal::isCompleted)
            .count();
        updateGoalsProgress(completedGoals);
        
        // Update streak achievements
        int currentStreak = calculateCurrentStreak();
        updateStreakProgress(currentStreak);
        
        // Update milestone achievements
        updateMilestoneProgress(currentUser.getLevel());
    }

    private void updateSavingsProgress(double totalSavings) {
        if (currentUser == null) return;
        achievementRepository.findByUserIdAndCategory(
            currentUser.getId().toString(), 
            Achievement.AchievementCategory.SAVINGS
        ).forEach(a -> {
            a.setProgressValue(totalSavings);
            achievementRepository.save(a);
        });
    }

    private void updateGoalsProgress(int completedGoals) {
        if (currentUser == null) return;
        achievementRepository.findByUserIdAndCategory(
            currentUser.getId().toString(), 
            Achievement.AchievementCategory.GOALS
        ).forEach(a -> {
            a.setProgressValue(completedGoals);
            achievementRepository.save(a);
        });
    }

    private void updateStreakProgress(int currentStreak) {
        if (currentUser == null) return;
        achievementRepository.findByUserIdAndCategory(
            currentUser.getId().toString(), 
            Achievement.AchievementCategory.STREAKS
        ).forEach(a -> {
            a.setProgressValue(currentStreak);
            achievementRepository.save(a);
        });
    }

    private void updateMilestoneProgress(int level) {
        if (currentUser == null) return;
        achievementRepository.findByUserIdAndCategory(
            currentUser.getId().toString(), 
            Achievement.AchievementCategory.MILESTONES
        ).forEach(a -> {
            a.setProgressValue(level);
            achievementRepository.save(a);
        });
    }

    private int calculateCurrentStreak() {
        if (currentUser == null || currentUser.getTransactions().isEmpty()) {
            return 0;
        }
        
        // TODO: Implement streak calculation based on daily savings
        return 0;
    }

    public List<Achievement> getUnlockedAchievements() {
        if (currentUser == null) {
            return new ArrayList<>();
        }
        return achievementRepository.findByUserIdAndUnlockedTrue(currentUser.getId().toString());
    }

    public Optional<Achievement> checkForNewAchievements() {
        if (currentUser == null) {
            return Optional.empty();
        }
        String userId = currentUser.getId().toString();
        List<Achievement> unlockedAchievements = achievementRepository.findByUserIdAndUnlockedTrue(userId);
        
        for (Achievement achievement : achievementRepository.findByUserId(userId)) {
            if (!unlockedAchievements.contains(achievement) && 
                achievement.getProgressPercentage() >= 100.0) {
                achievement.setUnlocked(true);
                currentUser.addExperience(achievement.getExperiencePoints());
                userRepository.save(currentUser);
                achievementRepository.save(achievement);
                return Optional.of(achievement);
            }
        }
        return Optional.empty();
    }

    public int getTotalAchievements() {
        if (currentUser == null) {
            return 0;
        }
        return achievementRepository.findByUserId(currentUser.getId().toString()).size();
    }

    public int getUnlockedCount() {
        if (currentUser == null) {
            return 0;
        }
        return achievementRepository.findByUserIdAndUnlockedTrue(currentUser.getId().toString()).size();
    }

    public int getTotalExperienceFromAchievements() {
        if (currentUser == null) {
            return 0;
        }
        return achievementRepository.findByUserIdAndUnlockedTrue(currentUser.getId().toString())
            .stream()
            .mapToInt(Achievement::getExperiencePoints)
            .sum();
    }
}