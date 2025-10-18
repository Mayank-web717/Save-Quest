package com.gamifiedsavings.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/test")
public class TestController {
    
    private static final Logger logger = LoggerFactory.getLogger(TestController.class);
    
    @Autowired
    private DataSource dataSource;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        logger.info("Health check endpoint called");
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Backend server is running");
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        
        logger.info("Returning health check response: {}", response);
        return ResponseEntity.ok()
            .header("Access-Control-Allow-Origin", "*")
            .header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
            .header("Access-Control-Allow-Headers", "*")
            .body(response);
    }
    
    @GetMapping("/db-status")
    public ResponseEntity<Map<String, Object>> databaseStatus() {
        Map<String, Object> response = new HashMap<>();
        boolean isConnected = false;
        String dbInfo = "";
        
        try {
            // Test database connection
            String dbProduct = jdbcTemplate.queryForObject("SELECT VERSION()", String.class);
            isConnected = true;
            dbInfo = dbProduct;
            
            response.put("connected", true);
            response.put("database", dbInfo);
            response.put("message", "Database connection successful");
        } catch (Exception e) {
            response.put("connected", false);
            response.put("error", e.getMessage());
            response.put("message", "Database connection failed");
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/echo")
    public ResponseEntity<Map<String, Object>> echo(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        response.put("received", request);
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }
}
