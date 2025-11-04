package com.gamifiedsavings.repository;

import com.gamifiedsavings.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User operations in Swing application
 */
public interface UserRepositorySwing {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findTopUsersByPoints();
    List<User> findTopUsersByStreak();
    User save(User user);
    Optional<User> findById(Long id);
}
