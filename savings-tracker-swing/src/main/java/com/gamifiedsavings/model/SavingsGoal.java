package com.gamifiedsavings.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "savings_goals")
public class SavingsGoal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column
    private String description;

    @Column(name = "target_amount", nullable = false)
    private double targetAmount;

    @Column(name = "current_amount", nullable = false)
    private double currentAmount;

    @Column(nullable = false)
    private LocalDateTime deadline;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // JPA requires a no-args constructor
    protected SavingsGoal() {
        this.currentAmount = 0.0;
        this.completed = false;
    }

    public SavingsGoal(String name, String description, double targetAmount, LocalDateTime deadline) {
        this();
        this.name = name;
        this.description = description;
        this.targetAmount = targetAmount;
        this.deadline = deadline;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(double targetAmount) {
        this.targetAmount = targetAmount;
    }

    public double getCurrentAmount() {
        return currentAmount;
    }

    public void setCurrentAmount(double currentAmount) {
        this.currentAmount = currentAmount;
        if (!completed && currentAmount >= targetAmount) {
            completed = true;
            completedDate = LocalDateTime.now();
        }
    }

    public void addAmount(double amount) {
        setCurrentAmount(currentAmount + amount);
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    protected void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    protected void setCompletedDate(LocalDateTime completedDate) {
        this.completedDate = completedDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public double getProgress() {
        return (currentAmount / targetAmount) * 100.0;
    }

    public boolean isOverdue() {
        return !completed && LocalDateTime.now().isAfter(deadline);
    }
}