package test;

import database.DBConnection;
import database.DatabaseUtil;

/**
 * Simple Integration Test for PingMe ChatApp
 * Tests basic functionality without complex scenarios
 */
public class SimpleIntegrationTest {
    
    public static void main(String[] args) {
        System.out.println("=".repeat(50));
        System.out.println("🧪 PingMe ChatApp - Simple Integration Test");
        System.out.println("=".repeat(50));
        
        int passedTests = 0;
        int totalTests = 6;
        
        try {
            // Test 1: Database Connection
            System.out.println("\n1️⃣  Testing Database Connection...");
            DBConnection dbConnection = DBConnection.getInstance();
            if (dbConnection.testConnection()) {
                System.out.println("✅ Database connection successful");
                passedTests++;
            } else {
                System.out.println("❌ Database connection failed");
            }
            
            // Test 2: Database Info
            System.out.println("\n2️⃣  Getting Database Information...");
            try {
                String info = dbConnection.getConnectionInfo();
                System.out.println("✅ Database info retrieved:");
                System.out.println("   " + info.replace("\n", "\n   "));
                passedTests++;
            } catch (Exception e) {
                System.out.println("❌ Failed to get database info: " + e.getMessage());
            }
            
            // Test 3: Schema Validation
            System.out.println("\n3️⃣  Validating Database Schema...");
            if (DatabaseUtil.isDatabaseInitialized()) {
                System.out.println("✅ Database schema is properly initialized");
                passedTests++;
            } else {
                System.out.println("❌ Database schema is incomplete");
                System.out.println("   Please run: psql -h localhost -U pingme_user -d pingme_db -f sql/schema.sql");
            }
            
            // Test 4: Database Statistics
            System.out.println("\n4️⃣  Checking Database Statistics...");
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
            
            // Test 5: Table Names
            System.out.println("\n5️⃣  Getting Table Names...");
            try {
                var tableNames = DatabaseUtil.getAllTableNames();
                System.out.println("✅ Found " + tableNames.size() + " tables:");
                for (String table : tableNames) {
                    System.out.println("   - " + table);
                }
                passedTests++;
            } catch (Exception e) {
                System.out.println("❌ Failed to get table names: " + e.getMessage());
            }
            
            // Test 6: Cleanup Test (won't delete anything if no expired messages)
            System.out.println("\n6️⃣  Testing Message Cleanup...");
            try {
                int cleaned = DatabaseUtil.cleanupExpiredMessages();
                System.out.println("✅ Cleanup completed. Removed " + cleaned + " expired messages");
                passedTests++;
            } catch (Exception e) {
                System.out.println("❌ Cleanup test failed: " + e.getMessage());
            }
            
            // Test Results
            System.out.println("\n" + "=".repeat(50));
            System.out.println("📊 TEST RESULTS");
            System.out.println("=".repeat(50));
            System.out.println("Passed: " + passedTests + "/" + totalTests + " tests");
            
            if (passedTests == totalTests) {
                System.out.println("🎉 ALL TESTS PASSED!");
                System.out.println("✅ Your PingMe backend is ready for integration!");
                
                // Generate full report
                System.out.println("\n📋 Full Database Report:");
                System.out.println(DatabaseUtil.generateDatabaseReport());
                
            } else {
                System.out.println("⚠️  Some tests failed. Please check the setup:");
                System.out.println("1. Ensure PostgreSQL is installed and running");
                System.out.println("2. Create database and user as shown in TEST_SETUP.md");
                System.out.println("3. Run the schema.sql file");
                System.out.println("4. Download PostgreSQL JDBC driver to lib/ folder");
            }
            
        } catch (Exception e) {
            System.err.println("\n❌ CRITICAL ERROR: " + e.getMessage());
            System.err.println("\nPlease check:");
            System.err.println("- PostgreSQL is installed and running");
            System.err.println("- Database credentials are correct");
            System.err.println("- JDBC driver is in the lib/ folder");
            e.printStackTrace();
        }
        
        System.out.println("\n" + "=".repeat(50));
    }
}