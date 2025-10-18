package com.gamifiedsavings.service;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import com.gamifiedsavings.config.AppConfig;

public class DatabaseServiceLocator {
    private static DatabaseServiceLocator instance;
    private final ApplicationContext context;

    private DatabaseServiceLocator() {
        context = new AnnotationConfigApplicationContext(AppConfig.class);
    }

    public static DatabaseServiceLocator getInstance() {
        if (instance == null) {
            instance = new DatabaseServiceLocator();
        }
        return instance;
    }

    public UserService getUserService() {
        return context.getBean(UserService.class);
    }

    public AchievementService getAchievementService() {
        return context.getBean(AchievementService.class);
    }

    public SavingsGoalService getSavingsGoalService() {
        return context.getBean(SavingsGoalService.class);
    }

    public TransactionService getTransactionService() {
        return context.getBean(TransactionService.class);
    }
}