package com.gamifiedsavings.service;

import com.gamifiedsavings.model.Achievement;
import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.repository.AchievementRepository;
import com.gamifiedsavings.repository.SavingsGoalRepository;
import com.gamifiedsavings.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
@Profile("demo")
public class DataInitializationService implements CommandLineRunner {
    
    @Autowired
    private AchievementRepository achievementRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SavingsGoalRepository savingsGoalRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        initializeData();
    }
    
    public void initializeData() {
        // Initialize achievements if they don't exist
        if (achievementRepository.count() == 0) {
            initializeAchievements();
        }
        
        // Create demo user if it doesn't exist
        createDemoUser();
    }
    
    private void createDemoUser() {
        Optional<User> existingUser = userRepository.findByUsername("demo");
        
        if (existingUser.isEmpty()) {
            // Create demo user
            User demoUser = new User();
            demoUser.setUsername("demo");
            demoUser.setEmail("demo@example.com");
            demoUser.setPassword(passwordEncoder.encode("demo123"));
            demoUser.setFirstName("Demo");
            demoUser.setLastName("User");
            demoUser.setTotalPoints(250);
            demoUser.setCurrentStreak(5);
            demoUser.setLongestStreak(12);
            
            User savedUser = userRepository.save(demoUser);
            
            // Create sample goals for demo user
            createDemoGoals(savedUser);
        }
    }
    
    private void createDemoGoals(User user) {
        // Emergency Fund Goal
        SavingsGoal emergencyFund = new SavingsGoal();
        emergencyFund.setGoalName("Emergency Fund");
        emergencyFund.setDescription("Save for unexpected expenses and emergencies");
        emergencyFund.setTargetAmount(BigDecimal.valueOf(1000));
        emergencyFund.setCurrentAmount(BigDecimal.valueOf(350));
        emergencyFund.setTargetDate(LocalDate.now().plusMonths(6));
        emergencyFund.setPriority(SavingsGoal.Priority.HIGH);
        emergencyFund.setStatus(SavingsGoal.GoalStatus.ACTIVE);
        emergencyFund.setUser(user);
        savingsGoalRepository.save(emergencyFund);
        
        // Vacation Goal
        SavingsGoal vacation = new SavingsGoal();
        vacation.setGoalName("Dream Vacation");
        vacation.setDescription("Save for a trip to Europe");
        vacation.setTargetAmount(BigDecimal.valueOf(2500));
        vacation.setCurrentAmount(BigDecimal.valueOf(750));
        vacation.setTargetDate(LocalDate.now().plusMonths(12));
        vacation.setPriority(SavingsGoal.Priority.MEDIUM);
        vacation.setStatus(SavingsGoal.GoalStatus.ACTIVE);
        vacation.setUser(user);
        savingsGoalRepository.save(vacation);
        
        // New Car Goal
        SavingsGoal newCar = new SavingsGoal();
        newCar.setGoalName("New Car");
        newCar.setDescription("Save for a reliable car");
        newCar.setTargetAmount(BigDecimal.valueOf(15000));
        newCar.setCurrentAmount(BigDecimal.valueOf(2500));
        newCar.setTargetDate(LocalDate.now().plusMonths(18));
        newCar.setPriority(SavingsGoal.Priority.MEDIUM);
        newCar.setStatus(SavingsGoal.GoalStatus.ACTIVE);
        newCar.setUser(user);
        savingsGoalRepository.save(newCar);
    }
    
    // Savings Amount Achievements
    private void createAchievement(String name, String description, Integer points, 
                                  Achievement.BadgeType badgeType, Achievement.AchievementCategory category, 
                                  Integer requirementValue) {
        Achievement achievement = new Achievement(name, description, points, badgeType, category);
        achievement.setRequirementValue(requirementValue);
        achievementRepository.save(achievement);
    }
    
    private void initializeAchievements() {
        // Savings Amount Achievements
        createAchievement("First Dollar", "Save your first dollar!", 10, 
                         Achievement.BadgeType.BRONZE, Achievement.AchievementCategory.SAVINGS_AMOUNT, 1);
        
        createAchievement("Century Saver", "Save $100!", 50, 
                         Achievement.BadgeType.SILVER, Achievement.AchievementCategory.SAVINGS_AMOUNT, 100);
        
        createAchievement("Half Grand", "Save $500!", 100, 
                         Achievement.BadgeType.GOLD, Achievement.AchievementCategory.SAVINGS_AMOUNT, 500);
        
        createAchievement("Grand Saver", "Save $1,000!", 200, 
                         Achievement.BadgeType.PLATINUM, Achievement.AchievementCategory.SAVINGS_AMOUNT, 1000);
        
        createAchievement("Five Grand Master", "Save $5,000!", 500, 
                         Achievement.BadgeType.DIAMOND, Achievement.AchievementCategory.SAVINGS_AMOUNT, 5000);
        
        // Goal Completion Achievements
        createAchievement("Goal Getter", "Complete your first savings goal!", 25, 
                         Achievement.BadgeType.BRONZE, Achievement.AchievementCategory.GOAL_COMPLETION, 1);
        
        createAchievement("Triple Threat", "Complete 3 savings goals!", 75, 
                         Achievement.BadgeType.SILVER, Achievement.AchievementCategory.GOAL_COMPLETION, 3);
        
        createAchievement("Goal Machine", "Complete 5 savings goals!", 150, 
                         Achievement.BadgeType.GOLD, Achievement.AchievementCategory.GOAL_COMPLETION, 5);
        
        createAchievement("Achievement Hunter", "Complete 10 savings goals!", 300, 
                         Achievement.BadgeType.PLATINUM, Achievement.AchievementCategory.GOAL_COMPLETION, 10);
        
        // Streak Achievements
        createAchievement("Streak Starter", "Maintain a 3-day saving streak!", 15, 
                         Achievement.BadgeType.BRONZE, Achievement.AchievementCategory.STREAK, 3);
        
        createAchievement("Week Warrior", "Maintain a 7-day saving streak!", 35, 
                         Achievement.BadgeType.SILVER, Achievement.AchievementCategory.STREAK, 7);
        
        createAchievement("Fortnight Fighter", "Maintain a 14-day saving streak!", 70, 
                         Achievement.BadgeType.GOLD, Achievement.AchievementCategory.STREAK, 14);
        
        createAchievement("Monthly Master", "Maintain a 30-day saving streak!", 150, 
                         Achievement.BadgeType.PLATINUM, Achievement.AchievementCategory.STREAK, 30);
        
        createAchievement("Streak Legend", "Maintain a 100-day saving streak!", 500, 
                         Achievement.BadgeType.DIAMOND, Achievement.AchievementCategory.STREAK, 100);
        
        // Consistency Achievements
        createAchievement("Consistent Saver", "Make 5 transactions in a month!", 20, 
                         Achievement.BadgeType.BRONZE, Achievement.AchievementCategory.CONSISTENCY, 5);
        
        createAchievement("Regular Contributor", "Make 10 transactions in a month!", 40, 
                         Achievement.BadgeType.SILVER, Achievement.AchievementCategory.CONSISTENCY, 10);
        
        createAchievement("Savings Enthusiast", "Make 20 transactions in a month!", 80, 
                         Achievement.BadgeType.GOLD, Achievement.AchievementCategory.CONSISTENCY, 20);
        
        // Milestone Achievements
        createAchievement("Point Collector", "Earn 100 points!", 25, 
                         Achievement.BadgeType.BRONZE, Achievement.AchievementCategory.MILESTONE, 100);
        
        createAchievement("Point Accumulator", "Earn 500 points!", 50, 
                         Achievement.BadgeType.SILVER, Achievement.AchievementCategory.MILESTONE, 500);
        
        createAchievement("Point Master", "Earn 1,000 points!", 100, 
                         Achievement.BadgeType.GOLD, Achievement.AchievementCategory.MILESTONE, 1000);
        
        createAchievement("Point Legend", "Earn 5,000 points!", 250, 
                         Achievement.BadgeType.PLATINUM, Achievement.AchievementCategory.MILESTONE, 5000);
    }
}
