package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.gamifiedsavings.model.Goal;

public class GoalsPanel extends JPanel {
    private final SavingsTrackerApp app;
    private final List<Goal> goals;
    private JPanel goalsListPanel;
    private final Color accentColor = new Color(70, 130, 180);
    private final Color backgroundColor = new Color(245, 245, 250);

    public GoalsPanel(SavingsTrackerApp app) {
        this.app = app;
        this.goals = new ArrayList<>();
        setupUI();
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

        // Add some sample goals for demonstration
        addSampleGoals();
    }

    private void addSampleGoals() {
        Goal emergencyFund = new Goal(app.getCurrentUser().getUsername(), "Emergency Fund", 5000.0, 
            LocalDate.now().plusMonths(6));
        emergencyFund.setCategory(Goal.GoalCategory.EMERGENCY_FUND);
        emergencyFund.setDescription("Build emergency fund for unexpected expenses");
        emergencyFund.addAmount(1500.0);
        addGoalToPanel(emergencyFund);

        Goal vacation = new Goal(app.getCurrentUser().getUsername(), "Summer Vacation", 2000.0, 
            LocalDate.now().plusMonths(8));
        vacation.setCategory(Goal.GoalCategory.TRAVEL);
        vacation.setDescription("Save for summer beach vacation");
        vacation.addAmount(500.0);
        addGoalToPanel(vacation);
    }

    private void showAddGoalDialog(ActionEvent e) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Progress", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title field
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Title:"), gbc);
        JTextField titleField = new JTextField(20);
        gbc.gridx = 1;
        form.add(titleField, gbc);

        // Category field
        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Category:"), gbc);
        JComboBox<Goal.GoalCategory> categoryBox = new JComboBox<>(Goal.GoalCategory.values());
        gbc.gridx = 1;
        form.add(categoryBox, gbc);

        // Target amount field
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Target Amount:"), gbc);
        JTextField amountField = new JTextField(20);
        gbc.gridx = 1;
        form.add(amountField, gbc);

        // Target date field (simplified)
        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Months to Complete:"), gbc);
        JSpinner monthsSpinner = new JSpinner(new SpinnerNumberModel(6, 1, 60, 1));
        gbc.gridx = 1;
        form.add(monthsSpinner, gbc);

        // Description field
        gbc.gridx = 0; gbc.gridy = 4;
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
                String title = titleField.getText().trim();
                double amount = Double.parseDouble(amountField.getText().trim());
                int months = (Integer) monthsSpinner.getValue();
                Goal.GoalCategory category = (Goal.GoalCategory) categoryBox.getSelectedItem();
                
                if (title.isEmpty()) throw new IllegalArgumentException("Title is required");
                if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than 0");

                Goal goal = new Goal(app.getCurrentUser().getUsername(), title, amount, 
                    LocalDate.now().plusMonths(months));
                goal.setCategory(category);
                goal.setDescription(descArea.getText().trim());
                
