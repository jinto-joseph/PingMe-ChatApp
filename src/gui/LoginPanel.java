package gui;

import gui.components.ModernButton;
import gui.components.ModernTextField;
import java.awt.*;
import javax.swing.*;
import service.AuthService;

/**
 * Modern login screen for PingMe ChatApp - WhatsApp/Instagram/Facebook style
 */
public class LoginPanel extends JPanel {
    private final MainWindow mainWindow;
    private final ModernTextField emailField;
    private final JPasswordField passwordField;
    private final ModernButton loginButton;
    private final ModernButton registerButton;
    private final JLabel errorLabel;
    private final AuthService authService;

    public LoginPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.authService = new AuthService();
        
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        
        // Main container
        JPanel mainContainer = new JPanel();
        mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS));
        mainContainer.setBackground(new Color(245, 245, 245));
        mainContainer.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // Logo and title section
        JPanel logoPanel = createLogoPanel();
        mainContainer.add(logoPanel);
        mainContainer.add(Box.createVerticalStrut(40));
        
        // Login form
        JPanel formPanel = createFormPanel();
        mainContainer.add(formPanel);
        
        // Center the container
        add(mainContainer, BorderLayout.CENTER);
        
        // Initialize components
        emailField = new ModernTextField("Email or phone number");
        passwordField = createStyledPasswordField();
        loginButton = new ModernButton("Log In");
        registerButton = new ModernButton("Create New Account", 
            new Color(66, 103, 178), new Color(56, 93, 168), Color.WHITE, true);
        errorLabel = new JLabel("", SwingConstants.CENTER);
        
        setupFormPanel(formPanel);
        setupEventHandlers();
    }
    
    private JPanel createLogoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        
        // App icon/logo placeholder
        JLabel iconLabel = new JLabel("💬", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel("PingMe", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(new Color(29, 161, 242));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Connect with friends and the world around you", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(101, 103, 107));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(iconLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitleLabel);
        
        return panel;
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(221, 223, 226), 1),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));
        panel.setMaximumSize(new Dimension(400, 500));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        return panel;
    }
    
    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(Color.WHITE);
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(37, 211, 102), 2),
                    BorderFactory.createEmptyBorder(11, 14, 11, 14)
                ));
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });
        
        return field;
    }
    
    private void setupFormPanel(JPanel formPanel) {
        // Email field
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(12));
        
        // Password field
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(16));
        
        // Login button
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(loginButton);
        formPanel.add(Box.createVerticalStrut(12));
        
        // Error label
        errorLabel.setForeground(new Color(244, 67, 54));
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(errorLabel);
        formPanel.add(Box.createVerticalStrut(16));
        
        // Divider
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(new Color(221, 223, 226));
        formPanel.add(separator);
        formPanel.add(Box.createVerticalStrut(16));
        
        // Register button
        registerButton.setMaximumSize(new Dimension(200, 40));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(registerButton);
    }
    
    private void setupEventHandlers() {
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> mainWindow.switchScreen(new RegisterPanel(mainWindow)));
        
        // Enter key support
        passwordField.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String email = emailField.getActualText().trim();
        String password = new String(passwordField.getPassword());
        
        // Clear previous error
        errorLabel.setText("");
        
        // Validation
        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password");
            return;
        }
        
        // Show loading state
        loginButton.setText("Logging in...");
        loginButton.setEnabled(false);
        
        // Perform login in background thread
        SwingWorker<Boolean, Void> loginWorker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                // For demo purposes, accept demo credentials or use real authentication
                if (email.equals("demo@pingme.com") && password.equals("demo123")) {
                    return true;
                }
                
                // Try real authentication
                var result = authService.login(email, password);
                return result != null && result.isSuccess();
            }
            
            @Override
            protected void done() {
                try {
                    boolean success = get();
                    
                    loginButton.setText("Log In");
                    loginButton.setEnabled(true);
                    
                    if (success) {
                        mainWindow.switchScreen(new MainChatWindow(mainWindow));
                    } else {
                        showError("Invalid email or password. Try demo@pingme.com / demo123");
                    }
                } catch (Exception e) {
                    loginButton.setText("Log In");
                    loginButton.setEnabled(true);
                    showError("Login failed: " + e.getMessage());
                }
            }
        };
        
        loginWorker.execute();
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        // Auto-clear error after 5 seconds
        Timer timer = new Timer(5000, e -> errorLabel.setText(""));
        timer.setRepeats(false);
        timer.start();
    }
}
