package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    
    List<Achievement> findByIsActiveTrue();
    
    List<Achievement> findByCategory(Achievement.AchievementCategory category);
    
    Optional<Achievement> findByName(String name);
    
    List<Achievement> findByBadgeType(Achievement.BadgeType badgeType);
}
