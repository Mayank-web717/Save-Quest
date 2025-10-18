package com.gamifiedsavings.swing;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class RegistrationDialog extends JDialog {
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JButton registerButton;
    private JButton cancelButton;
    private JLabel statusLabel;
    private ApiClient apiClient;
    private LoginPanel loginPanel;

    public RegistrationDialog(Frame parent, ApiClient apiClient, LoginPanel loginPanel) {
        super(parent, "Create Account", true);
        this.apiClient = apiClient;
        this.loginPanel = loginPanel;

        initializeComponents();
        setupLayout();
        setupEventHandlers();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initializeComponents() {
        // Form fields
        usernameField = new JTextField(20);
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);

        // Buttons
        registerButton = new JButton("Create Account");
        cancelButton = new JButton("Cancel");
        statusLabel = new JLabel(" ");

        // Style components
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 12);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Style form fields
        JTextField[] fields = {usernameField, emailField, firstNameField, lastNameField};
        for (JTextField field : fields) {
            field.setFont(fieldFont);
            field.setBorder(BorderFactory.createCompoundBorder(
                new JTextField().getBorder(),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
        }

        passwordField.setFont(fieldFont);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            new JPasswordField().getBorder(),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Style buttons
        Color primaryColor = new Color(25, 118, 210);
        Color textColor = Color.WHITE;

        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerButton.setForeground(textColor);
        registerButton.setBackground(primaryColor);
        registerButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelButton.setForeground(primaryColor);
        cancelButton.setBackground(Color.WHITE);
        cancelButton.setBorder(BorderFactory.createLineBorder(primaryColor, 1));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(200, 50, 50));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Title
        JLabel titleLabel = new JLabel("Join the Savings Journey!");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(25, 118, 210));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        contentPanel.add(titleLabel, gbc);

        // First Name
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.insets = new Insets(5, 5, 2, 5);
        JLabel firstNameLabel = new JLabel("First Name:");
        firstNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentPanel.add(firstNameLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 5, 10, 5);
        contentPanel.add(firstNameField, gbc);

        // Last Name
        gbc.gridy = 3;
        gbc.insets = new Insets(5, 5, 2, 5);
        JLabel lastNameLabel = new JLabel("Last Name:");
        lastNameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentPanel.add(lastNameLabel, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 5, 10, 5);
        contentPanel.add(lastNameField, gbc);

        // Username
        gbc.gridy = 5;
        gbc.insets = new Insets(5, 5, 2, 5);
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentPanel.add(usernameLabel, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 5, 10, 5);
        contentPanel.add(usernameField, gbc);

        // Email
        gbc.gridy = 7;
        gbc.insets = new Insets(5, 5, 2, 5);
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentPanel.add(emailLabel, gbc);

        gbc.gridy = 8;
        gbc.insets = new Insets(0, 5, 10, 5);
        contentPanel.add(emailField, gbc);

        // Password
        gbc.gridy = 9;
        gbc.insets = new Insets(5, 5, 2, 5);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        contentPanel.add(passwordLabel, gbc);

        gbc.gridy = 10;
        gbc.insets = new Insets(0, 5, 20, 5);
        contentPanel.add(passwordField, gbc);

        // Buttons
        gbc.gridy = 11;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 5, 5, 5);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(cancelButton);
        buttonPanel.add(registerButton);
        contentPanel.add(buttonPanel, gbc);

        // Status label
        gbc.gridy = 12;
        gbc.insets = new Insets(5, 5, 0, 5);
        contentPanel.add(statusLabel, gbc);

        add(contentPanel, BorderLayout.CENTER);

        // Add button hover effects
        Color hoverColor = new Color(41, 182, 246);

        registerButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                registerButton.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                registerButton.setBackground(new Color(25, 118, 210));
            }
        });

        cancelButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelButton.setBackground(new Color(245, 245, 245));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelButton.setBackground(Color.WHITE);
            }
        });
    }

    private void setupEventHandlers() {
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegistration();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        // Enter key on password field triggers registration
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegistration();
            }
        });
    }

    private void handleRegistration() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();

        // Validate inputs
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showStatus("Please fill in all required fields", true);
            return;
        }

        if (password.length() < 6) {
            showStatus("Password must be at least 6 characters long", true);
            return;
        }

        // Disable button during registration
        registerButton.setEnabled(false);
        registerButton.setText("Creating Account...");
        showStatus("Creating your account...", false);

        // Perform registration in background thread
        SwingWorker<org.json.JSONObject, Void> worker = new SwingWorker<org.json.JSONObject, Void>() {
            @Override
            protected org.json.JSONObject doInBackground() throws Exception {
                try {
                    return apiClient.register(username, email, password, firstName, lastName);
                } catch (IOException e) {
                    throw new Exception(e.getMessage());
                }
            }

            @Override
            protected void done() {
                registerButton.setEnabled(true);
                registerButton.setText("Create Account");

                try {
                    org.json.JSONObject response = get();
                    showStatus("Account created successfully! Please login.", false);
                    JOptionPane.showMessageDialog(RegistrationDialog.this,
                        "Account created successfully! Please login with your credentials.",
                        "Registration Successful",
                        JOptionPane.INFORMATION_MESSAGE);

                    // Clear form and close dialog
                    clearForm();
                    dispose();

                    // Switch to login tab in parent panel if it has that method
                    if (loginPanel instanceof LoginPanel) {
                        // You might want to add a method to switch to login tab
                    }

                } catch (Exception e) {
                    showStatus("Registration failed: " + e.getMessage(), true);
                }
            }
        };

        worker.execute();
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        if (isError) {
            statusLabel.setForeground(new Color(200, 50, 50));
        } else {
            statusLabel.setForeground(new Color(50, 150, 50));
        }
    }

    private void clearForm() {
        usernameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        statusLabel.setText("");
    }
}
