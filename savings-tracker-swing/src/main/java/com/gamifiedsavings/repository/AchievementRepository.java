package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.Achievement;
import com.gamifiedsavings.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByUser(User user);
    List<Achievement> findByUserAndUnlockedTrue(User user);
    List<Achievement> findByUserAndCategory(User user, Achievement.AchievementCategory category);
    List<Achievement> findByCategory(Achievement.AchievementCategory category);
}