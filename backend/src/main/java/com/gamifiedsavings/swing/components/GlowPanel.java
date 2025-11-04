package com.gamifiedsavings.swing.components;

import com.gamifiedsavings.swing.theme.CyberpunkTheme;
import javax.swing.*;
import java.awt.*;

/**
 * Panel with glowing neon border and gradient background
 */
public class GlowPanel extends JPanel {
    private Color glowColor;
    private boolean animated;
    private float animationPhase = 0;
    private Timer animationTimer;
    
    public GlowPanel(Color glowColor, boolean animated) {
        this.glowColor = glowColor;
        this.animated = animated;
        setOpaque(false);
        
        if (animated) {
            animationTimer = new Timer(50, e -> {
                animationPhase += 0.05f;
                if (animationPhase > Math.PI * 2) {
                    animationPhase = 0;
                }
                repaint();
            });
            animationTimer.start();
        }
    }
    
    public GlowPanel(Color glowColor) {
        this(glowColor, false);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw dark gradient background
        GradientPaint bgGradient = new GradientPaint(
            0, 0, CyberpunkTheme.CARD_BG,
            width, height, CyberpunkTheme.DARKER_BG
        );
        g2d.setPaint(bgGradient);
        g2d.fillRoundRect(0, 0, width, height, 20, 20);
        
        // Draw animated glow
        if (animated) {
            int alpha = (int)(100 + 50 * Math.sin(animationPhase));
            Color animatedGlow = new Color(
                glowColor.getRed(),
                glowColor.getGreen(),
                glowColor.getBlue(),
                alpha
            );
            g2d.setColor(animatedGlow);
        } else {
            g2d.setColor(glowColor);
        }
        
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(2, 2, width - 4, height - 4, 20, 20);
        
        // Inner glow
        g2d.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 50));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(4, 4, width - 8, height - 8, 18, 18);
        
        g2d.dispose();
    }
}
