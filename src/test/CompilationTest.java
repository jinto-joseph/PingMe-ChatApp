package test;

import service.AuthService;
import service.ChatService;
import service.FriendService;
import service.GroupService;

/**
 * Compilation Test for PingMe ChatApp
 * Tests that all classes compile correctly without database
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class CompilationTest {
    
    public static void main(String[] args) {
        System.out.println("🧪 PingMe Backend Compilation Test");
        System.out.println("=" + "=".repeat(40));
        
        try {
            testServiceInstantiation();
            testClassStructure();
            
            System.out.println("\n🎉 Compilation test completed successfully!");
            System.out.println("✅ All backend classes compile correctly");
            System.out.println("✅ All services can be instantiated");
            System.out.println("✅ Backend is ready for database setup and testing");
            
        } catch (Exception e) {
            System.err.println("❌ Compilation test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void testServiceInstantiation() {
        System.out.println("1️⃣ Testing Service Instantiation...");
        
        try {
            // Test that all services can be instantiated
            AuthService authService = new AuthService();
            System.out.println("   ✅ AuthService instantiated successfully");
            
            ChatService chatService = new ChatService();
            System.out.println("   ✅ ChatService instantiated successfully");
            
            FriendService friendService = new FriendService();
            System.out.println("   ✅ FriendService instantiated successfully");
            
            GroupService groupService = new GroupService();
            System.out.println("   ✅ GroupService instantiated successfully");
            
        } catch (Exception e) {
            System.out.println("   ❌ Service instantiation failed: " + e.getMessage());
            throw new RuntimeException("Service instantiation test failed", e);
        }
    }
    
    private static void testClassStructure() {
        System.out.println("\n2️⃣ Testing Class Structure...");
        
        try {
            // Test model classes
            System.out.println("   📦 Testing model classes...");
            Class.forName("model.User");
            System.out.println("      ✅ User class found");
            
            Class.forName("model.Message");
            System.out.println("      ✅ Message class found");
            
            Class.forName("model.Group");
            System.out.println("      ✅ Group class found");
            
            Class.forName("model.GroupMember");
            System.out.println("      ✅ GroupMember class found");
            
            Class.forName("model.Friend");
            System.out.println("      ✅ Friend class found");
            
            // Test DAO classes
            System.out.println("   📊 Testing DAO classes...");
            Class.forName("database.DBConnection");
            System.out.println("      ✅ DBConnection class found");
            
            Class.forName("database.UserDAO");
            System.out.println("      ✅ UserDAO class found");
            
            Class.forName("database.MessageDAO");
            System.out.println("      ✅ MessageDAO class found");
            
            Class.forName("database.GroupDAO");
            System.out.println("      ✅ GroupDAO class found");
            
            Class.forName("database.FriendDAO");
            System.out.println("      ✅ FriendDAO class found");
            
            Class.forName("database.DatabaseUtil");
            System.out.println("      ✅ DatabaseUtil class found");
            
            // Test service classes
            System.out.println("   ⚙️ Testing service classes...");
            Class.forName("service.AuthService");
            System.out.println("      ✅ AuthService class found");
            
            Class.forName("service.ChatService");
            System.out.println("      ✅ ChatService class found");
            
            Class.forName("service.FriendService");
            System.out.println("      ✅ FriendService class found");
            
            Class.forName("service.GroupService");
            System.out.println("      ✅ GroupService class found");
            
            // Test main class
            System.out.println("   🚀 Testing main class...");
            Class.forName("main.Main");
            System.out.println("      ✅ Main class found");
            
        } catch (ClassNotFoundException e) {
            System.out.println("   ❌ Missing class: " + e.getMessage());
            throw new RuntimeException("Class structure test failed", e);
        }
    }
}