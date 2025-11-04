package com.gamifiedsavings.service;

import com.gamifiedsavings.model.User;
import com.gamifiedsavings.repository.UserRepositorySwing;
import com.gamifiedsavings.repository.UserRepositoryImpl;
import com.gamifiedsavings.repository.SavingsGoalRepositorySwing;
import com.gamifiedsavings.repository.SavingsGoalRepositorySwingImpl;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class DatabaseServiceLocator {
    private static UserServiceSwing userService;
    private static SavingsGoalServiceSwing savingsGoalService;
    private static AchievementService achievementService;
    private static SessionFactory sessionFactory;
    private static PasswordEncoder passwordEncoder;
    
    static {
        try {
            // Initialize Hibernate
            Configuration configuration = new Configuration();
            // Load configuration from classpath
            configuration.configure("/hibernate.cfg.xml");
            
            // Add all entity classes
            configuration.addAnnotatedClass(com.gamifiedsavings.model.User.class);
            configuration.addAnnotatedClass(com.gamifiedsavings.model.UserAchievement.class);
            configuration.addAnnotatedClass(com.gamifiedsavings.model.Achievement.class);
            configuration.addAnnotatedClass(com.gamifiedsavings.model.SavingsGoal.class);
            configuration.addAnnotatedClass(com.gamifiedsavings.model.Transaction.class);
            
            // Build the SessionFactory
            sessionFactory = configuration.buildSessionFactory(
                new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties())
                    .build()
            );
            
            // Initialize password encoder
            passwordEncoder = new BCryptPasswordEncoder();
            
            // Initialize repositories
            UserRepositorySwing userRepository = new UserRepositoryImpl(sessionFactory);
            SavingsGoalRepositorySwing savingsGoalRepository = new SavingsGoalRepositorySwingImpl(sessionFactory);
            
            // Initialize services
            userService = new UserServiceSwing();
            userService.setUserRepository(userRepository);
            userService.setPasswordEncoder(passwordEncoder);
            
            savingsGoalService = new SavingsGoalServiceSwing();
            savingsGoalService.setSavingsGoalRepository(savingsGoalRepository);
            
            achievementService = new AchievementService(sessionFactory, userRepository);
            
            System.out.println("✓ All services initialized successfully");
            
        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed: " + ex);
            ex.printStackTrace();
            throw new ExceptionInInitializerError(ex);
        }
    }
    
    public static UserServiceSwing getUserService() {
        if (userService == null) {
            throw new IllegalStateException("UserService not initialized");
        }
        return userService;
    }
    
    public static SavingsGoalServiceSwing getSavingsGoalService() {
        if (savingsGoalService == null) {
            throw new IllegalStateException("SavingsGoalService not initialized");
        }
        return savingsGoalService;
    }
    
    public static AchievementService getAchievementService() {
        if (achievementService == null) {
            throw new IllegalStateException("AchievementService not initialized");
        }
        return achievementService;
    }
    
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
    
    public static PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }
    
    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}