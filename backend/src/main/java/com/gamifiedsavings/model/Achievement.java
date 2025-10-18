package com.gamifiedsavings.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "achievements")
public class Achievement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(unique = true)
    private String name;
    
    @NotBlank
    private String description;
    
    @NotNull
    private Integer points;
    
    @Enumerated(EnumType.STRING)
    private BadgeType badgeType;
    
    @Column(name = "icon_url")
    private String iconUrl;
    
    @Enumerated(EnumType.STRING)
    private AchievementCategory category;
    
    @Column(name = "requirement_value")
    private Integer requirementValue;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "achievement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<UserAchievement> userAchievements = new ArrayList<>();
    
    public enum BadgeType {
        BRONZE, SILVER, GOLD, PLATINUM, DIAMOND
    }
    
    public enum AchievementCategory {
        SAVINGS_AMOUNT,    // Based on total amount saved
        GOAL_COMPLETION,   // Based on goals completed
        STREAK,           // Based on consecutive days/weeks
        CONSISTENCY,      // Based on regular savings
        MILESTONE,        // Special milestones
        CHALLENGE         // Challenge-based achievements
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Constructors
    public Achievement() {}
    
    public Achievement(String name, String description, Integer points, BadgeType badgeType, AchievementCategory category) {
        this.name = name;
        this.description = description;
        this.points = points;
        this.badgeType = badgeType;
        this.category = category;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    
    public BadgeType getBadgeType() { return badgeType; }
    public void setBadgeType(BadgeType badgeType) { this.badgeType = badgeType; }
    
    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
    
    public AchievementCategory getCategory() { return category; }
    public void setCategory(AchievementCategory category) { this.category = category; }
    
    public Integer getRequirementValue() { return requirementValue; }
    public void setRequirementValue(Integer requirementValue) { this.requirementValue = requirementValue; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public List<UserAchievement> getUserAchievements() { return userAchievements; }
    public void setUserAchievements(List<UserAchievement> userAchievements) { this.userAchievements = userAchievements; }
}
