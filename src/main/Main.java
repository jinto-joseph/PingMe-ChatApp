package main;

import database.DBConnection;
import service.AuthService;
import service.ChatService;
import service.FriendService;
import service.GroupService;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main Application Entry Point for PingMe ChatApp
 * Initializes the application, services, and GUI
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class Main {
    
    // Application constants
    private static final String APP_NAME = "PingMe - Instant Messaging";
    private static final String APP_VERSION = "1.0.0";
    
    // Services
    private static AuthService authService;
    private static ChatService chatService;
    private static FriendService friendService;
    private static GroupService groupService;
    
    // GUI Components (placeholders for frontend integration)
    private static JFrame mainFrame;
    
    /**
     * Application entry point
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        System.out.println("=".repeat(50));
        System.out.println("Starting " + APP_NAME + " v" + APP_VERSION);
        System.out.println("Backend Developer: Jinto Joseph");
        System.out.println("Frontend Developer: Lukson Akhi Elakattu");
        System.out.println("=".repeat(50));
        
        try {
            // Initialize application
            initializeApplication();
            
            // Test database connection
            if (testDatabaseConnection()) {
                System.out.println("✅ Database connection successful");
                
                // Initialize services
                initializeServices();
                System.out.println("✅ Services initialized");
                
                // Initialize GUI
                initializeGUI();
                System.out.println("✅ GUI initialized");
                
                System.out.println("🚀 PingMe application started successfully!");
                
            } else {
                System.err.println("❌ Database connection failed. Please check your configuration.");
                showErrorDialog("Database Connection Failed", 
                    "Could not connect to the database. Please check your PostgreSQL configuration.");
                System.exit(1);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Failed to start application: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Application Error", "Failed to start PingMe: " + e.getMessage());
            System.exit(1);
        }
    }
    
    /**
     * Initialize application settings and configurations
     */
    private static void initializeApplication() {
        // Set system properties for better GUI appearance
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        
        // Set look and feel to system default
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("System".equals(info.getName()) || "Windows".equals(info.getName()) || 
                    "GTK+".equals(info.getName()) || "Aqua".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Warning: Could not set system look and feel");
        }
        
        // Configure application for high DPI displays
        System.setProperty("sun.java2d.uiScale", "1.0");
    }
    
    /**
     * Test database connection
     * @return true if connection is successful
     */
    private static boolean testDatabaseConnection() {
        try {
            DBConnection dbConnection = DBConnection.getInstance();
            boolean connected = dbConnection.testConnection();
            
            if (connected) {
                System.out.println("Database Info:");
                System.out.println(dbConnection.getConnectionInfo());
            }
            
            return connected;
        } catch (Exception e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Initialize backend services
     */
    private static void initializeServices() {
        authService = new AuthService();
        chatService = new ChatService();
        friendService = new FriendService();
        groupService = new GroupService();
        
        System.out.println("Backend services ready:");
        System.out.println("- Authentication Service");
        System.out.println("- Chat Service");
        System.out.println("- Friend Service");
        System.out.println("- Group Service");
    }
    
    /**
     * Initialize GUI components
     */
    private static void initializeGUI() {
        SwingUtilities.invokeLater(() -> {
            createMainFrame();
            showWelcomeScreen();
        });
    }
    
    /**
     * Create main application frame
     */
    private static void createMainFrame() {
        mainFrame = new JFrame(APP_NAME);
        mainFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        mainFrame.setSize(1000, 700);
        mainFrame.setLocationRelativeTo(null);
        
        // Add window listener for cleanup on close
        mainFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleApplicationExit();
            }
        });
        
        // Set application icon (placeholder)
        try {
            // In a real implementation, you would load an actual icon
            // ImageIcon icon = new ImageIcon(Main.class.getResource("/assets/pingme-icon.png"));
            // mainFrame.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Warning: Could not load application icon");
        }
    }
    
    /**
     * Show welcome/login screen
     */
    private static void showWelcomeScreen() {
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(new Color(240, 248, 255));
        
        // Header
        JPanel headerPanel = createHeaderPanel();
        welcomePanel.add(headerPanel, BorderLayout.NORTH);
        
        // Center content
        JPanel centerPanel = createWelcomeCenterPanel();
        welcomePanel.add(centerPanel, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = createFooterPanel();
        welcomePanel.add(footerPanel, BorderLayout.SOUTH);
        
        mainFrame.setContentPane(welcomePanel);
        mainFrame.setVisible(true);
    }
    
    /**
     * Create header panel
     */
    private static JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(new Color(70, 130, 180));
        
        JLabel titleLabel = new JLabel("💬 " + APP_NAME);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        panel.add(titleLabel);
        return panel;
    }
    
    /**
     * Create welcome center panel
     */
    private static JPanel createWelcomeCenterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Welcome message
        JLabel welcomeLabel = new JLabel("<html><center>" +
            "<h1>Welcome to PingMe!</h1>" +
            "<p>Instant Messaging. Simple. Smart. Secure.</p>" +
            "<br>" +
            "<p><strong>Features:</strong></p>" +
            "<ul>" +
            "<li>🔐 Secure Login & Registration</li>" +
            "<li>💬 Private & Group Chats</li>" +
            "<li>👥 Friend Request System</li>" +
            "<li>📨 Offline Message Delivery</li>" +
            "<li>🕓 Ephemeral Messages</li>" +
            "<li>📊 Chat Analytics Dashboard</li>" +
            "</ul>" +
            "</center></html>");
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(welcomeLabel, gbc);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.setOpaque(false);
        
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        JButton testDBButton = new JButton("Test Database");
        JButton exitButton = new JButton("Exit");
        
        // Style buttons
        styleButton(loginButton, new Color(70, 130, 180));
        styleButton(registerButton, new Color(60, 179, 113));
        styleButton(testDBButton, new Color(255, 140, 0));
        styleButton(exitButton, new Color(220, 20, 60));
        
        // Add action listeners
        loginButton.addActionListener(e -> showLoginDemo());
        registerButton.addActionListener(e -> showRegisterDemo());
        testDBButton.addActionListener(e -> runDatabaseTest());
        exitButton.addActionListener(e -> handleApplicationExit());
        
        buttonsPanel.add(loginButton);
        buttonsPanel.add(registerButton);
        buttonsPanel.add(testDBButton);
        buttonsPanel.add(exitButton);
        
        gbc.gridy = 1;
        panel.add(buttonsPanel, gbc);
        
        return panel;
    }
    
    /**
     * Create footer panel
     */
    private static JPanel createFooterPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(new Color(230, 230, 230));
        
        JLabel footerLabel = new JLabel("Developed by Jinto Joseph & Lukson Akhi Elakattu | " +
            "Karunya Institute of Technology & Sciences (2025)");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(100, 100, 100));
        
        panel.add(footerLabel);
        return panel;
    }
    
    /**
     * Style a button
     */
    private static void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(120, 35));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
    }
    
    /**
     * Show login demo (placeholder for frontend integration)
     */
    private static void showLoginDemo() {
        String username = JOptionPane.showInputDialog(mainFrame, 
            "Enter username (demo mode):", "Login Demo", JOptionPane.QUESTION_MESSAGE);
        
        if (username != null && !username.trim().isEmpty()) {
            // Demo login - in real implementation, this would use the GUI login form
            JOptionPane.showMessageDialog(mainFrame, 
                "Demo: Login functionality would be handled by the frontend GUI.\n" +
                "Backend AuthService is ready for integration.\n" +
                "Username entered: " + username.trim(), 
                "Login Demo", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Show register demo (placeholder for frontend integration)
     */
    private static void showRegisterDemo() {
        JOptionPane.showMessageDialog(mainFrame, 
            "Demo: Registration functionality would be handled by the frontend GUI.\n" +
            "Backend AuthService is ready for integration with:\n" +
            "- User validation\n" +
            "- Password hashing\n" +
            "- Database storage", 
            "Register Demo", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Run database test and show results
     */
    private static void runDatabaseTest() {
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return testDatabaseConnection();
            }
            
            @Override
            protected void done() {
                try {
                    boolean connected = get();
                    if (connected) {
                        JOptionPane.showMessageDialog(mainFrame, 
                            "✅ Database connection successful!\n" +
                            "PostgreSQL database is ready for PingMe.\n" +
                            "All backend services are operational.", 
                            "Database Test", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(mainFrame, 
                            "❌ Database connection failed!\n" +
                            "Please check your PostgreSQL configuration.", 
                            "Database Test", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(mainFrame, 
                        "❌ Database test error: " + e.getMessage(), 
                        "Database Test", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Handle application exit
     */
    private static void handleApplicationExit() {
        int result = JOptionPane.showConfirmDialog(mainFrame, 
            "Are you sure you want to exit PingMe?", 
            "Exit Confirmation", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            // Cleanup services
            cleanup();
            
            // Close application
            System.out.println("👋 PingMe application shutting down...");
            System.exit(0);
        }
    }
    
    /**
     * Cleanup resources before exit
     */
    private static void cleanup() {
        try {
            // Logout current user if logged in
            if (authService != null && authService.isLoggedIn()) {
                authService.logout();
                System.out.println("User logged out successfully");
            }
            
            // Shutdown chat service scheduler
            if (chatService != null) {
                chatService.shutdown();
                System.out.println("Chat service shutdown completed");
            }
            
            // Close database connection
            DBConnection.getInstance().closeConnection();
            System.out.println("Database connection closed");
            
        } catch (Exception e) {
            System.err.println("Warning: Error during cleanup: " + e.getMessage());
        }
    }
    
    /**
     * Show error dialog
     */
    private static void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Get services for frontend integration
     */
    public static AuthService getAuthService() {
        return authService;
    }
    
    public static ChatService getChatService() {
        return chatService;
    }
    
    public static FriendService getFriendService() {
        return friendService;
    }
    
    public static GroupService getGroupService() {
        return groupService;
    }
    
    public static JFrame getMainFrame() {
        return mainFrame;
    }
}