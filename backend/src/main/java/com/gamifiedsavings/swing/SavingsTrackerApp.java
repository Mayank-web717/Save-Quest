package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.FlatLightLaf;
import com.gamifiedsavings.config.AppConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class SavingsTrackerApp extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel sidebarPanel;
    private Color accentColor = new Color(70, 130, 180);
    private Color backgroundColor = new Color(245, 245, 250);
    private com.gamifiedsavings.model.User currentUser = null;

    public SavingsTrackerApp() {
        // Set modern look and feel
        setupLookAndFeel();
        
        // Configure main frame
        setTitle("Gamified Savings Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setBackground(backgroundColor);

        // Create main container with border layout
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBackground(backgroundColor);
        container.setBorder(new EmptyBorder(5, 5, 5, 5));

        // Create and setup sidebar
        sidebarPanel = createSidebar();
        container.add(sidebarPanel, BorderLayout.WEST);

        // Main content area
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(backgroundColor);

        // Initialize panels
        initializePanels();

        // Add main panel to container
        container.add(mainPanel, BorderLayout.CENTER);
        
        // Add container to frame
        add(container);

        // Show login panel by default
        showPanel("LOGIN");
    }

    private void setupLookAndFeel() {
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("TextComponent.arc", 10);
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf");
        }
    }

    private void initializePanels() {
        // Initialize all panels
        mainPanel.add(new LoginPanel(this), "LOGIN");
        mainPanel.add(new DashboardPanel(this), "DASHBOARD");
        mainPanel.add(new GoalsPanel(this), "GOALS");
        mainPanel.add(new AchievementsPanel(this), "ACHIEVEMENTS");
        mainPanel.add(new StatisticsPanel(this), "STATISTICS");
        mainPanel.add(new SettingsPanel(this), "SETTINGS");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 230, 230)));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Add logo/title area
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setBorder(new EmptyBorder(20, 15, 20, 15));

        // Add icon (using text as fallback if icon not found)
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/icons/piggy-bank.png"));
            JLabel iconLabel = new JLabel(icon);
            titlePanel.add(iconLabel);
        } catch (Exception e) {
            JLabel iconLabel = new JLabel("💰");
            iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
            titlePanel.add(iconLabel);
        }

        JLabel titleLabel = new JLabel("Savings Tracker");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(accentColor);
        titlePanel.add(titleLabel);

        sidebar.add(titlePanel);

        // Add navigation buttons
        String[][] menuItems = {
            {"Dashboard", "DASHBOARD", "dashboard.png"},
            {"Goals", "GOALS", "target.png"},
            {"Achievements", "ACHIEVEMENTS", "trophy.png"},
            {"Statistics", "STATISTICS", "chart.png"},
            {"Settings", "SETTINGS", "settings.png"}
        };

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(Color.WHITE);
        menuPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        for (String[] item : menuItems) {
            JButton btn = createMenuButton(item[0], item[1], item[2]);
            btn.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            menuPanel.add(btn);
            menuPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }

        sidebar.add(menuPanel);

        // Add logout at bottom
        sidebar.add(Box.createVerticalGlue());
        JButton logoutBtn = createMenuButton("Logout", "LOGIN", "logout.png");
        logoutBtn.setForeground(new Color(200, 50, 50));
        logoutBtn.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        sidebar.add(logoutBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        return sidebar;
    }

    private JButton createMenuButton(String text, String panelName, String iconName) {
        JButton button = new JButton();
        button.setLayout(new BoxLayout(button, BoxLayout.X_AXIS));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(new Color(70, 70, 70));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(12, 15, 12, 15));
        button.setMaximumSize(new Dimension(220, 45));

        // Add text emoji based on button type
        String emoji = "📊"; // default
        if (text.equals("Dashboard")) emoji = "🏠";
        else if (text.equals("Goals")) emoji = "🎯";
        else if (text.equals("Achievements")) emoji = "🏆";
        else if (text.equals("Statistics")) emoji = "📈";
        else if (text.equals("Settings")) emoji = "⚙️";
        else if (text.equals("Logout")) emoji = "🚪";
        
        JLabel iconLabel = new JLabel(emoji);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        button.add(iconLabel);
        button.add(Box.createRigidArea(new Dimension(12, 0)));
        button.add(new JLabel(text));
        button.add(Box.createHorizontalGlue());

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(240, 240, 250));
                button.setContentAreaFilled(true);
                button.setForeground(accentColor);
            }

            public void mouseExited(MouseEvent e) {
                button.setContentAreaFilled(false);
                button.setForeground(new Color(70, 70, 70));
            }
        });

        button.addActionListener(e -> showPanel(panelName));
        return button;
    }

    public void showPanel(String panelName) {
        // Handle login/logout logic
        if (panelName.equals("LOGIN")) {
            currentUser = null;
            sidebarPanel.setVisible(false);
        } else if (currentUser == null) {
            // Don't allow navigation to other panels when not logged in
            return;
        } else {
            sidebarPanel.setVisible(true);
        }

        cardLayout.show(mainPanel, panelName);
        setTitle("Savings Tracker - " + panelName);
    }

    public void setCurrentUser(com.gamifiedsavings.model.User user) {
        this.currentUser = user;
        sidebarPanel.setVisible(true);
        showPanel("DASHBOARD");
    }

    public com.gamifiedsavings.model.User getCurrentUser() {
        return currentUser;
    }
    
    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }

    public static void main(String[] args) {
        // Initialize Spring Context
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(com.gamifiedsavings.config.AppConfig.class);
        // No need to call refresh() as the constructor already does this

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception ex) {
                System.err.println("Failed to initialize FlatLaf");
            }
            SavingsTrackerApp app = context.getBean(SavingsTrackerApp.class);
            app.setVisible(true);
        });
    }
}