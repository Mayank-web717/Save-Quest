package com.gamifiedsavings.swing;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.FlatLightLaf;

public class SavingsTrackerSwingApp extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel sidebarPanel;
    private Color accentColor = new Color(70, 130, 180);

    private final ApiClient apiClient = new ApiClient();
    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private ProfilePanel profilePanel;

    public SavingsTrackerSwingApp() {
        // Set modern look and feel
        FlatLightLaf.setup();
        
        setTitle("Gamified Savings Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setBackground(new Color(245, 245, 250));

        // Create main container with border layout
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(new Color(245, 245, 250));

        // Create and setup sidebar
        sidebarPanel = createSidebar();
        container.add(sidebarPanel, BorderLayout.WEST);

        // Main content area
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(245, 245, 250));

        // Initialize panels
        loginPanel = new LoginPanel(this, apiClient);
        dashboardPanel = new DashboardPanel(this, apiClient);
        SavingsGoalsPanel savingsGoalsPanel = new SavingsGoalsPanel(this);
        AchievementsPanel achievementsPanel = new AchievementsPanel(this);
        profilePanel = new ProfilePanel(this, apiClient);

        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(dashboardPanel, "DASHBOARD");
        mainPanel.add(savingsGoalsPanel, "SAVINGS_GOALS");
        mainPanel.add(achievementsPanel, "ACHIEVEMENTS");
        mainPanel.add(profilePanel, "PROFILE");

        add(mainPanel);

        // Show login panel by default
        cardLayout.show(mainPanel, "LOGIN");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 230, 230)));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Add logo/title area
        JLabel titleLabel = new JLabel("Savings Tracker");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(accentColor);
        titleLabel.setBorder(new EmptyBorder(20, 15, 20, 15));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(titleLabel);

        // Add navigation buttons
        String[][] menuItems = {
            {"Dashboard", "DASHBOARD"},
            {"Goals", "SAVINGS_GOALS"},
            {"Achievements", "ACHIEVEMENTS"},
            {"Profile", "PROFILE"}
        };

        for (String[] item : menuItems) {
            JButton btn = createMenuButton(item[0], item[1]);
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }

        // Add logout at bottom
        sidebar.add(Box.createVerticalGlue());
        JButton logoutBtn = createMenuButton("Logout", "LOGIN");
        logoutBtn.setForeground(new Color(200, 50, 50));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logoutBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        return sidebar;
    }

    private JButton createMenuButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(new Color(70, 70, 70));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));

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
        cardLayout.show(mainPanel, panelName);
    }

    public void onLoginSuccess(org.json.JSONObject jwtResponse) {
        try {
            // Update profile fields
            profilePanel.loadUserProfile(
                jwtResponse.optString("username"),
                jwtResponse.optString("email"),
                ""
            );
            // Refresh dashboard from server
            dashboardPanel.refreshFromServer();
            showPanel("DASHBOARD");
        } catch (Exception ex) {
            ex.printStackTrace();
            showPanel("DASHBOARD");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception ex) {
                System.err.println("Failed to initialize FlatLaf");
            }
            SavingsTrackerSwingApp app = new SavingsTrackerSwingApp();
            app.setVisible(true);
        });
    }
}