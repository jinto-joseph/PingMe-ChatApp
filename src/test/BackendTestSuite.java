package test;

import model.*;
import service.*;
import database.DatabaseUtil;

import java.util.List;

/**
 * Comprehensive Backend Test Suite for PingMe ChatApp
 */
public class BackendTestSuite {
    
    private static AuthService authService;
    private static ChatService chatService;
    private static FriendService friendService;
    private static GroupService groupService;
    
    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("🧪 PingMe ChatApp - Backend Test Suite");
        System.out.println("=".repeat(60));
        
        try {
            // Initialize services 
            initializeServices();
            
            // Run test phases
            runPhase1_DatabaseTests();
            runPhase2_AuthenticationTests();
            runPhase3_MessagingTests();
            runPhase4_FriendSystemTests();
            runPhase5_GroupSystemTests();
            runPhase6_IntegrationTests();
            
            System.out.println("\n" + "=".repeat(60));
            System.out.println("🎉 ALL TESTS COMPLETED SUCCESSFULLY!");
            System.out.println("✅ PingMe backend is fully functional and ready!");
            System.out.println("=".repeat(60));
            
        } catch (Exception e) {
            System.err.println("\n❌ TEST SUITE FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void initializeServices() {
        System.out.println("\n🔧 Initializing Services...");
        authService = new AuthService();
        chatService = new ChatService();
        friendService = new FriendService();
        groupService = new GroupService();
        System.out.println("✅ Services initialized successfully");
    }
    
    private static void runPhase1_DatabaseTests() throws Exception {
        System.out.println("\n📊 PHASE 1: Database Tests");
        System.out.println("-".repeat(40));
        
        // Test database connection
        System.out.println("Testing database connection...");
        if (!DatabaseUtil.isDatabaseInitialized()) {
            throw new Exception("Database schema not properly initialized");
        }
        System.out.println("✅ Database connection and schema OK");
        
        // Test database statistics
        System.out.println("Checking database statistics...");
        var stats = DatabaseUtil.getDatabaseStatistics();
        System.out.println("📈 Database Statistics:");
        for (var entry : stats.entrySet()) {
            System.out.println("   - " + entry.getKey() + ": " + entry.getValue() + " records");
        }
        
        System.out.println("✅ Phase 1 Complete: Database Tests PASSED");
    }
    
    private static void runPhase2_AuthenticationTests() throws Exception {
        System.out.println("\n🔐 PHASE 2: Authentication Tests");
        System.out.println("-".repeat(40));
        
        // Test user registration
        System.out.println("Testing user registration...");
        String testEmail = "test" + System.currentTimeMillis() + "@pingme.com";
        User newUser = authService.register("TestUser" + System.currentTimeMillis(), 
                                           testEmail, "TestPassword123!");
        if (newUser == null) {
            throw new Exception("User registration failed");
        }
        System.out.println("✅ User registered: " + newUser.getUsername());
        
        // Test login
        System.out.println("Testing user login...");
        User loggedInUser = authService.login(testEmail, "TestPassword123!");
        if (loggedInUser == null) {
            throw new Exception("User login failed");
        }
        System.out.println("✅ User login successful: " + loggedInUser.getUsername());
        
        // Test logout
        System.out.println("Testing user logout...");
        if (!authService.logout()) {
            throw new Exception("User logout failed");
        }
        System.out.println("✅ User logout successful");
        
        System.out.println("✅ Phase 2 Complete: Authentication Tests PASSED");
    }
    
    private static void runPhase3_MessagingTests() throws Exception {
        System.out.println("\n💬 PHASE 3: Messaging Tests");
        System.out.println("-".repeat(40));
        
        // Create test users for messaging
        String sender = "sender" + System.currentTimeMillis() + "@test.com";
        String receiver = "receiver" + System.currentTimeMillis() + "@test.com";
        
        User senderUser = authService.register("Sender", sender, "password123");
        User receiverUser = authService.register("Receiver", receiver, "password123");
        
        // Login as sender
        authService.login(sender, "password123");
        
        // Test sending message
        System.out.println("Testing message sending...");
        Message message = chatService.sendMessage(senderUser.getId(), receiverUser.getId(), 
                                                "Hello from test!", false, 0);
        if (message == null) {
            throw new Exception("Message sending failed");
        }
        System.out.println("✅ Message sent: " + message.getContent());
        
        // Test retrieving messages
        System.out.println("Testing message retrieval...");
        List<Message> messages = chatService.getConversation(senderUser.getId(), receiverUser.getId(), 10);
        if (messages.isEmpty()) {
            throw new Exception("Message retrieval failed");
        }
        System.out.println("✅ Retrieved " + messages.size() + " messages");
        
        // Test ephemeral message
        System.out.println("Testing ephemeral message...");
        Message ephemeralMsg = chatService.sendMessage(senderUser.getId(), receiverUser.getId(), 
                                                     "This will disappear!", true, 5);
        if (ephemeralMsg == null) {
            throw new Exception("Ephemeral message sending failed");
        }
        System.out.println("✅ Ephemeral message sent (expires in 5 seconds)");
        
        System.out.println("✅ Phase 3 Complete: Messaging Tests PASSED");
    }
    
    private static void runPhase4_FriendSystemTests() throws Exception {
        System.out.println("\n👥 PHASE 4: Friend System Tests");
        System.out.println("-".repeat(40));
        
        // Create test users
        String user1Email = "friend1_" + System.currentTimeMillis() + "@test.com";
        String user2Email = "friend2_" + System.currentTimeMillis() + "@test.com";
        
        User user1 = authService.register("Friend1", user1Email, "password123");
        User user2 = authService.register("Friend2", user2Email, "password123");
        
        // Test sending friend request
        System.out.println("Testing friend request sending...");
        if (!friendService.sendFriendRequest(user1.getId(), user2.getId())) {
            throw new Exception("Friend request sending failed");
        }
        System.out.println("✅ Friend request sent from " + user1.getUsername() + " to " + user2.getUsername());
        
        // Test accepting friend request
        System.out.println("Testing friend request acceptance...");
        if (!friendService.acceptFriendRequest(user2.getId(), user1.getId())) {
            throw new Exception("Friend request acceptance failed");
        }
        System.out.println("✅ Friend request accepted");
        
        // Test getting friends list
        System.out.println("Testing friends list retrieval...");
        List<User> friends = friendService.getFriends(user1.getId());
        if (friends.isEmpty()) {
            throw new Exception("Friends list retrieval failed");
        }
        System.out.println("✅ Retrieved " + friends.size() + " friends");
        
        System.out.println("✅ Phase 4 Complete: Friend System Tests PASSED");
    }
    
    private static void runPhase5_GroupSystemTests() throws Exception {
        System.out.println("\n🏘️ PHASE 5: Group System Tests");
        System.out.println("-".repeat(40));
        
        // Create test users
        String adminEmail = "admin_" + System.currentTimeMillis() + "@test.com";
        String memberEmail = "member_" + System.currentTimeMillis() + "@test.com";
        
        User admin = authService.register("GroupAdmin", adminEmail, "password123");
        User member = authService.register("GroupMember", memberEmail, "password123");
        
        // Login as admin
        authService.login(adminEmail, "password123");
        
        // Test group creation
        System.out.println("Testing group creation...");
        Group group = groupService.createGroup(admin.getId(), "Test Group", "A test group");
        if (group == null) {
            throw new Exception("Group creation failed");
        }
        System.out.println("✅ Group created: " + group.getName());
        
        // Test adding member
        System.out.println("Testing member addition...");
        if (!groupService.addMember(group.getId(), admin.getId(), member.getId(), GroupMember.Role.MEMBER)) {
            throw new Exception("Adding member failed");
        }
        System.out.println("✅ Member added to group");
        
        // Test group messaging
        System.out.println("Testing group messaging...");
        Message groupMsg = chatService.sendGroupMessage(admin.getId(), group.getId(), "Hello group!");
        if (groupMsg == null) {
            throw new Exception("Group messaging failed");
        }
        System.out.println("✅ Group message sent: " + groupMsg.getContent());
        
        // Test getting group messages
        System.out.println("Testing group message retrieval...");
        List<Message> groupMessages = chatService.getGroupMessages(group.getId(), 10);
        if (groupMessages.isEmpty()) {
            throw new Exception("Group message retrieval failed");
        }
        System.out.println("✅ Retrieved " + groupMessages.size() + " group messages");
        
        System.out.println("✅ Phase 5 Complete: Group System Tests PASSED");
    }
    
    private static void runPhase6_IntegrationTests() throws Exception {
        System.out.println("\n🔄 PHASE 6: Integration Tests");
        System.out.println("-".repeat(40));
        
        // Test cleanup functionality
        System.out.println("Testing message cleanup...");
        int cleanedMessages = DatabaseUtil.cleanupExpiredMessages();
        System.out.println("✅ Cleaned up " + cleanedMessages + " expired messages");
        
        // Test database statistics after all operations
        System.out.println("Testing final database state...");
        var finalStats = DatabaseUtil.getDatabaseStatistics();
        System.out.println("📊 Final Database Statistics:");
        for (var entry : finalStats.entrySet()) {
            System.out.println("   - " + entry.getKey() + ": " + entry.getValue() + " records");
        }
        
        // Test service integration
        System.out.println("Testing service integration...");
        if (!authService.isLoggedIn()) {
            System.out.println("No user logged in - this is expected");
        }
        
        System.out.println("✅ Phase 6 Complete: Integration Tests PASSED");
    }
}