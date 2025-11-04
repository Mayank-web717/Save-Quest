package com.gamifiedsavings.swing.theme;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * CYBERPUNK VAPORWAVE THEME - Wild, Neon, Eye-Catching!
 */
public class CyberpunkTheme {
    
    // NEON COLORS - Vivid and Glowing!
    public static final Color NEON_PINK = new Color(255, 16, 240);
    public static final Color NEON_CYAN = new Color(0, 255, 255);
    public static final Color NEON_PURPLE = new Color(191, 64, 191);
    public static final Color NEON_GREEN = new Color(57, 255, 20);
    public static final Color NEON_ORANGE = new Color(255, 128, 0);
    public static final Color NEON_BLUE = new Color(0, 150, 255);
    public static final Color NEON_YELLOW = new Color(255, 255, 0);
    
    // DARK BACKGROUNDS - Cyberpunk Style
    public static final Color DARK_BG = new Color(10, 10, 25);
    public static final Color DARKER_BG = new Color(5, 5, 15);
    public static final Color CARD_BG = new Color(20, 20, 40, 200);
    public static final Color SIDEBAR_BG = new Color(15, 15, 30);
    
    // GLOW COLORS - For effects
    public static final Color GLOW_PINK = new Color(255, 16, 240, 100);
    public static final Color GLOW_CYAN = new Color(0, 255, 255, 100);
    public static final Color GLOW_PURPLE = new Color(191, 64, 191, 100);
    
    // GRADIENT COLORS
    public static final Color GRADIENT_START = new Color(255, 0, 128);
    public static final Color GRADIENT_END = new Color(0, 255, 255);
    
    // TEXT COLORS
    public static final Color TEXT_NEON = new Color(0, 255, 255);
    public static final Color TEXT_PINK = new Color(255, 105, 180);
    public static final Color TEXT_WHITE = new Color(255, 255, 255);
    public static final Color TEXT_GLOW = new Color(255, 255, 255, 230);
    
    // FONTS - Futuristic!
    public static final Font FONT_TITLE = new Font("Arial Black", Font.BOLD, 32);
    public static final Font FONT_HEADER = new Font("Arial Black", Font.BOLD, 22);
    public static final Font FONT_SUBHEADER = new Font("Arial", Font.BOLD, 18);
    public static final Font FONT_BODY = new Font("Arial", Font.PLAIN, 15);
    public static final Font FONT_BUTTON = new Font("Arial Black", Font.BOLD, 15);
    
    // SPACING
    public static final int SPACING = 15;
    public static final int SPACING_LARGE = 25;
    
    // Create glowing border effect
    public static Border createGlowBorder(Color glowColor) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(glowColor, 2),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(glowColor.darker(), 1),
                new EmptyBorder(10, 10, 10, 10)
            )
        );
    }
    
    // Create neon border
    public static Border createNeonBorder(Color neonColor) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(neonColor, 3),
            new EmptyBorder(15, 15, 15, 15)
        );
    }
    
    // Achievement colors - Extra vibrant!
    public static final Color[] ACHIEVEMENT_COLORS = {
        new Color(255, 0, 255),    // Magenta
        new Color(0, 255, 255),    // Cyan
        new Color(255, 255, 0),    // Yellow
        new Color(255, 0, 128),    // Hot Pink
        new Color(128, 0, 255),    // Purple
        new Color(0, 255, 128),    // Mint
        new Color(255, 128, 0)     // Orange
    };
    
    // Status colors - Neon versions
    public static final Color STATUS_ACTIVE = new Color(0, 255, 255);
    public static final Color STATUS_COMPLETED = new Color(57, 255, 20);
    public static final Color STATUS_PAUSED = new Color(255, 128, 0);
    public static final Color STATUS_LOCKED = new Color(100, 100, 150);
    
    // Button gradient colors
    public static final Color BUTTON_START = new Color(255, 0, 128);
    public static final Color BUTTON_END = new Color(128, 0, 255);
    public static final Color BUTTON_HOVER_START = new Color(255, 50, 150);
    public static final Color BUTTON_HOVER_END = new Color(150, 50, 255);
}
