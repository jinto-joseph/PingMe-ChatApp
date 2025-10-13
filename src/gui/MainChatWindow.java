package gui;

import gui.components.ModernButton;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import service.AuthService;
import service.ChatService;
import service.FriendService;

/**
 * Main chat window with WhatsApp-style interface
 */
public class MainChatWindow extends JPanel {
    private final MainWindow mainWindow;
    private final AuthService authService;
    private final ChatService chatService;
    private final FriendService friendService;
    
    // UI Components
    private JPanel sidebar;
    private JPanel chatList;
    private JPanel chatArea;
    private JPanel messageArea;
    private JTextField messageInput;
    private ModernButton sendButton;
    
    // Colors (WhatsApp-inspired)
    private static final Color SIDEBAR_COLOR = new Color(42, 47, 50);
    private static final Color CHAT_LIST_COLOR = new Color(17, 27, 33);
    private static final Color CHAT_AREA_COLOR = new Color(11, 20, 26);
    private static final Color MESSAGE_BUBBLE_SENT = new Color(0, 95, 77);
    private static final Color MESSAGE_BUBBLE_RECEIVED = new Color(38, 42, 45);
    private static final Color INPUT_AREA_COLOR = new Color(32, 44, 51);
    
    public MainChatWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.authService = new AuthService();
        this.chatService = new ChatService();
        this.friendService = new FriendService();
        
        initializeComponents();
        setupLayout();
        loadChatList();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(CHAT_AREA_COLOR);
        
        // Sidebar with user info and navigation
        sidebar = createSidebar();
        
        // Chat list panel
        chatList = createChatListPanel();
        
