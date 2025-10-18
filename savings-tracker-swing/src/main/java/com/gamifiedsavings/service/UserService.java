package com.gamifiedsavings.service;

import com.gamifiedsavings.model.User;
import com.gamifiedsavings.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String username, String password, String email) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(password); // In real app, hash the password
        user.setEmail(email);
        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean validateUser(String username, String password) {
        return userRepository.findByUsernameAndPasswordHash(username, password).isPresent();
    }

    public void addExperience(User user, int amount) {
        user.addExperience(amount);
        userRepository.save(user);
    }

    public User save(User user) {
        return userRepository.save(user);
    }
}