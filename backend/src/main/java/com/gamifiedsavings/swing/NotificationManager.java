package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Notification manager for displaying toast-style notifications
 */
public class NotificationManager {
    
    public enum NotificationType {
        SUCCESS(new Color(46, 125, 50), "✓"),
        INFO(new Color(70, 130, 180), "ℹ"),
        WARNING(new Color(255, 152, 0), "⚠"),
        ERROR(new Color(211, 47, 47), "✗"),
        ACHIEVEMENT(new Color(156, 39, 176), "🏆");
        
        private final Color color;
        private final String icon;
        
        NotificationType(Color color, String icon) {
            this.color = color;
            this.icon = icon;
        }
        
        public Color getColor() { return color; }
        public String getIcon() { return icon; }
    }
    
    /**
     * Show a notification toast
     */
    public static void showNotification(Window parent, String message, NotificationType type) {
        showNotification(parent, message, type, 3000);
    }
    
    /**
     * Show a notification toast with custom duration
     */
    public static void showNotification(Window parent, String message, NotificationType type, int durationMs) {
        SwingUtilities.invokeLater(() -> {
            JDialog notification = new JDialog(parent);
            notification.setUndecorated(true);
            notification.setAlwaysOnTop(true);
            notification.setFocusableWindowState(false);
            
            JPanel panel = new JPanel(new BorderLayout(10, 0));
            panel.setBackground(Color.WHITE);
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(type.getColor(), 2),
                new EmptyBorder(15, 20, 15, 20)
            ));
            
            // Icon
            JLabel iconLabel = new JLabel(type.getIcon());
            iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            iconLabel.setForeground(type.getColor());
            panel.add(iconLabel, BorderLayout.WEST);
            
            // Message
            JLabel messageLabel = new JLabel(message);
            messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(messageLabel, BorderLayout.CENTER);
            
            notification.add(panel);
            notification.pack();
            
            // Position at top-right of parent window
            if (parent != null && parent.isVisible()) {
                Point parentLocation = parent.getLocationOnScreen();
                Dimension parentSize = parent.getSize();
                Dimension notificationSize = notification.getSize();
                
                int x = parentLocation.x + parentSize.width - notificationSize.width - 20;
                int y = parentLocation.y + 20;
                notification.setLocation(x, y);
            } else {
                notification.setLocationRelativeTo(null);
            }
            
            notification.setVisible(true);
            
            // Auto-hide after duration
            Timer timer = new Timer(durationMs, e -> {
                notification.setVisible(false);
                notification.dispose();
            });
            timer.setRepeats(false);
            timer.start();
            
            // Allow click to dismiss
            panel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    notification.setVisible(false);
                    notification.dispose();
                }
            });
        });
    }
    
    /**
     * Show a success notification
     */
    public static void showSuccess(Window parent, String message) {
        showNotification(parent, message, NotificationType.SUCCESS);
    }
    
    /**
     * Show an info notification
     */
    public static void showInfo(Window parent, String message) {
        showNotification(parent, message, NotificationType.INFO);
    }
    
    /**
     * Show a warning notification
     */
    public static void showWarning(Window parent, String message) {
        showNotification(parent, message, NotificationType.WARNING);
    }
    
    /**
     * Show an error notification
     */
    public static void showError(Window parent, String message) {
        showNotification(parent, message, NotificationType.ERROR);
    }
    
    /**
     * Show an achievement notification
     */
    public static void showAchievement(Window parent, String message) {
        showNotification(parent, message, NotificationType.ACHIEVEMENT, 5000);
    }
}
