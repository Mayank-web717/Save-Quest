package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Help dialog showing keyboard shortcuts and tips
 */
public class HelpDialog extends JDialog {
    
    private final Color accentColor = new Color(70, 130, 180);
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 20);
    private final Font headerFont = new Font("Segoe UI", Font.BOLD, 14);
    private final Font textFont = new Font("Segoe UI", Font.PLAIN, 13);
    
    public HelpDialog(Frame parent) {
        super(parent, "Help & Keyboard Shortcuts", true);
        setupUI();
    }
    
    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setSize(600, 500);
        setLocationRelativeTo(getParent());
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(accentColor);
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Help & Keyboard Shortcuts");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Keyboard shortcuts section
        contentPanel.add(createSectionHeader("⌨️ Keyboard Shortcuts"));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(createShortcutRow("Ctrl + N", "Create new goal (on Goals page)"));
        contentPanel.add(createShortcutRow("Ctrl + R / F5", "Refresh current page"));
        contentPanel.add(createShortcutRow("Ctrl + E", "Export statistics (on Statistics page)"));
        contentPanel.add(createShortcutRow("Escape", "Close dialogs"));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Tips section
        contentPanel.add(createSectionHeader("💡 Tips & Tricks"));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(createTipRow("• Hover over goal cards to see the border highlight"));
        contentPanel.add(createTipRow("• Click on stat cards in the dashboard for quick navigation"));
        contentPanel.add(createTipRow("• Tooltips show additional information - hover to see details"));
        contentPanel.add(createTipRow("• Notifications appear in the top-right corner"));
        contentPanel.add(createTipRow("• Your progress is automatically saved"));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Features section
        contentPanel.add(createSectionHeader("✨ Features"));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(createTipRow("• Track multiple savings goals simultaneously"));
        contentPanel.add(createTipRow("• Earn achievements for reaching milestones"));
        contentPanel.add(createTipRow("• Build streaks by saving consistently"));
        contentPanel.add(createTipRow("• View detailed statistics and charts"));
        contentPanel.add(createTipRow("• Export your data to clipboard"));
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
        
        // Footer with close button
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JButton closeButton = new JButton("Close");
        closeButton.setFont(headerFont);
        closeButton.setForeground(Color.WHITE);
        closeButton.setBackground(accentColor);
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setPreferredSize(new Dimension(100, 35));
        closeButton.addActionListener(e -> dispose());
        
        footerPanel.add(closeButton);
        add(footerPanel, BorderLayout.SOUTH);
        
        // Add escape key to close
        KeyboardShortcuts.addEscapeShortcut(getRootPane(), this::dispose);
    }
    
    private JLabel createSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(headerFont.deriveFont(16f));
        label.setForeground(accentColor);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }
    
    private JPanel createShortcutRow(String shortcut, String description) {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel shortcutLabel = new JLabel(shortcut);
        shortcutLabel.setFont(new Font("Consolas", Font.BOLD, 12));
        shortcutLabel.setForeground(Color.WHITE);
        shortcutLabel.setBackground(new Color(80, 80, 80));
        shortcutLabel.setOpaque(true);
        shortcutLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        shortcutLabel.setHorizontalAlignment(SwingConstants.CENTER);
        shortcutLabel.setPreferredSize(new Dimension(120, 25));
        
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(textFont);
        
        panel.add(shortcutLabel, BorderLayout.WEST);
        panel.add(descLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JLabel createTipRow(String text) {
        JLabel label = new JLabel(text);
        label.setFont(textFont);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(3, 0, 3, 0));
        return label;
    }
    
    public static void show(Frame parent) {
        HelpDialog dialog = new HelpDialog(parent);
        dialog.setVisible(true);
    }
}
