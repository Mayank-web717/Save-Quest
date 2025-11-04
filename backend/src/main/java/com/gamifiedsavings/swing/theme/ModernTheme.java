package com.gamifiedsavings.swing.theme;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Modern, Vibrant, Clean Theme - Light and Colorful!
 */
public class ModernTheme {
    
    // VIBRANT PRIMARY COLORS
    public static final Color PRIMARY = new Color(99, 102, 241);        // Indigo
    public static final Color PRIMARY_LIGHT = new Color(129, 140, 248);
    public static final Color PRIMARY_DARK = new Color(79, 70, 229);
    
    // ACCENT COLORS - Bright and Happy!
    public static final Color SUCCESS = new Color(34, 197, 94);         // Green
    public static final Color WARNING = new Color(251, 146, 60);        // Orange
    public static final Color DANGER = new Color(239, 68, 68);          // Red
    public static final Color INFO = new Color(59, 130, 246);           // Blue
    public static final Color PURPLE = new Color(168, 85, 247);         // Purple
    public static final Color PINK = new Color(236, 72, 153);           // Pink
    public static final Color TEAL = new Color(20, 184, 166);           // Teal
    
    // BACKGROUND COLORS - Light and Fresh
    public static final Color BG_PRIMARY = new Color(249, 250, 251);    // Very Light Gray
    public static final Color BG_SECONDARY = Color.WHITE;
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HOVER = new Color(243, 244, 246);
    
    // TEXT COLORS
    public static final Color TEXT_PRIMARY = new Color(17, 24, 39);     // Dark Gray
    public static final Color TEXT_SECONDARY = new Color(107, 114, 128); // Medium Gray
    public static final Color TEXT_LIGHT = new Color(156, 163, 175);    // Light Gray
    
    // BORDER COLORS
    public static final Color BORDER_LIGHT = new Color(229, 231, 235);
    public static final Color BORDER_MEDIUM = new Color(209, 213, 219);
    
    // GRADIENT COLORS
    public static final Color GRADIENT_START = new Color(99, 102, 241);
    public static final Color GRADIENT_END = new Color(168, 85, 247);
    
    // FONTS - Modern and Clean
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    
    // SPACING
    public static final int SPACING_XS = 4;
    public static final int SPACING_SM = 8;
    public static final int SPACING_MD = 12;
    public static final int SPACING_LG = 16;
    public static final int SPACING_XL = 24;
    
    // SHADOWS (simulated with borders)
    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT, 1),
            new EmptyBorder(SPACING_LG, SPACING_LG, SPACING_LG, SPACING_LG)
        );
    }
    
    public static Border createElevatedBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_MEDIUM, 2),
            new EmptyBorder(SPACING_LG, SPACING_LG, SPACING_LG, SPACING_LG)
        );
    }
    
    // STATUS COLORS
    public static final Color STATUS_ACTIVE = new Color(59, 130, 246);
    public static final Color STATUS_COMPLETED = new Color(34, 197, 94);
    public static final Color STATUS_PAUSED = new Color(251, 146, 60);
    public static final Color STATUS_CANCELLED = new Color(156, 163, 175);
    
    // ACHIEVEMENT COLORS - Rainbow!
    public static final Color[] ACHIEVEMENT_COLORS = {
        new Color(239, 68, 68),    // Red
        new Color(251, 146, 60),   // Orange
        new Color(234, 179, 8),    // Yellow
        new Color(34, 197, 94),    // Green
        new Color(59, 130, 246),   // Blue
        new Color(99, 102, 241),   // Indigo
        new Color(168, 85, 247)    // Purple
    };
}
