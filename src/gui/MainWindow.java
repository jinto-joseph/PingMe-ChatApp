package gui;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window for PingMe ChatApp
 * Handles navigation between screens
 */
public class MainWindow extends JFrame {
    public MainWindow() {
        setTitle("PingMe - Instant Messaging");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        // Show login screen by default
        setContentPane(new LoginPanel(this));
    }

    /**
     * Switch to a new screen (panel)
     */
    public void switchScreen(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }
}
