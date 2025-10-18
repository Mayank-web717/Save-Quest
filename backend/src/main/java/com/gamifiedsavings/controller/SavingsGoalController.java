package com.gamifiedsavings.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamifiedsavings.dto.SavingsGoalRequest;
import com.gamifiedsavings.dto.TransactionRequest;
import com.gamifiedsavings.dto.TransactionResponse;
import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.model.Transaction;
import com.gamifiedsavings.model.User;
import com.gamifiedsavings.security.UserPrincipal;
import com.gamifiedsavings.service.SavingsGoalService;
import com.gamifiedsavings.service.UserService;

import jakarta.validation.Valid;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/goals")
public class SavingsGoalController {
    
    @Autowired
    private SavingsGoalService savingsGoalService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public ResponseEntity<List<SavingsGoal>> getAllGoals(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<SavingsGoal> goals = savingsGoalService.getUserGoals(user);
        return ResponseEntity.ok(goals);
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<SavingsGoal>> getActiveGoals(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<SavingsGoal> goals = savingsGoalService.getActiveGoals(user);
        return ResponseEntity.ok(goals);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getGoal(@PathVariable Long id, Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            Optional<SavingsGoal> goal = savingsGoalService.getGoalById(id);
            
            if (goal.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            if (!goal.get().getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            return ResponseEntity.ok(goal.get());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createGoal(@Valid @RequestBody SavingsGoalRequest request, 
                                       Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            
            SavingsGoal goal = new SavingsGoal();
            goal.setGoalName(request.getGoalName());
            goal.setDescription(request.getDescription());
            goal.setTargetAmount(request.getTargetAmount());
            goal.setTargetDate(request.getTargetDate());
            goal.setPriority(request.getPriority());
            goal.setUser(user);
            
            SavingsGoal savedGoal = savingsGoalService.createGoal(goal);
            return ResponseEntity.ok(savedGoal);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateGoal(@PathVariable Long id, 
                                       @Valid @RequestBody SavingsGoalRequest request,
                                       Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            Optional<SavingsGoal> goalOpt = savingsGoalService.getGoalById(id);
            
            if (goalOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            SavingsGoal goal = goalOpt.get();
            if (!goal.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            goal.setGoalName(request.getGoalName());
            goal.setDescription(request.getDescription());
            goal.setTargetAmount(request.getTargetAmount());
            goal.setTargetDate(request.getTargetDate());
            goal.setPriority(request.getPriority());
            
            SavingsGoal updatedGoal = savingsGoalService.updateGoal(goal);
            return ResponseEntity.ok(updatedGoal);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGoal(@PathVariable Long id, Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            Optional<SavingsGoal> goalOpt = savingsGoalService.getGoalById(id);
            
            if (goalOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            if (!goalOpt.get().getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            savingsGoalService.deleteGoal(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Goal deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/{id}/deposit")
    public ResponseEntity<?> addSavings(@PathVariable Long id, 
                                       @Valid @RequestBody TransactionRequest request,
                                       Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            Transaction transaction = savingsGoalService.addSavings(id, request.getAmount(), 
                                                                   request.getDescription(), user);
            TransactionResponse response = new TransactionResponse(transaction);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<?> withdrawSavings(@PathVariable Long id, 
                                            @Valid @RequestBody TransactionRequest request,
                                            Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            Transaction transaction = savingsGoalService.withdrawSavings(id, request.getAmount(), 
                                                                        request.getDescription(), user);
            TransactionResponse response = new TransactionResponse(transaction);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/{id}/transactions")
    public ResponseEntity<?> getGoalTransactions(@PathVariable Long id, Authentication authentication) {
        try {
            User user = getCurrentUser(authentication);
            List<Transaction> transactions = savingsGoalService.getGoalTransactions(id, user);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    private User getCurrentUser(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userService.findById(userPrincipal.getId()).orElseThrow();
    }
}
