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
    
    // Store panel references for refreshing
    private DashboardPanel dashboardPanel;
    private GoalsPanel goalsPanel;
    private AchievementsPanel achievementsPanel;
    private StatisticsPanel statisticsPanel;
    private SettingsPanel settingsPanel;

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
        // Initialize all panels and store references
        mainPanel.add(new LoginPanel(this), "LOGIN");
        
        dashboardPanel = new DashboardPanel(this);
        mainPanel.add(dashboardPanel, "DASHBOARD");
        
        goalsPanel = new GoalsPanel(this);
        mainPanel.add(goalsPanel, "GOALS");
        
        achievementsPanel = new AchievementsPanel(this);
        mainPanel.add(achievementsPanel, "ACHIEVEMENTS");
        
        statisticsPanel = new StatisticsPanel(this);
        mainPanel.add(statisticsPanel, "STATISTICS");
        
        settingsPanel = new SettingsPanel(this);
        mainPanel.add(settingsPanel, "SETTINGS");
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
        
        // Add user info section if logged in
        if (currentUser != null) {
            JPanel userPanel = new JPanel();
            userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
            userPanel.setBackground(new Color(248, 249, 252));
            userPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
            userPanel.setMaximumSize(new Dimension(220, 100));
            
            JLabel welcomeLabel = new JLabel("Welcome,");
            welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            welcomeLabel.setForeground(new Color(120, 120, 120));
            welcomeLabel.setAlignmentX(LEFT_ALIGNMENT);
            
            JLabel usernameLabel = new JLabel("👤 " + currentUser.getUsername());
            usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            usernameLabel.setForeground(new Color(50, 50, 50));
            usernameLabel.setAlignmentX(LEFT_ALIGNMENT);
            
            JLabel pointsLabel = new JLabel("⭐ " + currentUser.getTotalPoints() + " points");
            pointsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            pointsLabel.setForeground(accentColor);
            pointsLabel.setAlignmentX(LEFT_ALIGNMENT);
            
            userPanel.add(welcomeLabel);
            userPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            userPanel.add(usernameLabel);
            userPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            userPanel.add(pointsLabel);
            
            sidebar.add(userPanel);
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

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

        // Add help and logout at bottom
        sidebar.add(Box.createVerticalGlue());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JButton helpBtn = createHelpButton();
        helpBtn.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        
        JButton logoutBtn = createMenuButton("Logout", "LOGIN", "logout.png");
        logoutBtn.setForeground(new Color(200, 50, 50));
        logoutBtn.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        
        bottomPanel.add(helpBtn);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        bottomPanel.add(logoutBtn);
        
        sidebar.add(bottomPanel);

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
        else if (text.equals("Help")) emoji = "❓";
        else if (text.equals("Logout")) emoji = "🚪";
        
        JLabel iconLabel = new JLabel(emoji);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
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
    
    private JButton createHelpButton() {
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
        
        JLabel iconLabel = new JLabel("❓");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        button.add(iconLabel);
        button.add(Box.createRigidArea(new Dimension(12, 0)));
        button.add(new JLabel("Help"));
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

        button.addActionListener(e -> showHelpDialog());
        return button;
    }

    public void showPanel(String panelName) {
        System.out.println("Navigating to: " + panelName);
        
        // Handle login/logout logic
        if (panelName.equals("LOGIN")) {
            currentUser = null;
            sidebarPanel.setVisible(false);
        } else if (currentUser == null) {
            // Don't allow navigation to other panels when not logged in
            System.out.println("Navigation blocked - no user logged in");
            return;
        } else {
            sidebarPanel.setVisible(true);
        }

        // Refresh the panel before showing it
        if (currentUser != null) {
            switch (panelName) {
                case "DASHBOARD":
                    if (dashboardPanel != null) {
                        System.out.println("Refreshing dashboard...");
                        dashboardPanel.refresh();
                    }
                    break;
                case "GOALS":
                    if (goalsPanel != null) {
                        System.out.println("Refreshing goals...");
                        goalsPanel.refresh();
                    }
                    break;
                case "ACHIEVEMENTS":
                    if (achievementsPanel != null) {
                        System.out.println("Refreshing achievements...");
                        achievementsPanel.refresh();
                    }
                    break;
                case "STATISTICS":
                    if (statisticsPanel != null) {
                        System.out.println("Refreshing statistics...");
                        statisticsPanel.refresh();
                    }
                    break;
                case "SETTINGS":
                    if (settingsPanel != null) {
                        System.out.println("Refreshing settings...");
                        settingsPanel.refresh();
                    }
                    break;
            }
        }

        cardLayout.show(mainPanel, panelName);
        setTitle("Savings Tracker - " + panelName);
        System.out.println("Navigation complete");
    }

    public void setCurrentUser(com.gamifiedsavings.model.User user) {
        this.currentUser = user;
        
        System.out.println("Setting current user: " + (user != null ? user.getUsername() : "null"));
        
        if (user != null) {
            // Recreate sidebar with user info
            refreshSidebar();
            sidebarPanel.setVisible(true);
            
            // Navigate to dashboard
            showPanel("DASHBOARD");
        } else {
            // User logged out
            sidebarPanel.setVisible(false);
            showPanel("LOGIN");
        }
    }
    
    private void refreshSidebar() {
        if (sidebarPanel != null) {
            // Get the container
            java.awt.Container parent = sidebarPanel.getParent();
            if (parent != null) {
                // Remove old sidebar
                parent.remove(sidebarPanel);
                
                // Create new sidebar with updated user info
                sidebarPanel = createSidebar();
                
                // Add new sidebar
                parent.add(sidebarPanel, java.awt.BorderLayout.WEST);
                
                // Refresh the UI
                parent.revalidate();
                parent.repaint();
                
                System.out.println("Sidebar refreshed for user: " + 
                    (currentUser != null ? currentUser.getUsername() : "null"));
            }
        }
    }

    public com.gamifiedsavings.model.User getCurrentUser() {
        return currentUser;
    }
    
    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }
    
    public void refreshDashboard() {
        System.out.println("Dashboard refresh requested");
        if (dashboardPanel != null) {
            dashboardPanel.refresh();
        }
    }
    
    public void refreshAchievements() {
        System.out.println("Achievements refresh requested");
        if (achievementsPanel != null) {
            achievementsPanel.refresh();
        }
    }
    
    private void showHelpDialog() {
        javax.swing.JDialog helpDialog = new javax.swing.JDialog(this, "❓ Help & Shortcuts", true);
        helpDialog.setSize(600, 500);
        helpDialog.setLocationRelativeTo(this);
        
        javax.swing.JPanel mainPanel = new javax.swing.JPanel(new java.awt.BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new javax.swing.border.EmptyBorder(20, 25, 20, 25));
        
        // Title
        javax.swing.JLabel titleLabel = new javax.swing.JLabel("💡 Help & Keyboard Shortcuts");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(accentColor);
        titleLabel.setBorder(new javax.swing.border.EmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, java.awt.BorderLayout.NORTH);
        
        // Content
        javax.swing.JPanel contentPanel = new javax.swing.JPanel();
        contentPanel.setLayout(new javax.swing.BoxLayout(contentPanel, javax.swing.BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        
        // Keyboard Shortcuts Section
        contentPanel.add(createHelpSection("⌨️ Keyboard Shortcuts", new String[][]{
            {"Ctrl + N", "Create new goal (Goals page)"},
            {"F5 / Ctrl + R", "Refresh current page"},
            {"Ctrl + E", "Export statistics (Statistics page)"},
            {"Escape", "Close dialogs"}
        }));
        
        contentPanel.add(javax.swing.Box.createRigidArea(new Dimension(0, 20)));
        
        // Tips Section
        contentPanel.add(createHelpSection("💡 Tips & Tricks", new String[][]{
            {"Goal Progress", "Hover over goals to see descriptions and target dates"},
            {"Achievements", "Complete goals to unlock achievements and earn points"},
            {"Streaks", "Save regularly to maintain your streak and earn bonus points"},
            {"Statistics", "Export your data to share or backup your progress"}
        }));
        
        contentPanel.add(javax.swing.Box.createRigidArea(new Dimension(0, 20)));
        
        // Features Section
        contentPanel.add(createHelpSection("🎯 Features", new String[][]{
            {"Dashboard", "View your stats, goals, and quick actions"},
            {"Goals", "Create and track your savings goals"},
            {"Achievements", "Unlock achievements by reaching milestones"},
            {"Statistics", "Analyze your savings trends and progress"}
        }));
        
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, java.awt.BorderLayout.CENTER);
        
        // Close button
        javax.swing.JButton closeBtn = new javax.swing.JButton("Close");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setBackground(accentColor);
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorder(new javax.swing.border.EmptyBorder(10, 30, 10, 30));
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> helpDialog.dispose());
        
        javax.swing.JPanel buttonPanel = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new javax.swing.border.EmptyBorder(15, 0, 0, 0));
        buttonPanel.add(closeBtn);
        mainPanel.add(buttonPanel, java.awt.BorderLayout.SOUTH);
        
        helpDialog.add(mainPanel);
        helpDialog.setVisible(true);
    }
    
    private javax.swing.JPanel createHelpSection(String title, String[][] items) {
        javax.swing.JPanel section = new javax.swing.JPanel();
        section.setLayout(new javax.swing.BoxLayout(section, javax.swing.BoxLayout.Y_AXIS));
        section.setBackground(new Color(248, 249, 252));
        section.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new javax.swing.border.EmptyBorder(15, 20, 15, 20)
        ));
        section.setAlignmentX(LEFT_ALIGNMENT);
        
        javax.swing.JLabel sectionTitle = new javax.swing.JLabel(title);
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sectionTitle.setAlignmentX(LEFT_ALIGNMENT);
        section.add(sectionTitle);
        section.add(javax.swing.Box.createRigidArea(new Dimension(0, 10)));
        
        for (String[] item : items) {
            javax.swing.JPanel itemPanel = new javax.swing.JPanel(new java.awt.BorderLayout(10, 0));
            itemPanel.setBackground(new Color(248, 249, 252));
            itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            
            javax.swing.JLabel keyLabel = new javax.swing.JLabel(item[0]);
            keyLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            keyLabel.setForeground(accentColor);
            
            javax.swing.JLabel descLabel = new javax.swing.JLabel(item[1]);
            descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            descLabel.setForeground(new Color(80, 80, 80));
            
            itemPanel.add(keyLabel, java.awt.BorderLayout.WEST);
            itemPanel.add(descLabel, java.awt.BorderLayout.CENTER);
            
            section.add(itemPanel);
            section.add(javax.swing.Box.createRigidArea(new Dimension(0, 5)));
        }
        
        return section;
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