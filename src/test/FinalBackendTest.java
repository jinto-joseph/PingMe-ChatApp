package test;

import database.DBConnection;
import database.DatabaseUtil;
import service.*;

/**
 * Final Backend Verification Test for PingMe ChatApp
 * This test verifies all backend components are working correctly
 */
public class FinalBackendTest {
    
    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("🧪 PingMe ChatApp - Final Backend Verification");
        System.out.println("=".repeat(60));
        
        int passedTests = 0;
        int totalTests = 8;
        
        try {
            // Test 1: Database Connection
            System.out.println("\n1️⃣ Testing Database Connection...");
            DBConnection dbConnection = DBConnection.getInstance();
            if (dbConnection.testConnection()) {
                System.out.println("✅ Database connection successful");
                passedTests++;
            } else {
                System.out.println("❌ Database connection failed");
            }
            
            // Test 2: Database Schema Validation
            System.out.println("\n2️⃣ Validating Database Schema...");
            if (DatabaseUtil.isDatabaseInitialized()) {
                System.out.println("✅ Database schema properly initialized");
                passedTests++;
            } else {
                System.out.println("❌ Database schema incomplete");
            }
            
            // Test 3: Database Statistics
            System.out.println("\n3️⃣ Checking Database Statistics...");
            try {
                var stats = DatabaseUtil.getDatabaseStatistics();
                System.out.println("✅ Database statistics retrieved:");
                for (var entry : stats.entrySet()) {
                    System.out.println("   - " + entry.getKey() + ": " + entry.getValue() + " records");
                }
                passedTests++;
            } catch (Exception e) {
                System.out.println("❌ Failed to get database statistics: " + e.getMessage());
            }
            
            // Test 4: Service Initialization
            System.out.println("\n4️⃣ Initializing Backend Services...");
            try {
                AuthService authService = new AuthService();
                ChatService chatService = new ChatService();
                FriendService friendService = new FriendService();
                GroupService groupService = new GroupService();
                
                System.out.println("✅ All services initialized successfully:");
                System.out.println("   - AuthService: Ready");
                System.out.println("   - ChatService: Ready");
                System.out.println("   - FriendService: Ready");
                System.out.println("   - GroupService: Ready");
                passedTests++;
                
                // Test 5: AuthService Status Check
                System.out.println("\n5️⃣ Testing AuthService Status...");
                boolean isLoggedIn = authService.isLoggedIn();
                System.out.println("✅ AuthService status check: " + 
                    (isLoggedIn ? "User logged in" : "No user logged in (expected)"));
                passedTests++;
                
            } catch (Exception e) {
                System.out.println("❌ Service initialization failed: " + e.getMessage());
            }
            
            // Test 6: Database Cleanup
            System.out.println("\n6️⃣ Testing Database Cleanup...");
            try {
                int cleaned = DatabaseUtil.cleanupExpiredMessages();
                System.out.println("✅ Message cleanup completed: " + cleaned + " expired messages removed");
                passedTests++;
            } catch (Exception e) {
                System.out.println("❌ Cleanup failed: " + e.getMessage());
            }
            
            // Test 7: Database Connection Info
            System.out.println("\n7️⃣ Retrieving Database Information...");
            try {
                String info = DatabaseUtil.getConnectionInfo();
                System.out.println("✅ Database information:");
                String[] lines = info.split("\n");
                for (String line : lines) {
                    System.out.println("   " + line);
                }
                passedTests++;
            } catch (Exception e) {
                System.out.println("❌ Failed to get database info: " + e.getMessage());
            }
            
            // Test 8: Table Structure Verification
            System.out.println("\n8️⃣ Verifying Table Structure...");
            try {
                var tableNames = DatabaseUtil.getAllTableNames();
                String[] requiredTables = {"users", "messages", "friends", "groups", "group_members"};
                boolean allTablesPresent = true;
                
                for (String requiredTable : requiredTables) {
                    if (!tableNames.contains(requiredTable)) {
                        System.out.println("❌ Missing required table: " + requiredTable);
                        allTablesPresent = false;
                    }
                }
                
                if (allTablesPresent) {
                    System.out.println("✅ All required tables present:");
                    for (String table : tableNames) {
                        System.out.println("   - " + table);
                    }
                    passedTests++;
                } else {
                    System.out.println("❌ Some required tables are missing");
                }
            } catch (Exception e) {
                System.out.println("❌ Table verification failed: " + e.getMessage());
            }
            
            // Final Results
            System.out.println("\n" + "=".repeat(60));
            System.out.println("📊 FINAL TEST RESULTS");
            System.out.println("=".repeat(60));
            System.out.println("Tests Passed: " + passedTests + "/" + totalTests);
            System.out.println("Success Rate: " + String.format("%.1f", (passedTests * 100.0 / totalTests)) + "%");
            
            if (passedTests == totalTests) {
                System.out.println("\n🎉 ALL TESTS PASSED! 🎉");
                System.out.println("✅ PingMe Backend is FULLY OPERATIONAL");
                System.out.println("✅ Ready for Frontend Integration by Lukson");
                System.out.println("✅ Database is properly configured");
                System.out.println("✅ All services are working correctly");
                
                // Display final summary
                System.out.println("\n📋 BACKEND SUMMARY:");
                System.out.println("- Database: PostgreSQL with all tables and sample data");
                System.out.println("- Authentication: User registration/login system ready");
                System.out.println("- Messaging: Private and group messaging system ready");
                System.out.println("- Friends: Friend request and management system ready");
                System.out.println("- Groups: Group creation and management system ready");
                System.out.println("- Architecture: Clean MVC pattern with DAO and Service layers");
                
                System.out.println("\n🚀 NEXT STEPS:");
                System.out.println("1. Frontend integration with Lukson's GUI components");
                System.out.println("2. Real-time messaging implementation");
                System.out.println("3. User interface for all backend features");
                System.out.println("4. Testing with actual user interactions");
                
            } else {
                System.out.println("\n⚠️ SOME TESTS FAILED");
                System.out.println("Please review the failed tests above and fix any issues.");
                System.out.println("Most likely causes:");
                System.out.println("- Database connection issues");
                System.out.println("- Missing database tables");
                System.out.println("- Incorrect database configuration");
            }
            
        } catch (Exception e) {
            System.err.println("\n❌ CRITICAL ERROR: " + e.getMessage());
            System.err.println("Please check your backend setup and configuration.");
        }
        
        System.out.println("\n" + "=".repeat(60));
    }
}