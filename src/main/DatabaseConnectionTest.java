package main;

import database.DBConnection;
import database.DatabaseUtil;

/**
 * Simple test to verify database connection and basic functionality
 */
public class DatabaseConnectionTest {
    
    public static void main(String[] args) {
        System.out.println("=== PingMe Database Connection Test ===");
        
        try {
            // Test 1: Database Connection
            System.out.println("\n1. Testing Database Connection...");
            DBConnection dbConnection = DBConnection.getInstance();
            
            if (dbConnection.testConnection()) {
                System.out.println("✅ Database connection successful!");
                System.out.println(dbConnection.getConnectionInfo());
            } else {
                System.out.println("❌ Database connection failed!");
                return;
            }
            
            // Test 2: Schema Validation
            System.out.println("\n2. Testing Database Schema...");
            if (DatabaseUtil.isDatabaseInitialized()) {
                System.out.println("✅ Database schema is properly initialized!");
            } else {
                System.out.println("❌ Database schema is incomplete!");
                return;
            }
            
            // Test 3: Database Statistics
            System.out.println("\n3. Database Statistics:");
            var stats = DatabaseUtil.getDatabaseStatistics();
            for (var entry : stats.entrySet()) {
                System.out.println("   - " + entry.getKey() + ": " + entry.getValue() + " records");
            }
            
            // Test 4: Generate Report
            System.out.println("\n4. Full Database Report:");
            System.out.println(DatabaseUtil.generateDatabaseReport());
            
            System.out.println("\n🎉 All tests passed! Database is ready for PingMe!");
            
        } catch (Exception e) {
            System.err.println("\n❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}