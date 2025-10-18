package com.gamifiedsavings.model;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column
    private String email;

    @Column(nullable = false)
    private int level;

    @Column(nullable = false)
    private int experience;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Transaction> transactions;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<SavingsGoal> savingsGoals;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Achievement> achievements;

    // JPA requires a no-args constructor
    protected User() {
        this.transactions = new ArrayList<>();
        this.savingsGoals = new ArrayList<>();
        this.achievements = new ArrayList<>();
    }

    public User(String username, String password, String email) {
        this();
        this.username = username;
        this.password = password;
        this.email = email;
        this.level = 1;
        this.experience = 0;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getLevel() {
        return level;
    }

    protected void setLevel(int level) {
        this.level = level;
    }

    public int getExperience() {
        return experience;
    }

    protected void setExperience(int experience) {
        this.experience = experience;
    }

    public void addExperience(int amount) {
        this.experience += amount;
        checkLevelUp();
    }

    private void checkLevelUp() {
        int experienceToNextLevel = calculateExperienceToNextLevel();
        while (experience >= experienceToNextLevel) {
            level++;
            experience -= experienceToNextLevel;
            experienceToNextLevel = calculateExperienceToNextLevel();
        }
    }

    private int calculateExperienceToNextLevel() {
        return level * 1000; // Simple linear progression
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public void addTransaction(Transaction transaction) {
        transaction.setUser(this);
        transactions.add(transaction);
    }

    public List<SavingsGoal> getSavingsGoals() {
        return new ArrayList<>(savingsGoals);
    }

    public void addSavingsGoal(SavingsGoal goal) {
        goal.setUser(this);
        savingsGoals.add(goal);
    }

    public List<Achievement> getAchievements() {
        return new ArrayList<>(achievements);
    }

    public void addAchievement(Achievement achievement) {
        achievement.setUser(this);
        achievements.add(achievement);
    }

    public double getTotalSavings() {
        return transactions.stream()
            .filter(t -> t.getType() == Transaction.TransactionType.DEPOSIT)
            .mapToDouble(Transaction::getAmount)
            .sum();
    }
}