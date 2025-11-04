package com.gamifiedsavings.swing.components;

import com.gamifiedsavings.swing.theme.CyberpunkTheme;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Neon Glowing Button with Gradient and Hover Effects
 */
public class NeonButton extends JButton {
    private boolean isHovered = false;
    private float glowIntensity = 0.0f;
    private Timer glowTimer;
    
    public NeonButton(String text) {
        super(text);
        setFont(CyberpunkTheme.FONT_BUTTON);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(180, 50));
        
        // Glow animation timer
        glowTimer = new Timer(50, e -> {
            if (isHovered && glowIntensity < 1.0f) {
                glowIntensity += 0.1f;
                repaint();
            } else if (!isHovered && glowIntensity > 0.0f) {
                glowIntensity -= 0.1f;
                repaint();
            }
        });
        glowTimer.start();
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw glow effect
        if (glowIntensity > 0) {
            for (int i = 0; i < 5; i++) {
                int alpha = (int)(30 * glowIntensity * (5 - i) / 5);
                g2d.setColor(new Color(255, 0, 255, alpha));
                g2d.fillRoundRect(-i, -i, width + i * 2, height + i * 2, 25, 25);
            }
        }
        
        // Draw gradient background
        GradientPaint gradient;
        if (isHovered) {
            gradient = new GradientPaint(0, 0, CyberpunkTheme.BUTTON_HOVER_START, 
                                        width, height, CyberpunkTheme.BUTTON_HOVER_END);
        } else {
            gradient = new GradientPaint(0, 0, CyberpunkTheme.BUTTON_START, 
                                        width, height, CyberpunkTheme.BUTTON_END);
        }
        g2d.setPaint(gradient);
        g2d.fillRoundRect(0, 0, width, height, 20, 20);
        
        // Draw neon border
        g2d.setColor(CyberpunkTheme.NEON_CYAN);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(1, 1, width - 2, height - 2, 20, 20);
        
        g2d.dispose();
        super.paintComponent(g);
    }
}
