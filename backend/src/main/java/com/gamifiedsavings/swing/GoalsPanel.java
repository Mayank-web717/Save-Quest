package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.gamifiedsavings.model.SavingsGoal;
import com.gamifiedsavings.service.DatabaseServiceLocator;
import com.gamifiedsavings.service.SavingsGoalServiceSwing;

public class GoalsPanel extends JPanel {
    private final SavingsTrackerApp app;
    private final List<SavingsGoal> goals;
    private JPanel goalsListPanel;
    private final Color accentColor = new Color(70, 130, 180);
    private final Color backgroundColor = new Color(245, 245, 250);
    private final SavingsGoalServiceSwing goalService;

    public GoalsPanel(SavingsTrackerApp app) {
        this.app = app;
        this.goals = new ArrayList<>();
        this.goalService = DatabaseServiceLocator.getSavingsGoalService();
        setupUI();
        setupKeyboardShortcuts();
    }
    
    private void setupKeyboardShortcuts() {
        // Ctrl+N to add new goal
        KeyboardShortcuts.addNewShortcut(this, () -> showAddGoalDialog(null));
        
        // F5 or Ctrl+R to refresh
        KeyboardShortcuts.addRefreshShortcut(this, this::refreshGoals);
        KeyboardShortcuts.addF5RefreshShortcut(this, this::refreshGoals);
    }
    
    public void refresh() {
        refreshGoals();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(backgroundColor);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header section
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(backgroundColor);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel titleLabel = new JLabel("Savings Goals");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(accentColor);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton addButton = createStyledButton("Add New Goal", new Color(46, 125, 50));
        addButton.addActionListener(this::showAddGoalDialog);
        headerPanel.add(addButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Goals list section with scroll
        goalsListPanel = new JPanel();
        goalsListPanel.setLayout(new BoxLayout(goalsListPanel, BoxLayout.Y_AXIS));
        goalsListPanel.setBackground(backgroundColor);

        JScrollPane scrollPane = new JScrollPane(goalsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(backgroundColor);
        add(scrollPane, BorderLayout.CENTER);

        // Load user goals
        refreshGoals();
    }

    private void refreshGoals() {
        goalsListPanel.removeAll();
        goals.clear();
        
        if (app.getCurrentUser() != null) {
            goals.addAll(goalService.getUserGoals(app.getCurrentUser()));
            goals.forEach(goal -> {
                goalsListPanel.add(createGoalCard(goal));
                goalsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            });
        }
        
        goalsListPanel.revalidate();
        goalsListPanel.repaint();
    }

    private void showAddGoalDialog(ActionEvent e) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Goal", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Goal name field
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Goal Name:"), gbc);
        JTextField nameField = new JTextField(20);
        gbc.gridx = 1;
        form.add(nameField, gbc);

        // Target amount field
        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Target Amount:"), gbc);
        JTextField amountField = new JTextField(20);
        gbc.gridx = 1;
        form.add(amountField, gbc);

        // Target date field (simplified)
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Months to Complete:"), gbc);
        JSpinner monthsSpinner = new JSpinner(new SpinnerNumberModel(6, 1, 60, 1));
        gbc.gridx = 1;
        form.add(monthsSpinner, gbc);

        // Description field
        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Description:"), gbc);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        gbc.gridx = 1;
        form.add(descScroll, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = createStyledButton("Save", new Color(46, 125, 50));
        JButton cancelButton = createStyledButton("Cancel", new Color(211, 47, 47));

        saveButton.addActionListener(ev -> {
            try {
                String name = nameField.getText().trim();
                String amountText = amountField.getText().trim();
                
                // Validation
                if (name.isEmpty()) {
                    NotificationManager.showWarning(dialog, "Goal name is required");
                    nameField.requestFocus();
                    return;
                }
                
                if (name.length() > 100) {
                    NotificationManager.showWarning(dialog, "Goal name is too long (max 100 characters)");
                    nameField.requestFocus();
                    return;
                }
                
                if (amountText.isEmpty()) {
                    NotificationManager.showWarning(dialog, "Target amount is required");
                    amountField.requestFocus();
                    return;
                }
                
                BigDecimal amount;
                try {
                    amount = new BigDecimal(amountText);
                } catch (NumberFormatException ex) {
                    NotificationManager.showWarning(dialog, "Please enter a valid amount (e.g., 100.00)");
                    amountField.requestFocus();
                    return;
                }
                
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    NotificationManager.showWarning(dialog, "Amount must be greater than 0");
                    amountField.requestFocus();
                    return;
                }
                
                if (amount.compareTo(new BigDecimal("1000000")) > 0) {
                    NotificationManager.showWarning(dialog, "Amount is too large (max $1,000,000)");
                    amountField.requestFocus();
                    return;
                }
                
                int months = (Integer) monthsSpinner.getValue();

                SavingsGoal goal = new SavingsGoal();
                goal.setGoalName(name);
                goal.setTargetAmount(amount);
                goal.setTargetDate(LocalDate.now().plusMonths(months));
                goal.setDescription(descArea.getText().trim());
                goal.setUser(app.getCurrentUser());
                
                goalService.createGoal(goal);
                refreshGoals();
                
                // Trigger dashboard and achievements refresh
                app.refreshDashboard();
                app.refreshAchievements();
                
                // Show success notification
                NotificationManager.showSuccess(
                    SwingUtilities.getWindowAncestor(GoalsPanel.this),
                    "Goal '" + name + "' created successfully!"
                );
                
                dialog.dispose();
            } catch (Exception ex) {
                NotificationManager.showError(dialog, "Error creating goal: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(ev -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add escape key to close
        KeyboardShortcuts.addEscapeShortcut(dialog.getRootPane(), dialog::dispose);
        
        dialog.setVisible(true);
    }

    private JPanel createGoalCard(SavingsGoal goal) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // Add hover effect to card
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(accentColor, 2),
                    new EmptyBorder(15, 15, 15, 15)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    new EmptyBorder(15, 15, 15, 15)
                ));
            }
        });

