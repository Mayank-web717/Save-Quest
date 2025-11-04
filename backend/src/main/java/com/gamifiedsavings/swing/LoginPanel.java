package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import com.gamifiedsavings.service.DatabaseServiceLocator;
import com.gamifiedsavings.service.UserServiceSwing;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class LoginPanel extends JPanel {
    private final SavingsTrackerApp mainApp;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JButton registerButton;
    private final Color accentColor = new Color(70, 130, 180);

    public LoginPanel(SavingsTrackerApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 250));
        setBorder(new EmptyBorder(40, 60, 40, 60));

        // Center panel with card-like appearance
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(30, 40, 30, 40)
        ));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title
        JLabel titleLabel = new JLabel("Welcome Back!");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(accentColor);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 5, 20, 5);
        formPanel.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Login to track your savings journey");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 5, 30, 5);
        formPanel.add(subtitleLabel, gbc);

        // Username field
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(5, 5, 5, 5);
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(usernameLabel, gbc);

        usernameField = createStyledTextField();
        gbc.gridy = 3;
        formPanel.add(usernameField, gbc);

        // Password field
        gbc.gridy = 4;
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(passwordLabel, gbc);

        passwordField = createStyledPasswordField();
        gbc.gridy = 5;
        formPanel.add(passwordField, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        loginButton = createStyledButton("Login", accentColor, Color.WHITE);
        registerButton = createStyledButton("Register", Color.WHITE, accentColor);

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridy = 6;
        gbc.insets = new Insets(25, 5, 5, 5);
        formPanel.add(buttonPanel, gbc);

        // Add form to center panel
        centerPanel.add(formPanel);

        // Add center panel to main panel
        add(centerPanel, BorderLayout.CENTER);

        // Add action listeners
        setupActionListeners();
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setMargin(new Insets(8, 10, 8, 10));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setMargin(new Insets(8, 10, 8, 10));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 1),
            new EmptyBorder(10, 20, 10, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void setupActionListeners() {
        // Login action
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (validateInput(username, password)) {
                handleLogin(username, password);
            }
        });

        // Register action
        registerButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (validateInput(username, password)) {
                handleRegister(username, password);
            }
        });

        // Enter key listener
        KeyListener enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loginButton.doClick();
                }
            }
        };

        usernameField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);
    }

    private boolean validateInput(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return false;
        }
        if (username.length() < 3) {
            showError("Username must be at least 3 characters long");
            return false;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters long");
            return false;
        }
        return true;
    }

    private void handleLogin(String username, String password) {
        try {
            // Get UserServiceSwing from DatabaseServiceLocator
            UserServiceSwing userService = DatabaseServiceLocator.getUserService();
            
            if (username != null && !username.isEmpty() && password != null && !password.isEmpty()) {
                // Fetch the actual user from database
                java.util.Optional<com.gamifiedsavings.model.User> userOpt = userService.findByUsername(username);
                
                if (userOpt.isPresent()) {
                    com.gamifiedsavings.model.User user = userOpt.get();
                    
                    System.out.println("=== LOGIN DEBUG ===");
                    System.out.println("User found: " + username);
                    System.out.println("User ID: " + user.getId());
                    System.out.println("Stored password (first 20 chars): " + 
                        (user.getPassword() != null ? user.getPassword().substring(0, Math.min(20, user.getPassword().length())) : "NULL"));
                    System.out.println("Entered password: " + password);
                    System.out.println("==================");
                    
                    // Try both encrypted and plain text password (for backward compatibility)
                    boolean passwordMatch = false;
                    
                    try {
                        // First try encrypted password verification
                        passwordMatch = userService.verifyPassword(user, password);
                        System.out.println("Encrypted password check: " + passwordMatch);
                    } catch (Exception e) {
                        System.out.println("Encrypted password check failed: " + e.getMessage());
                    }
                    
                    // If encrypted check failed, try plain text (for old/test data)
                    if (!passwordMatch && user.getPassword() != null) {
                        passwordMatch = user.getPassword().equals(password);
                        System.out.println("Plain text password check: " + passwordMatch);
                        if (passwordMatch) {
                            System.out.println("Login successful with plain text password");
                        }
                    }
                    
                    if (passwordMatch) {
                        System.out.println("✓ Login successful for user: " + username);
                        System.out.println("Total Points: " + user.getTotalPoints());
                        mainApp.setCurrentUser(user);
                    } else {
                        System.out.println("✗ Password verification failed for user: " + username);
                        showError("Invalid username or password");
                    }
                } else {
                    showError("User not found. Please register first.");
                }
            } else {
                showError("Please enter both username and password");
            }
        } catch (Exception e) {
            showError("Error connecting to database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleRegister(String username, String password) {
        try {
            System.out.println("=== REGISTRATION DEBUG ===");
            System.out.println("Attempting to register: " + username);
            
            // Get UserServiceSwing from DatabaseServiceLocator
            UserServiceSwing userService = DatabaseServiceLocator.getUserService();
            
            // Check if user already exists
            java.util.Optional<com.gamifiedsavings.model.User> existingUser = userService.findByUsername(username);
            if (existingUser.isPresent()) {
                System.out.println("✗ Username already exists: " + username);
                showError("Username already exists. Please choose a different username.");
                return;
            }
            
            System.out.println("Creating new user object...");
            
            // Create new user
            com.gamifiedsavings.model.User user = new com.gamifiedsavings.model.User();
            user.setUsername(username);
            user.setPassword(password); // Will be encrypted by createUser
            user.setEmail(username + "@example.com");
            user.setTotalPoints(0);
            user.setCurrentStreak(0);
            user.setLongestStreak(0);
            
            System.out.println("Saving user to database...");
            
            // Save to database
            com.gamifiedsavings.model.User savedUser = userService.createUser(user);
            
            System.out.println("✓ New user registered successfully!");
            System.out.println("User ID: " + savedUser.getId());
            System.out.println("Username: " + savedUser.getUsername());
            System.out.println("=========================");
            
            JOptionPane.showMessageDialog(this,
                "Registration successful! You can now log in.",
                "Registration Complete",
                JOptionPane.INFORMATION_MESSAGE);
            
            usernameField.setText("");
            passwordField.setText("");
        } catch (Exception e) {
            System.out.println("✗ Registration failed: " + e.getMessage());
            showError("Error during registration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}