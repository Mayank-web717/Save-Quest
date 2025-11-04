package com.gamifiedsavings.swing.theme;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Centralized theme configuration for consistent UI across the application
 */
public class AppTheme {
    
    // Primary Colors
    public static final Color PRIMARY = new Color(70, 130, 180);           // Steel Blue
    public static final Color PRIMARY_DARK = new Color(50, 100, 150);
    public static final Color PRIMARY_LIGHT = new Color(100, 160, 210);
    
    // Accent Colors
    public static final Color SUCCESS = new Color(46, 125, 50);            // Green
    public static final Color WARNING = new Color(255, 152, 0);            // Orange
    public static final Color DANGER = new Color(211, 47, 47);             // Red
    public static final Color INFO = new Color(33, 150, 243);              // Blue
    
    // Background Colors
    public static final Color BACKGROUND = new Color(245, 245, 250);       // Light Gray
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color SIDEBAR_BACKGROUND = new Color(250, 250, 252);
    
    // Text Colors
    public static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    public static final Color TEXT_SECONDARY = new Color(100, 100, 100);
    public static final Color TEXT_DISABLED = new Color(180, 180, 180);
    
    // Border Colors
    public static final Color BORDER_LIGHT = new Color(230, 230, 230);
    public static final Color BORDER_MEDIUM = new Color(200, 200, 200);
    public static final Color BORDER_DARK = new Color(150, 150, 150);
    
    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    
    // Spacing
    public static final int SPACING_SMALL = 5;
    public static final int SPACING_MEDIUM = 10;
    public static final int SPACING_LARGE = 15;
    public static final int SPACING_XLARGE = 20;
    
    // Border Radius
    public static final int RADIUS_SMALL = 5;
    public static final int RADIUS_MEDIUM = 10;
    public static final int RADIUS_LARGE = 15;
    
    // Shadows (simulated with borders)
    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_LIGHT, 1, true),
            new EmptyBorder(0, 0, 0, 0)
        );
    }
    
    public static Border createPanelBorder() {
        return BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_LIGHT, 1, true),
            new EmptyBorder(SPACING_LARGE, SPACING_LARGE, SPACING_LARGE, SPACING_LARGE)
        );
    }
    
    public static Border createSectionBorder() {
        return new EmptyBorder(SPACING_XLARGE, SPACING_XLARGE, SPACING_XLARGE, SPACING_XLARGE);
    }
    
    // Achievement Colors
    public static final Color ACHIEVEMENT_BRONZE = new Color(205, 127, 50);
    public static final Color ACHIEVEMENT_SILVER = new Color(192, 192, 192);
    public static final Color ACHIEVEMENT_GOLD = new Color(255, 215, 0);
    public static final Color ACHIEVEMENT_PLATINUM = new Color(138, 43, 226);
    public static final Color ACHIEVEMENT_DIAMOND = new Color(185, 242, 255);
    
    // Status Colors
    public static final Color STATUS_ACTIVE = new Color(33, 150, 243);
    public static final Color STATUS_COMPLETED = new Color(46, 125, 50);
    public static final Color STATUS_PAUSED = new Color(255, 152, 0);
    public static final Color STATUS_CANCELLED = new Color(158, 158, 158);
    
    // Chart Colors
    public static final Color[] CHART_COLORS = {
        PRIMARY,
        SUCCESS,
        WARNING,
        INFO,
        new Color(156, 39, 176),
        new Color(233, 30, 99),
        new Color(255, 87, 34)
    };
}
