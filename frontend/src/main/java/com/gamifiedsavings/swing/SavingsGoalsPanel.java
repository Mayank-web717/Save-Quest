package com.gamifiedsavings.swing;

import java.awt.BorderLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class SavingsGoalsPanel extends JPanel {
    private SavingsTrackerSwingApp mainApp;

    public SavingsGoalsPanel(SavingsTrackerSwingApp app) {
        this.mainApp = app;
        setLayout(new BorderLayout());
        add(new JLabel("Savings Goals - coming soon"), BorderLayout.CENTER);
    }
}