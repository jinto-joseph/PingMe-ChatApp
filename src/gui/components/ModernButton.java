package gui.components;

import java.awt.*;
import javax.swing.*;

/**
 * Modern styled button component
 */
public class ModernButton extends JButton {
    private Color backgroundColor;
    private Color hoverColor;
    private Color textColor;
    private boolean isRounded;
    
    public ModernButton(String text) {
        this(text, new Color(37, 211, 102), new Color(32, 191, 87), Color.WHITE, true);
    }
    
    public ModernButton(String text, Color bgColor, Color hoverColor, Color textColor, boolean rounded) {
        super(text);
        this.backgroundColor = bgColor;
        this.hoverColor = hoverColor;
        this.textColor = textColor;
        this.isRounded = rounded;
        
        setupButton();
    }
    
    private void setupButton() {
        setOpaque(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setForeground(textColor);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Hover effects
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                backgroundColor = hoverColor;
                repaint();
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                backgroundColor = ModernButton.this.backgroundColor;
                repaint();
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background
        g2d.setColor(backgroundColor);
        if (isRounded) {
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        } else {
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
        
        g2d.dispose();
        super.paintComponent(g);
    }
}