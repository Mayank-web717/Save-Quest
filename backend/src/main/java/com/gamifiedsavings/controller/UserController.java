package com.gamifiedsavings.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamifiedsavings.dto.DashboardResponse;
import com.gamifiedsavings.dto.UserResponse;
import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.model.UserAchievement;
import com.gamifiedsavings.security.UserPrincipal;
import com.gamifiedsavings.service.GamificationService;
import com.gamifiedsavings.service.SavingsGoalService;
import com.gamifiedsavings.service.UserService;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SavingsGoalService savingsGoalService;
    
    @Autowired
    private GamificationService gamificationService;
    
    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getUserProfile(Authentication authentication) {
        User user = getCurrentUser(authentication);
        UserResponse userResponse = new UserResponse(user);
        return ResponseEntity.ok(userResponse);
    }
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            
            UserResponse userResponse = new UserResponse(user);
            
            BigDecimal totalSavings;
            try {
                totalSavings = savingsGoalService.getTotalSavings(user);
            } catch (Exception e) {
                totalSavings = BigDecimal.ZERO;
            }
            
            List<SavingsGoal> activeGoals;
            try {
                activeGoals = savingsGoalService.getActiveGoals(user);
            } catch (Exception e) {
                activeGoals = new ArrayList<>();
            }
            
            List<SavingsGoal> completedGoals;
            try {
                completedGoals = savingsGoalService.getCompletedGoals(user);
            } catch (Exception e) {
                completedGoals = new ArrayList<>();
            }
            
            List<UserAchievement> recentAchievements;
            try {
                recentAchievements = gamificationService.getUserAchievements(user);
            } catch (Exception e) {
                recentAchievements = new ArrayList<>();
            }
            
            DashboardResponse dashboard = new DashboardResponse(userResponse, totalSavings, 
                                                              activeGoals, completedGoals, recentAchievements);
            
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Dashboard loading failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/achievements")
    public ResponseEntity<List<UserAchievement>> getUserAchievements(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<UserAchievement> achievements = gamificationService.getUserAchievements(user);
        return ResponseEntity.ok(achievements);
    }
    
    @GetMapping("/leaderboard/points")
    public ResponseEntity<List<User>> getPointsLeaderboard() {
        List<User> topUsers = userService.getTopUsersByPoints();
        return ResponseEntity.ok(topUsers.subList(0, Math.min(10, topUsers.size())));
    }
    
    @GetMapping("/leaderboard/streaks")
    public ResponseEntity<List<User>> getStreaksLeaderboard() {
        List<User> topUsers = userService.getTopUsersByStreak();
        return ResponseEntity.ok(topUsers.subList(0, Math.min(10, topUsers.size())));
    }
    
    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(@RequestBody Map<String, String> updates, 
                                          Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            
            if (updates.containsKey("firstName")) {
                user.setFirstName(updates.get("firstName"));
            }
            if (updates.containsKey("lastName")) {
                user.setLastName(updates.get("lastName"));
            }
            if (updates.containsKey("email")) {
                user.setEmail(updates.get("email"));
            }
            
            User updatedUser = userService.updateUser(user);
            return ResponseEntity.ok(new UserResponse(updatedUser));
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    private User getCurrentUser(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userService.findById(userPrincipal.getId()).orElseThrow();
    }
}
