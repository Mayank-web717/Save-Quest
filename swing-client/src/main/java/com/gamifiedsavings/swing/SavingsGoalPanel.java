package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import com.gamifiedsavings.model.SavingsGoal;

public class SavingsGoalPanel extends JPanel {
    private final SavingsTrackerSwingApp mainApp;
    private final List<SavingsGoal> goals = new ArrayList<>();
    private JPanel goalsListPanel;
    
    // Modern color scheme
    private static final Color PRIMARY_COLOR = new Color(25, 118, 210);
    private static final Color ACCENT_COLOR = new Color(41, 182, 246);
    private static final Color SUCCESS_COLOR = new Color(76, 175, 80);
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    
    // Fonts
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public SavingsGoalPanel(SavingsTrackerSwingApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBackground(BACKGROUND_COLOR);
        
        initializeUI();
    }

    private void initializeUI() {
        // Top section with title, back button, and add button
        JPanel topPanel = new JPanel(new BorderLayout(15, 0));
        topPanel.setBackground(BACKGROUND_COLOR);
        
        // Create back button and title panel
        JPanel leftPanel = new JPanel(new BorderLayout(10, 0));
        leftPanel.setBackground(BACKGROUND_COLOR);
        
        JButton backButton = createStyledButton("← Back", BACKGROUND_COLOR, TEXT_SECONDARY);
        backButton.addActionListener(e -> mainApp.showPanel("DASHBOARD"));
        leftPanel.add(backButton, BorderLayout.WEST);
        
        JLabel titleLabel = new JLabel("Savings Goals");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        leftPanel.add(titleLabel, BorderLayout.CENTER);
        
        topPanel.add(leftPanel, BorderLayout.WEST);

        JButton addButton = createStyledButton("Add New Goal", SUCCESS_COLOR);
        addButton.addActionListener(e -> showAddGoalDialog());
        topPanel.add(addButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Scrollable goals list
        goalsListPanel = new JPanel();
        goalsListPanel.setLayout(new BoxLayout(goalsListPanel, BoxLayout.Y_AXIS));
        goalsListPanel.setBackground(BACKGROUND_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(goalsListPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(BACKGROUND_COLOR);
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        
        add(scrollPane, BorderLayout.CENTER);
        
        // Add some sample goals
        addSampleGoals();
    }

    private void addSampleGoals() {
        SavingsGoal goal1 = new SavingsGoal();
        goal1.setGoalName("Emergency Fund");
        goal1.setTargetAmount(new BigDecimal("5000.00"));
        goal1.setCurrentAmount(new BigDecimal("2500.00"));
        goal1.setTargetDate(LocalDate.now().plusMonths(6));

        SavingsGoal goal2 = new SavingsGoal();
        goal2.setGoalName("New Laptop");
        goal2.setTargetAmount(new BigDecimal("1200.00"));
        goal2.setCurrentAmount(new BigDecimal("800.00"));
        goal2.setTargetDate(LocalDate.now().plusMonths(2));

        addGoalToList(goal1);
        addGoalToList(goal2);
    }

    private void showAddGoalDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Goal", true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.setBackground(BACKGROUND_COLOR);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title field
        JTextField titleField = new JTextField(20);
        addFormField(formPanel, "Goal Title:", titleField, gbc, 0);

        // Amount field
        JTextField amountField = new JTextField(20);
        addFormField(formPanel, "Target Amount ($):", amountField, gbc, 1);

        // Target date field (simplified)
        JTextField dateField = new JTextField(20);
        dateField.setText(LocalDate.now().plusMonths(3).toString());
        addFormField(formPanel, "Target Date (YYYY-MM-DD):", dateField, gbc, 2);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(CARD_COLOR);

        JButton saveButton = createStyledButton("Save", SUCCESS_COLOR);
        JButton cancelButton = createStyledButton("Cancel", new Color(158, 158, 158));

        saveButton.addActionListener(e -> {
            try {
                BigDecimal amount = new BigDecimal(amountField.getText());
                LocalDate targetDate = LocalDate.parse(dateField.getText());
                
                SavingsGoal newGoal = new SavingsGoal();
                newGoal.setGoalName(titleField.getText());
                newGoal.setTargetAmount(amount);
                newGoal.setCurrentAmount(BigDecimal.ZERO);
                newGoal.setTargetDate(targetDate);
                
                addGoalToList(newGoal);
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid values", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonsPanel.add(saveButton);
        buttonsPanel.add(cancelButton);
        dialog.add(buttonsPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addFormField(JPanel panel, String label, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(BODY_FONT);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(field, gbc);
    }

    private void addGoalToList(SavingsGoal goal) {
        goals.add(goal);
        JPanel goalCard = createGoalCard(goal);
        goalsListPanel.add(goalCard);
        goalsListPanel.add(Box.createVerticalStrut(10));
        goalsListPanel.revalidate();
        goalsListPanel.repaint();
    }

    private JPanel createGoalCard(SavingsGoal goal) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0, 0, 0, 20), 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Title and amount panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_COLOR);

        JLabel titleLabel = new JLabel(goal.getGoalName());
        titleLabel.setFont(HEADING_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JLabel amountLabel = new JLabel(String.format("$%s / $%s", 
            goal.getCurrentAmount().toPlainString(), 
            goal.getTargetAmount().toPlainString()));
        amountLabel.setFont(HEADING_FONT);
        amountLabel.setForeground(ACCENT_COLOR);
        headerPanel.add(amountLabel, BorderLayout.EAST);

        card.add(headerPanel, BorderLayout.NORTH);

        // Progress bar
        JProgressBar progressBar = new JProgressBar(0, 100);
        int progress = goal.getProgressPercentage().intValue();
        progressBar.setValue(progress);
        progressBar.setStringPainted(true);
        progressBar.setString(progress + "%");
        progressBar.setForeground(ACCENT_COLOR);
        card.add(progressBar, BorderLayout.CENTER);

        // Bottom panel with date and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBackground(CARD_COLOR);

        JLabel dateLabel = new JLabel("Target: " + goal.getTargetDate().toString());
        dateLabel.setForeground(TEXT_SECONDARY);
        bottomPanel.add(dateLabel, BorderLayout.WEST);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(CARD_COLOR);

        JButton editButton = createIconButton("Edit");
        JButton deleteButton = createIconButton("Delete");
        JButton updateButton = createIconButton("Update Progress");

        editButton.addActionListener(e -> editGoal(goal, card));
        deleteButton.addActionListener(e -> deleteGoal(goal, card));
        updateButton.addActionListener(e -> updateProgress(goal, card));

        buttonsPanel.add(updateButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(deleteButton);
        bottomPanel.add(buttonsPanel, BorderLayout.EAST);

        card.add(bottomPanel, BorderLayout.SOUTH);

        return card;
    }

    private JButton createStyledButton(String text, Color color) {
        return createStyledButton(text, color, Color.WHITE);
    }

    private JButton createStyledButton(String text, Color backgroundColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setForeground(textColor);
        button.setBackground(backgroundColor);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createIconButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setForeground(TEXT_SECONDARY);
        button.setBackground(CARD_COLOR);
        button.setBorder(new EmptyBorder(5, 10, 5, 10));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void editGoal(SavingsGoal goal, JPanel card) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Goal", true);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.setBackground(BACKGROUND_COLOR);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title field
        JTextField titleField = new JTextField(20);
        titleField.setText(goal.getGoalName());
        addFormField(formPanel, "Goal Title:", titleField, gbc, 0);

        // Amount field
        JTextField amountField = new JTextField(20);
        amountField.setText(goal.getTargetAmount().toPlainString());
        addFormField(formPanel, "Target Amount ($):", amountField, gbc, 1);

        // Target date field
        JTextField dateField = new JTextField(20);
        dateField.setText(goal.getTargetDate().toString());
        addFormField(formPanel, "Target Date (YYYY-MM-DD):", dateField, gbc, 2);

        dialog.add(formPanel, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(CARD_COLOR);

        JButton saveButton = createStyledButton("Save", SUCCESS_COLOR);
        JButton cancelButton = createStyledButton("Cancel", new Color(158, 158, 158));

        saveButton.addActionListener(e -> {
            try {
                BigDecimal targetAmount = new BigDecimal(amountField.getText());
                LocalDate targetDate = LocalDate.parse(dateField.getText());
                
                goal.setGoalName(titleField.getText());
                goal.setTargetAmount(targetAmount);
                goal.setTargetDate(targetDate);
                
                // Update the UI
                goalsListPanel.remove(card);
                int index = goals.indexOf(goal);
                if (index >= 0) {
                    goalsListPanel.remove(index * 2); // Remove strut
                    goalsListPanel.add(createGoalCard(goal), index * 2);
                    if (index * 2 + 1 < goalsListPanel.getComponentCount()) {
                        goalsListPanel.add(Box.createVerticalStrut(10), index * 2 + 1);
                    }
                }
                goalsListPanel.revalidate();
                goalsListPanel.repaint();
                
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid values", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonsPanel.add(saveButton);
        buttonsPanel.add(cancelButton);
        dialog.add(buttonsPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteGoal(SavingsGoal goal, JPanel card) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this goal?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            goals.remove(goal);
            goalsListPanel.remove(card);
            goalsListPanel.remove(goalsListPanel.getComponentCount() - 1); // Remove strut
            goalsListPanel.revalidate();
            goalsListPanel.repaint();
        }
    }

    private void updateProgress(SavingsGoal goal, JPanel card) {
        String input = JOptionPane.showInputDialog(
            this,
            "Enter new current amount:",
            "Update Progress",
            JOptionPane.QUESTION_MESSAGE
        );

        if (input != null && !input.trim().isEmpty()) {
            try {
                BigDecimal newAmount = new BigDecimal(input);
                if (newAmount.compareTo(BigDecimal.ZERO) >= 0 && 
                    newAmount.compareTo(goal.getTargetAmount()) <= 0) {
                    goal.setCurrentAmount(newAmount);
                    goalsListPanel.remove(card);
                    int index = goals.indexOf(goal);
                    if (index >= 0) {
                        goalsListPanel.remove(index * 2); // Remove strut
                        goalsListPanel.add(createGoalCard(goal), index * 2);
                        if (index * 2 + 1 < goalsListPanel.getComponentCount()) {
                            goalsListPanel.add(Box.createVerticalStrut(10), index * 2 + 1);
                        }
                    }
                    goalsListPanel.revalidate();
                    goalsListPanel.repaint();

                    // Check if goal is completed
                    if (goal.isCompleted()) {
                        celebrateGoalCompletion(goal);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please enter a valid amount", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void celebrateGoalCompletion(SavingsGoal goal) {
        JDialog celebration = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Goal Achieved!", true);
        celebration.setLayout(new BorderLayout(20, 20));
        celebration.setBackground(BACKGROUND_COLOR);

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(CARD_COLOR);
        content.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel congrats = new JLabel("🎉 Congratulations! 🎉");
        congrats.setFont(TITLE_FONT);
        congrats.setHorizontalAlignment(SwingConstants.CENTER);
        content.add(congrats, BorderLayout.NORTH);

        JLabel message = new JLabel("<html><center>You've achieved your goal:<br>" + goal.getGoalName() + "!</center></html>");
        message.setFont(HEADING_FONT);
        message.setHorizontalAlignment(SwingConstants.CENTER);
        content.add(message, BorderLayout.CENTER);

        JButton closeButton = createStyledButton("Continue", SUCCESS_COLOR);
        closeButton.addActionListener(e -> celebration.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(CARD_COLOR);
        buttonPanel.add(closeButton);
        content.add(buttonPanel, BorderLayout.SOUTH);

        celebration.add(content);
        celebration.pack();
        celebration.setLocationRelativeTo(this);
        celebration.setVisible(true);
    }
}