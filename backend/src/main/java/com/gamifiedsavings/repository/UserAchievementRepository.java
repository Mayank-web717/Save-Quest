package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.Achievement;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.model.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    
    List<UserAchievement> findByUserOrderByEarnedAtDesc(User user);
    
    boolean existsByUserAndAchievement(User user, Achievement achievement);
    
    @Query("SELECT ua FROM UserAchievement ua WHERE ua.user = :user ORDER BY ua.earnedAt DESC")
    List<UserAchievement> findRecentAchievementsByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(ua) FROM UserAchievement ua WHERE ua.user = :user")
    Long countAchievementsByUser(@Param("user") User user);
}