        // Header section with title
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(goal.getGoalName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        if (goal.getDescription() != null && !goal.getDescription().isEmpty()) {
            titleLabel.setToolTipText(goal.getDescription());
        }
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel statusLabel = new JLabel(goal.getStatus().toString());
        statusLabel.setForeground(new Color(100, 100, 100));
        headerPanel.add(statusLabel, BorderLayout.EAST);

        // Center section with progress
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Color.WHITE);

        // Progress section
        JPanel progressPanel = new JPanel(new BorderLayout(5, 5));
        progressPanel.setBackground(Color.WHITE);

        JProgressBar progressBar = new JProgressBar(0, 100);
        int progress = goal.getProgressPercentage().intValue();
        progressBar.setValue(progress);
        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%d%%", progress));
        progressBar.setForeground(accentColor);
        progressPanel.add(progressBar, BorderLayout.CENTER);

        // Amount labels
        JPanel amountPanel = new JPanel(new BorderLayout());
        amountPanel.setBackground(Color.WHITE);
        JLabel currentLabel = new JLabel(String.format("$%.2f", goal.getCurrentAmount()));
        JLabel targetLabel = new JLabel(String.format("$%.2f", goal.getTargetAmount()));
        amountPanel.add(currentLabel, BorderLayout.WEST);
        amountPanel.add(targetLabel, BorderLayout.EAST);
        progressPanel.add(amountPanel, BorderLayout.SOUTH);

        // Details section
        JPanel detailsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        detailsPanel.setBackground(Color.WHITE);

