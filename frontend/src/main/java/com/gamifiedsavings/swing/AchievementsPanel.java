package com.gamifiedsavings.swing;

import java.awt.BorderLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class AchievementsPanel extends JPanel {
    private SavingsTrackerSwingApp mainApp;

    public AchievementsPanel(SavingsTrackerSwingApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout());
        add(new JLabel("Achievements - coming soon"), BorderLayout.CENTER);
    }
}