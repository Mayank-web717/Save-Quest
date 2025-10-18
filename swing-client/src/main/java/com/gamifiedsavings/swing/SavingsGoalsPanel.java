package com.gamifiedsavings.swing;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class SavingsGoalsPanel extends JPanel {
    public SavingsGoalsPanel(SavingsTrackerSwingApp app) {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(0, 0, 0, 0));
        
        // Add the SavingsGoalPanel to this container
        SavingsGoalPanel savingsGoalPanel = new SavingsGoalPanel(app);
        add(savingsGoalPanel, BorderLayout.CENTER);
    }
}