                addGoalToPanel(goal);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid amount", 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(ev -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addGoalToPanel(Goal goal) {
        goals.add(goal);
        goalsListPanel.add(createGoalCard(goal));
        goalsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        goalsListPanel.revalidate();
        goalsListPanel.repaint();
    }

    private JPanel createGoalCard(Goal goal) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Header section with title and category
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(goal.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel categoryLabel = new JLabel(goal.getCategory().getDisplayName());
        categoryLabel.setForeground(new Color(100, 100, 100));
        headerPanel.add(categoryLabel, BorderLayout.EAST);

        // Center section with progress and details
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Color.WHITE);

        // Progress section
        JPanel progressPanel = new JPanel(new BorderLayout(5, 5));
        progressPanel.setBackground(Color.WHITE);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue((int) goal.getProgressPercentage());
        progressBar.setStringPainted(true);
        progressBar.setString(String.format("%.1f%%", goal.getProgressPercentage()));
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
        JPanel detailsPanel = new JPanel(new GridLayout(2, 2, 10, 5));
        detailsPanel.setBackground(Color.WHITE);

        // Days remaining
        JLabel daysLabel = new JLabel(String.format("%d days left", goal.getDaysRemaining()));
        daysLabel.setForeground(new Color(100, 100, 100));

        // Required daily savings
        JLabel dailyLabel = new JLabel(String.format("$%.2f /day needed", goal.getRequiredDailyAmount()));
        dailyLabel.setForeground(new Color(100, 100, 100));

        detailsPanel.add(daysLabel);
        detailsPanel.add(dailyLabel);

        // Add buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(Color.WHITE);

        JButton addButton = createStyledButton("Add Savings", new Color(46, 125, 50));
        addButton.addActionListener(e -> showAddSavingsDialog(goal));
        
        JButton editButton = createStyledButton("Edit", new Color(33, 150, 243));
        editButton.addActionListener(e -> showEditGoalDialog(goal));

        buttonsPanel.add(addButton);
        buttonsPanel.add(editButton);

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

    private void showAddSavingsDialog(Goal goal) {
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

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = createStyledButton("Save", new Color(46, 125, 50));
        JButton cancelButton = createStyledButton("Cancel", new Color(211, 47, 47));

        saveButton.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than 0");
                
                goal.addAmount(amount);
                goalsListPanel.removeAll();
                goals.forEach(g -> {
                    goalsListPanel.add(createGoalCard(g));
                    goalsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                });
                goalsListPanel.revalidate();
                goalsListPanel.repaint();
                
                if (goal.isCompleted()) {
                    showGoalCompletedDialog(goal);
                }
                
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid amount", 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditGoalDialog(Goal goal) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Goal", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title field
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Title:"), gbc);
        JTextField titleField = new JTextField(goal.getTitle(), 20);
        gbc.gridx = 1;
        form.add(titleField, gbc);

        // Category field
        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Category:"), gbc);
        JComboBox<Goal.GoalCategory> categoryBox = new JComboBox<>(Goal.GoalCategory.values());
        categoryBox.setSelectedItem(goal.getCategory());
        gbc.gridx = 1;
        form.add(categoryBox, gbc);

        // Target amount field
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Target Amount:"), gbc);
        JTextField amountField = new JTextField(String.valueOf(goal.getTargetAmount()), 20);
        gbc.gridx = 1;
        form.add(amountField, gbc);

        // Description field
        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Description:"), gbc);
        JTextArea descArea = new JTextArea(goal.getDescription(), 4, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        gbc.gridx = 1;
        form.add(descScroll, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = createStyledButton("Save", new Color(46, 125, 50));
        JButton cancelButton = createStyledButton("Cancel", new Color(211, 47, 47));

        saveButton.addActionListener(e -> {
            try {
                String title = titleField.getText().trim();
                double amount = Double.parseDouble(amountField.getText().trim());
                Goal.GoalCategory category = (Goal.GoalCategory) categoryBox.getSelectedItem();
                
                if (title.isEmpty()) throw new IllegalArgumentException("Title is required");
                if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than 0");

                goal.setTitle(title);
                goal.setTargetAmount(amount);
                goal.setCategory(category);
                goal.setDescription(descArea.getText().trim());
                
                goalsListPanel.removeAll();
                goals.forEach(g -> {
                    goalsListPanel.add(createGoalCard(g));
                    goalsListPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                });
                goalsListPanel.revalidate();
                goalsListPanel.repaint();
                
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid amount", 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), 
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showGoalCompletedDialog(Goal goal) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Goal Completed!", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(Color.WHITE);

        // Celebration icon
        JLabel iconLabel = new JLabel("🎉", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Congratulations message
        JLabel congratsLabel = new JLabel("Congratulations!");
        congratsLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        congratsLabel.setForeground(accentColor);
        congratsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel messageLabel = new JLabel(String.format(
            "You've reached your goal of $%.2f", goal.getTargetAmount()));
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // XP earned message
        JLabel xpLabel = new JLabel("+ 100 XP");
        xpLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        xpLabel.setForeground(new Color(46, 125, 50));
        xpLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(Box.createVerticalGlue());
        contentPanel.add(iconLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(congratsLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(messageLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(xpLabel);
        contentPanel.add(Box.createVerticalGlue());

        JButton closeButton = createStyledButton("Close", accentColor);
        closeButton.addActionListener(e -> dialog.dispose());
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(closeButton);
        contentPanel.add(Box.createVerticalGlue());

        dialog.add(contentPanel);
        dialog.setVisible(true);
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
        return button;
    }
}