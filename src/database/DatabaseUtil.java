package database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Database Utility Class for PingMe ChatApp
 * Provides common database operations, utilities, and helper methods
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class DatabaseUtil {
    
    private static final String COUNT_QUERY_PREFIX = "SELECT COUNT(*) FROM ";
    private static final String EXISTS_QUERY_TEMPLATE = "SELECT 1 FROM %s WHERE %s LIMIT 1";
    
    /**
     * Execute a count query and return the result
     * 
     * @param tableName The table to count records from
     * @param whereClause Optional WHERE clause (can be null or empty)
     * @return The count of records
     * @throws SQLException If database error occurs
     */
    public static long getRecordCount(String tableName, String whereClause) throws SQLException {
        StringBuilder query = new StringBuilder(COUNT_QUERY_PREFIX).append(tableName);
        
        if (whereClause != null && !whereClause.trim().isEmpty()) {
            query.append(" WHERE ").append(whereClause);
        }
        
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString());
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        }
    }
    
    /**
     * Check if a record exists in a table
     * 
     * @param tableName The table name
     * @param whereClause The WHERE condition
     * @return true if record exists, false otherwise
     * @throws SQLException If database error occurs
     */
    public static boolean recordExists(String tableName, String whereClause) throws SQLException {
        String query = String.format(EXISTS_QUERY_TEMPLATE, tableName, whereClause);
        
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            return rs.next();
        }
    }
    
    /**
     * Get database statistics for all main tables
     * 
     * @return Map containing table names and their record counts
     * @throws SQLException If database error occurs
     */
    public static Map<String, Long> getDatabaseStatistics() throws SQLException {
        Map<String, Long> stats = new HashMap<>();
        String[] tables = {"users", "messages", "friends", "groups", "group_members"};
        
        for (String table : tables) {
            try {
                long count = getRecordCount(table, null);
                stats.put(table, count);
            } catch (SQLException e) {
                System.err.println("Warning: Could not get count for table " + table + ": " + e.getMessage());
                stats.put(table, -1L); // Indicate error
            }
        }
        
        return stats;
    }
    
    /**
     * Execute a generic SELECT query and return column values as list of maps
     * 
     * @param query The SELECT query to execute
     * @param parameters Parameters for the prepared statement
     * @return List of maps where each map represents a row with column names as keys
     * @throws SQLException If database error occurs
     */
    public static List<Map<String, Object>> executeSelectQuery(String query, Object... parameters) 
            throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            // Set parameters
            for (int i = 0; i < parameters.length; i++) {
                stmt.setObject(i + 1, parameters[i]);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = rs.getObject(i);
                        row.put(columnName, value);
                    }
                    results.add(row);
                }
            }
        }
        
        return results;
    }
    
    /**
     * Execute a generic UPDATE, INSERT, or DELETE query
     * 
     * @param query The query to execute
     * @param parameters Parameters for the prepared statement
     * @return Number of affected rows
     * @throws SQLException If database error occurs
     */
    public static int executeUpdateQuery(String query, Object... parameters) throws SQLException {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            // Set parameters
            for (int i = 0; i < parameters.length; i++) {
                stmt.setObject(i + 1, parameters[i]);
            }
            
            return stmt.executeUpdate();
        }
    }
    
    /**
     * Execute multiple queries in a transaction
     * 
     * @param queries List of SQL queries to execute
     * @param parameters List of parameter arrays for each query
     * @return Array of affected row counts for each query
     * @throws SQLException If database error occurs
     */
    public static int[] executeTransaction(List<String> queries, List<Object[]> parameters) 
            throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);
            
            int[] results = new int[queries.size()];
            
            for (int i = 0; i < queries.size(); i++) {
                try (PreparedStatement stmt = conn.prepareStatement(queries.get(i))) {
                    
                    if (parameters != null && i < parameters.size() && parameters.get(i) != null) {
                        Object[] params = parameters.get(i);
                        for (int j = 0; j < params.length; j++) {
                            stmt.setObject(j + 1, params[j]);
                        }
                    }
                    
                    results[i] = stmt.executeUpdate();
                }
            }
            
            conn.commit();
            return results;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error during rollback: " + rollbackEx.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println("Error resetting auto-commit: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Clean up expired messages from the database
     * This method should be called periodically by a scheduled task
     * 
     * @return Number of messages deleted
     * @throws SQLException If database error occurs
     */
    public static int cleanupExpiredMessages() throws SQLException {
        String query = "DELETE FROM messages WHERE expires_at IS NOT NULL AND expires_at < ?";
        return executeUpdateQuery(query, Timestamp.valueOf(LocalDateTime.now()));
    }
    
    /**
     * Get database connection information
     * 
     * @return Connection info string
     * @throws SQLException If database error occurs
     */
    public static String getConnectionInfo() throws SQLException {
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            return String.format(
                "Database: %s %s\nURL: %s\nDriver: %s %s",
                metaData.getDatabaseProductName(),
                metaData.getDatabaseProductVersion(),
                metaData.getURL(),
                metaData.getDriverName(),
                metaData.getDriverVersion()
            );
        }
    }
    
    /**
     * Check if the database schema is properly initialized
     * 
     * @return true if all required tables exist, false otherwise
     */
    public static boolean isDatabaseInitialized() {
        String[] requiredTables = {"users", "messages", "friends", "groups", "group_members"};
        
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            for (String tableName : requiredTables) {
                try (ResultSet rs = metaData.getTables(null, null, tableName, new String[]{"TABLE"})) {
                    if (!rs.next()) {
                        System.err.println("Required table missing: " + tableName);
                        return false;
                    }
                }
            }
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error checking database schema: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get a list of all table names in the database
     * 
     * @return List of table names
     * @throws SQLException If database error occurs
     */
    public static List<String> getAllTableNames() throws SQLException {
        List<String> tableNames = new ArrayList<>();
        
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            try (ResultSet rs = metaData.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    String tableName = rs.getString("TABLE_NAME");
                    tableNames.add(tableName);
                }
            }
        }
        
        return tableNames;
    }
    
    /**
     * Validate that a string is safe for SQL (basic SQL injection prevention)
     * 
     * @param input The input string to validate
     * @return true if input appears safe, false otherwise
     */
    public static boolean isSqlSafe(String input) {
        if (input == null) {
            return true;
        }
        
        // Basic check for common SQL injection patterns
        String lowerInput = input.toLowerCase();
        String[] dangerousPatterns = {
            "drop table", "delete from", "insert into", "update ", "create table",
            "alter table", "truncate", "--", "/*", "*/", ";", "union select",
            "exec ", "execute", "sp_", "xp_"
        };
        
        for (String pattern : dangerousPatterns) {
            if (lowerInput.contains(pattern)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Close a ResultSet safely
     * 
     * @param rs The ResultSet to close
     */
    public static void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing ResultSet: " + e.getMessage());
            }
        }
    }
    
    /**
     * Close a Statement safely
     * 
     * @param stmt The Statement to close
     */
    public static void closeStatement(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing Statement: " + e.getMessage());
            }
        }
    }
    
    /**
     * Close a Connection safely
     * 
     * @param conn The Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing Connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Format a timestamp for display
     * 
     * @param timestamp The timestamp to format
     * @return Formatted string representation
     */
    public static String formatTimestamp(Timestamp timestamp) {
        if (timestamp == null) {
            return "N/A";
        }
        
        return timestamp.toLocalDateTime().toString().replace("T", " ");
    }
    
    /**
     * Generate a summary report of the database status
     * 
     * @return Formatted database status report
     */
    public static String generateDatabaseReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== PingMe Database Status Report ===\n");
        report.append("Generated at: ").append(LocalDateTime.now()).append("\n\n");
        
        try {
            // Connection info
            report.append("Connection Info:\n");
            report.append(getConnectionInfo()).append("\n\n");
            
            // Schema validation
            report.append("Schema Status: ");
            if (isDatabaseInitialized()) {
                report.append("✅ All required tables present\n\n");
            } else {
                report.append("❌ Schema incomplete\n\n");
            }
            
            // Table statistics
            report.append("Table Statistics:\n");
            Map<String, Long> stats = getDatabaseStatistics();
            for (Map.Entry<String, Long> entry : stats.entrySet()) {
                report.append(String.format("- %s: %d records\n", 
                    entry.getKey(), entry.getValue()));
            }
            
        } catch (Exception e) {
            report.append("❌ Error generating report: ").append(e.getMessage()).append("\n");
        }
        
        return report.toString();
    }
}