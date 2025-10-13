package test;

import database.DBConnection;
import database.DatabaseUtil;

/**
 * Simple Backend Test for PingMe ChatApp
 * Basic connectivity and schema validation tests
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class SimpleTest {
    
    public static void main(String[] args) {
        System.out.println("🧪 PingMe Backend Simple Test");
        System.out.println("=" + "=".repeat(40));
        
        try {
            testDatabaseConnection();
            testDatabaseSchema();
            testDatabaseStatistics();
            
            System.out.println("\n🎉 Basic tests completed successfully!");
            System.out.println("Backend is ready for frontend integration.");
            
        } catch (Exception e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void testDatabaseConnection() {
        System.out.println("1️⃣ Testing Database Connection...");
        
        try {
            DBConnection dbConnection = DBConnection.getInstance();
            boolean connected = dbConnection.testConnection();
            
            if (connected) {
                System.out.println("   ✅ Database connection successful");
                System.out.println("   📊 " + dbConnection.getConnectionInfo());
            } else {
                System.out.println("   ❌ Database connection failed");
                throw new RuntimeException("Database connection test failed");
            }
        } catch (Exception e) {
            System.out.println("   ❌ Connection error: " + e.getMessage());
            throw new RuntimeException("Database connection failed", e);
        }
    }
    
    private static void testDatabaseSchema() {
        System.out.println("\n2️⃣ Testing Database Schema...");
        
        try {
            boolean schemaValid = DatabaseUtil.isDatabaseInitialized();
            
            if (schemaValid) {
                System.out.println("   ✅ All required tables are present");
                
                // List all tables
                java.util.List<String> tables = DatabaseUtil.getAllTableNames();
                System.out.println("   📋 Found " + tables.size() + " tables:");
                for (String table : tables) {
                    System.out.println("      - " + table);
                }
            } else {
                System.out.println("   ❌ Database schema is incomplete");
                throw new RuntimeException("Database schema validation failed");
            }
        } catch (Exception e) {
            System.out.println("   ❌ Schema error: " + e.getMessage());
            throw new RuntimeException("Database schema test failed", e);
        }
    }
    
    private static void testDatabaseStatistics() {
        System.out.println("\n3️⃣ Testing Database Statistics...");
        
        try {
            java.util.Map<String, Long> stats = DatabaseUtil.getDatabaseStatistics();
            
            if (stats != null && !stats.isEmpty()) {
                System.out.println("   ✅ Database statistics retrieved");
                System.out.println("   📈 Table record counts:");
                
                for (java.util.Map.Entry<String, Long> entry : stats.entrySet()) {
                    System.out.println("      - " + entry.getKey() + ": " + entry.getValue() + " records");
                }
            } else {
                System.out.println("   ⚠️ No statistics available");
            }
        } catch (Exception e) {
            System.out.println("   ❌ Statistics error: " + e.getMessage());
            // Don't throw here as this is not critical
        }
    }
}