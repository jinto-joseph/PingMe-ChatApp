package gui.components;

import java.awt.*;
import javax.swing.*;

/**
 * Modern input field component similar to WhatsApp/Instagram
 */
public class ModernTextField extends JTextField {
    private String placeholder;
    private boolean showPlaceholder = true;
    
    public ModernTextField(String placeholder) {
        this.placeholder = placeholder;
        setupTextField();
    }
    
    private void setupTextField() {
        setOpaque(false);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setBackground(Color.WHITE);
        
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (showPlaceholder) {
                    setText("");
                    setForeground(Color.BLACK);
                    showPlaceholder = false;
                }
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(37, 211, 102), 2),
                    BorderFactory.createEmptyBorder(11, 14, 11, 14)
                ));
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (getText().isEmpty()) {
                    showPlaceholder = true;
                    setText(placeholder);
                    setForeground(Color.GRAY);
                }
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });
        
        // Initialize with placeholder
        setText(placeholder);
        setForeground(Color.GRAY);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background
        g2d.setColor(getBackground());
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
        
        g2d.dispose();
        super.paintComponent(g);
    }
    
    public String getActualText() {
        return showPlaceholder ? "" : getText();
    }
}