        // Main chat area
        chatArea = createChatArea();
    }
    
    private void setupLayout() {
        // Left side: Sidebar + Chat List
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(sidebar, BorderLayout.WEST);
        leftPanel.add(chatList, BorderLayout.CENTER);
        leftPanel.setPreferredSize(new Dimension(400, 0));
        
        add(leftPanel, BorderLayout.WEST);
        add(chatArea, BorderLayout.CENTER);
        
        // Add divider
        JSeparator divider = new JSeparator(JSeparator.VERTICAL);
        divider.setForeground(new Color(54, 57, 63));
        add(divider, BorderLayout.LINE_START);
    }
    
    private JPanel createSidebar() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(SIDEBAR_COLOR);
        panel.setPreferredSize(new Dimension(80, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // Profile section
        JPanel profileSection = createProfileSection();
        panel.add(profileSection);
        
        panel.add(Box.createVerticalStrut(30));
        
        // Navigation buttons
        panel.add(createNavButton("💬", "Chats", true));
        panel.add(Box.createVerticalStrut(15));
        panel.add(createNavButton("👥", "Friends", false));
        panel.add(Box.createVerticalStrut(15));
        panel.add(createNavButton("🏘️", "Groups", false));
        panel.add(Box.createVerticalStrut(15));
        panel.add(createNavButton("📊", "Analytics", false));
        
        panel.add(Box.createVerticalGlue());
        
        // Logout button
        JButton logoutBtn = createNavButton("🚪", "Logout", false);
        logoutBtn.addActionListener(e -> {
            authService.logout();
            mainWindow.switchScreen(new LoginPanel(mainWindow));
        });
        panel.add(logoutBtn);
        
        return panel;
    }
    
    private JPanel createProfileSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        
        // Profile picture placeholder
        JLabel avatarLabel = new JLabel("👤", SwingConstants.CENTER);
        avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setOpaque(true);
        avatarLabel.setBackground(new Color(0, 95, 77));
        avatarLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Make it circular-looking
        avatarLabel.setPreferredSize(new Dimension(50, 50));
        avatarLabel.setMaximumSize(new Dimension(50, 50));
        
        panel.add(avatarLabel);
        panel.add(Box.createVerticalStrut(8));
        
        // Status indicator
        JLabel statusLabel = new JLabel("🟢", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(statusLabel);
        
        return panel;
    }
    
    private JButton createNavButton(String icon, String tooltip, boolean active) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        button.setToolTipText(tooltip);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (active) {
            button.setBackground(new Color(0, 95, 77));
            button.setOpaque(true);
        } else {
            button.setForeground(new Color(174, 176, 179));
        }
        
        button.setPreferredSize(new Dimension(60, 50));
        button.setMaximumSize(new Dimension(60, 50));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!active) {
                    button.setBackground(new Color(54, 57, 63));
                    button.setOpaque(true);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (!active) {
                    button.setOpaque(false);
                }
            }
        });
        
        return button;
    }
    
    private JPanel createChatListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CHAT_LIST_COLOR);
        
        // Header
        JPanel header = createChatListHeader();
        panel.add(header, BorderLayout.NORTH);
        
        // Chat list
        JPanel listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(CHAT_LIST_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(listContainer);
        scrollPane.setBorder(null);
        scrollPane.setBackground(CHAT_LIST_COLOR);
        scrollPane.getViewport().setBackground(CHAT_LIST_COLOR);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createChatListHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CHAT_LIST_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Chats");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JButton newChatBtn = new JButton("➕");
        newChatBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        newChatBtn.setForeground(new Color(0, 168, 132));
        newChatBtn.setContentAreaFilled(false);
        newChatBtn.setBorderPainted(false);
        newChatBtn.setFocusPainted(false);
        newChatBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        newChatBtn.setToolTipText("New Chat");
        
        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(newChatBtn, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createChatArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CHAT_AREA_COLOR);
        
        // Welcome message when no chat selected
        JLabel welcomeLabel = new JLabel("<html><center>" +
            "<div style='text-align: center; color: #8696a0; font-size: 18px;'>" +
            "<p>💬</p>" +
            "<h2>Welcome to PingMe</h2>" +
            "<p>Select a chat to start messaging</p>" +
            "</div></center></html>", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        panel.add(welcomeLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadChatList() {
        // TODO: Load actual chats from database
        // For now, show demo chats
        addDemoChats();
    }
    
    private void addDemoChats() {
        JPanel listContainer = (JPanel) ((JScrollPane) chatList.getComponent(1)).getViewport().getView();
        
        // Demo chats
        listContainer.add(createChatItem("Alice Johnson", "Hey! How are you doing?", "2 min", true));
        listContainer.add(createChatItem("Bob Smith", "Thanks for the help yesterday", "1 hour", false));
        listContainer.add(createChatItem("Study Group", "Meeting at 3 PM today", "3 hours", true));
        listContainer.add(createChatItem("Mom", "Don't forget to call grandma", "1 day", false));
        listContainer.add(createChatItem("Work Team", "Project deadline extended", "2 days", false));
    }
    
    private JPanel createChatItem(String name, String lastMessage, String time, boolean hasNewMessage) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CHAT_LIST_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Avatar
        JLabel avatar = new JLabel(String.valueOf(name.charAt(0)), SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(0, 95, 77));
        avatar.setPreferredSize(new Dimension(48, 48));
        avatar.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 8));
        
        // Name and time
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        nameLabel.setForeground(Color.WHITE);
        
        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timeLabel.setForeground(new Color(134, 150, 160));
        
        topPanel.add(nameLabel, BorderLayout.WEST);
        topPanel.add(timeLabel, BorderLayout.EAST);
        
        // Last message
        JLabel messageLabel = new JLabel(lastMessage);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        messageLabel.setForeground(new Color(134, 150, 160));
        
        contentPanel.add(topPanel);
        contentPanel.add(Box.createVerticalStrut(4));
        contentPanel.add(messageLabel);
        
        // New message indicator
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        
        if (hasNewMessage) {
            JLabel newMsgIndicator = new JLabel("●");
            newMsgIndicator.setForeground(new Color(0, 168, 132));
            newMsgIndicator.setFont(new Font("Segoe UI", Font.BOLD, 16));
            rightPanel.add(newMsgIndicator, BorderLayout.NORTH);
        }
        
        panel.add(avatar, BorderLayout.WEST);
        panel.add(contentPanel, BorderLayout.CENTER);
        panel.add(rightPanel, BorderLayout.EAST);
        
        // Hover effect
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setBackground(new Color(54, 57, 63));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                panel.setBackground(CHAT_LIST_COLOR);
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                openChat(name);
            }
        });
        
        return panel;
    }
    
    private void openChat(String contactName) {
        // Replace chat area with actual chat interface
        chatArea.removeAll();
        
        JPanel actualChatPanel = createActualChatInterface(contactName);
        chatArea.add(actualChatPanel, BorderLayout.CENTER);
        
        chatArea.revalidate();
        chatArea.repaint();
    }
    
    private JPanel createActualChatInterface(String contactName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CHAT_AREA_COLOR);
        
        // Chat header
        JPanel header = createChatHeader(contactName);
        panel.add(header, BorderLayout.NORTH);
        
        // Messages area
        messageArea = new JPanel();
        messageArea.setLayout(new BoxLayout(messageArea, BoxLayout.Y_AXIS));
        messageArea.setBackground(CHAT_AREA_COLOR);
        messageArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JScrollPane messagesScroll = new JScrollPane(messageArea);
        messagesScroll.setBorder(null);
        messagesScroll.setBackground(CHAT_AREA_COLOR);
        messagesScroll.getViewport().setBackground(CHAT_AREA_COLOR);
        panel.add(messagesScroll, BorderLayout.CENTER);
        
        // Input area
        JPanel inputPanel = createMessageInputArea();
        panel.add(inputPanel, BorderLayout.SOUTH);
        
        // Load demo messages
        loadDemoMessages(contactName);
        
        return panel;
    }
    
    private JPanel createChatHeader(String contactName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(INPUT_AREA_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Contact info
        JPanel contactInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        contactInfo.setOpaque(false);
        
        JLabel avatar = new JLabel(String.valueOf(contactName.charAt(0)), SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(0, 95, 77));
        avatar.setPreferredSize(new Dimension(40, 40));
        
        JPanel namePanel = new JPanel();
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.setOpaque(false);
        namePanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        
        JLabel nameLabel = new JLabel(contactName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(Color.WHITE);
        
        JLabel statusLabel = new JLabel("last seen recently");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(134, 150, 160));
        
        namePanel.add(nameLabel);
        namePanel.add(statusLabel);
        
        contactInfo.add(avatar);
        contactInfo.add(namePanel);
        
        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        
        JButton videoCall = new JButton("📹");
        JButton voiceCall = new JButton("📞");
        JButton moreOptions = new JButton("⋮");
        
        styleHeaderButton(videoCall);
        styleHeaderButton(voiceCall);
        styleHeaderButton(moreOptions);
        
        actions.add(videoCall);
        actions.add(voiceCall);
        actions.add(moreOptions);
        
        panel.add(contactInfo, BorderLayout.WEST);
        panel.add(actions, BorderLayout.EAST);
        
        return panel;
    }
    
    private void styleHeaderButton(JButton button) {
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        button.setForeground(new Color(134, 150, 160));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(40, 40));
    }
    
    private JPanel createMessageInputArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(INPUT_AREA_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Input field
        messageInput = new JTextField();
        messageInput.setBackground(new Color(54, 57, 63));
        messageInput.setForeground(Color.WHITE);
        messageInput.setCaretColor(Color.WHITE);
        messageInput.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        messageInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Send button
        sendButton = new ModernButton("Send");
        sendButton.setPreferredSize(new Dimension(80, 40));
        
        // Emoji and attachment buttons
        JButton emojiBtn = new JButton("😊");
        JButton attachBtn = new JButton("📎");
        
        styleInputButton(emojiBtn);
        styleInputButton(attachBtn);
        
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftButtons.setOpaque(false);
        leftButtons.add(emojiBtn);
        leftButtons.add(attachBtn);
        
        panel.add(leftButtons, BorderLayout.WEST);
        panel.add(messageInput, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);
        
        // Event handlers
        sendButton.addActionListener(e -> sendMessage());
        messageInput.addActionListener(e -> sendMessage());
        
        return panel;
    }
    
    private void styleInputButton(JButton button) {
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        button.setForeground(new Color(134, 150, 160));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(35, 35));
    }
    
    private void loadDemoMessages(String contactName) {
        // Add demo messages
        addMessage("Hey! How are you doing?", false, "10:30 AM");
        addMessage("I'm doing great! Thanks for asking 😊", true, "10:32 AM");
        addMessage("What are your plans for the weekend?", false, "10:35 AM");
        addMessage("I'm thinking of going hiking. Want to join?", true, "10:37 AM");
        addMessage("That sounds awesome! Count me in 🏔️", false, "10:40 AM");
    }
    
    private void addMessage(String text, boolean isSent, String time) {
        JPanel messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.X_AXIS));
        messagePanel.setOpaque(false);
        messagePanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        
        JPanel messageBubble = new JPanel(new BorderLayout());
        messageBubble.setBackground(isSent ? MESSAGE_BUBBLE_SENT : MESSAGE_BUBBLE_RECEIVED);
        messageBubble.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        messageBubble.setMaximumSize(new Dimension(400, Integer.MAX_VALUE));
        
        JLabel messageLabel = new JLabel("<html><div style='width: 300px;'>" + text + "</div></html>");
        messageLabel.setForeground(Color.WHITE);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JLabel timeLabel = new JLabel(time);
        timeLabel.setForeground(new Color(134, 150, 160));
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        
        messageBubble.add(messageLabel, BorderLayout.CENTER);
        messageBubble.add(timeLabel, BorderLayout.SOUTH);
        
        if (isSent) {
            messagePanel.add(Box.createHorizontalGlue());
            messagePanel.add(messageBubble);
        } else {
            messagePanel.add(messageBubble);
            messagePanel.add(Box.createHorizontalGlue());
        }
        
        messageArea.add(messagePanel);
        messageArea.add(Box.createVerticalStrut(8));
        
        // Auto scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollPane scrollPane = (JScrollPane) messageArea.getParent().getParent();
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
    
    private void sendMessage() {
        String text = messageInput.getText().trim();
        if (!text.isEmpty()) {
            // Add message to UI
            java.time.LocalTime now = java.time.LocalTime.now();
            String timeStr = String.format("%02d:%02d", now.getHour(), now.getMinute());
            addMessage(text, true, timeStr);
            
            // Clear input
            messageInput.setText("");
            
            // TODO: Send to backend service
            // chatService.sendMessage(...)
            
            // Simulate response (demo)
            Timer responseTimer = new Timer(1500, e -> {
                String[] responses = {
                    "Got it! 👍",
                    "Thanks for letting me know!",
                    "Sounds good to me 😊",
                    "I'll get back to you on that",
                    "Perfect timing!"
                };
                String response = responses[(int) (Math.random() * responses.length)];
                java.time.LocalTime responseTime = java.time.LocalTime.now();
                String responseTimeStr = String.format("%02d:%02d", responseTime.getHour(), responseTime.getMinute());
                addMessage(response, false, responseTimeStr);
            });
            responseTimer.setRepeats(false);
            responseTimer.start();
        }
    }
}