        long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), goal.getTargetDate());
        JLabel daysLabel = new JLabel(String.format("%d days left", daysRemaining));
        Color daysColor = daysRemaining < 7 ? new Color(211, 47, 47) : 
                         daysRemaining < 30 ? new Color(255, 152, 0) : 
                         new Color(100, 100, 100);
        daysLabel.setForeground(daysColor);
        daysLabel.setToolTipText("Target date: " + goal.getTargetDate().toString());
        detailsPanel.add(daysLabel);
        
        // Add remaining amount label
        BigDecimal remaining = goal.getTargetAmount().subtract(goal.getCurrentAmount());
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            JLabel remainingLabel = new JLabel(String.format(" • $%.2f to go", remaining));
            remainingLabel.setForeground(new Color(100, 100, 100));
            detailsPanel.add(remainingLabel);
        }

        // Add buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(Color.WHITE);

        JButton addButton = createStyledButton("Add Savings", new Color(46, 125, 50));
        addButton.addActionListener(e -> showAddSavingsDialog(goal));

        JButton deleteButton = createStyledButton("Delete", new Color(211, 47, 47));
        deleteButton.addActionListener(e -> showDeleteGoalDialog(goal));

        buttonsPanel.add(addButton);
        buttonsPanel.add(deleteButton);

        // Assemble the card
        card.add(headerPanel, BorderLayout.NORTH);
        
        JPanel centerContainer = new JPanel(new BorderLayout(10, 10));
        centerContainer.setBackground(Color.WHITE);
        centerContainer.add(progressPanel, BorderLayout.NORTH);
        centerContainer.add(detailsPanel, BorderLayout.CENTER);
        card.add(centerContainer, BorderLayout.CENTER);
        
        card.add(buttonsPanel, BorderLayout.SOUTH);

        return card;
    }

    private void showAddSavingsDialog(SavingsGoal goal) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Savings", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Amount:"), gbc);
        JTextField amountField = new JTextField(10);
        gbc.gridx = 1;
        form.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Description:"), gbc);
        JTextField descField = new JTextField(10);
        gbc.gridx = 1;
        form.add(descField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = createStyledButton("Save", new Color(46, 125, 50));
        JButton cancelButton = createStyledButton("Cancel", new Color(211, 47, 47));

        saveButton.addActionListener(e -> {
            try {
                String amountText = amountField.getText().trim();
                
                if (amountText.isEmpty()) {
                    NotificationManager.showWarning(dialog, "Amount is required");
                    amountField.requestFocus();
                    return;
                }
                
                BigDecimal amount;
                try {
                    amount = new BigDecimal(amountText);
                } catch (NumberFormatException ex) {
                    NotificationManager.showWarning(dialog, "Please enter a valid amount (e.g., 50.00)");
                    amountField.requestFocus();
                    return;
                }
                
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    NotificationManager.showWarning(dialog, "Amount must be greater than 0");
                    amountField.requestFocus();
                    return;
                }
                
                BigDecimal remaining = goal.getTargetAmount().subtract(goal.getCurrentAmount());
                if (amount.compareTo(remaining) > 0) {
                    int result = JOptionPane.showConfirmDialog(dialog,
                        String.format("This amount ($%.2f) exceeds the remaining target ($%.2f).\nDo you want to continue?", 
                            amount, remaining),
                        "Confirm Amount",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                    
                    if (result != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                
                String description = descField.getText().trim();
                if (description.isEmpty()) {
                    description = "Savings deposit";
                }
                
                SavingsGoal updatedGoal = goalService.addSavings(goal.getId(), amount, description, app.getCurrentUser());
                refreshGoals();
                
                // Trigger dashboard and achievements refresh
                app.refreshDashboard();
                app.refreshAchievements();
                
                if (updatedGoal.isCompleted()) {
                    NotificationManager.showAchievement(
                        SwingUtilities.getWindowAncestor(GoalsPanel.this),
                        "🎉 Goal Completed! You earned bonus points!"
                    );
                } else {
                    NotificationManager.showSuccess(
                        SwingUtilities.getWindowAncestor(GoalsPanel.this),
                        String.format("Added $%.2f to '%s'", amount, goal.getGoalName())
                    );
                }
                
                dialog.dispose();
            } catch (Exception ex) {
                NotificationManager.showError(dialog, "Error adding savings: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add escape key to close
        KeyboardShortcuts.addEscapeShortcut(dialog.getRootPane(), dialog::dispose);
        
        dialog.setVisible(true);
    }

    private void showDeleteGoalDialog(SavingsGoal goal) {
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete the goal '" + goal.getGoalName() + "'?\nThis action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                goalService.deleteGoal(goal.getId());
                refreshGoals();
                app.refreshDashboard();
                app.refreshAchievements();
                
                NotificationManager.showSuccess(
                    SwingUtilities.getWindowAncestor(this),
                    "Goal '" + goal.getGoalName() + "' deleted successfully"
                );
            } catch (Exception ex) {
                NotificationManager.showError(
                    SwingUtilities.getWindowAncestor(this),
                    "Error deleting goal: " + ex.getMessage()
                );
            }
        }
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 35));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
}
