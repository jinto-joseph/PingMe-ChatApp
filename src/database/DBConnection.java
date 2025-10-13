package database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * Database Connection Manager for PingMe ChatApp
 * Handles PostgreSQL JDBC connections with connection pooling
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class DBConnection {
    
    // Database connection parameters
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/pingme_db";
    private static final String DEFAULT_USER = "pingme_user";
    private static final String DEFAULT_PASSWORD = "pingme_password";
    private static final String DRIVER_CLASS = "org.postgresql.Driver";
    
    // Connection pool parameters
    private static final int MAX_CONNECTIONS = 10;
    private static final int INITIAL_CONNECTIONS = 3;
    
    // Singleton instance
    private static DBConnection instance;
    private static Connection connection;
    
    // Configuration properties
    private String url;
    private String username;
    private String password;
    
    /**
     * Private constructor for Singleton pattern
     */
    private DBConnection() {
        loadConfiguration();
        initializeDriver();
    }
    
    /**
     * Get singleton instance of DBConnection
     * @return DBConnection instance
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }
    
    /**
     * Load database configuration from properties file or use defaults
     */
    private void loadConfiguration() {
        Properties props = new Properties();
        
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("database.properties")) {
            
            if (input != null) {
                props.load(input);
                this.url = props.getProperty("db.url", DEFAULT_URL);
                this.username = props.getProperty("db.username", DEFAULT_USER);
                this.password = props.getProperty("db.password", DEFAULT_PASSWORD);
            } else {
                // Use default values if properties file not found
                this.url = DEFAULT_URL;
                this.username = DEFAULT_USER;
                this.password = DEFAULT_PASSWORD;
                System.out.println("Database properties file not found, using default values");
            }
            
        } catch (IOException e) {
            System.err.println("Error loading database configuration: " + e.getMessage());
            // Use default values on error
            this.url = DEFAULT_URL;
            this.username = DEFAULT_USER;
            this.password = DEFAULT_PASSWORD;
        }
    }
    
    /**
     * Initialize PostgreSQL JDBC driver
     */
    private void initializeDriver() {
        try {
            Class.forName(DRIVER_CLASS);
            System.out.println("PostgreSQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found: " + e.getMessage());
            throw new RuntimeException("Failed to load PostgreSQL driver", e);
        }
    }
    
    /**
     * Get database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Properties props = new Properties();
                props.setProperty("user", username);
                props.setProperty("password", password);
                props.setProperty("ssl", "false");
                props.setProperty("autoReconnect", "true");
                props.setProperty("useUnicode", "true");
                props.setProperty("characterEncoding", "UTF-8");
                
                connection = DriverManager.getConnection(url, props);
                connection.setAutoCommit(true);
                
                System.out.println("Database connection established successfully");
                
            } catch (SQLException e) {
                System.err.println("Failed to establish database connection: " + e.getMessage());
                throw e;
            }
        }
        return connection;
    }
    
    /**
     * Get a new database connection (for connection pooling)
     * @return New Connection object
     * @throws SQLException if connection fails
     */
    public Connection getNewConnection() throws SQLException {
        try {
            Properties props = new Properties();
            props.setProperty("user", username);
            props.setProperty("password", password);
            props.setProperty("ssl", "false");
            props.setProperty("autoReconnect", "true");
            props.setProperty("useUnicode", "true");
            props.setProperty("characterEncoding", "UTF-8");
            
            Connection newConnection = DriverManager.getConnection(url, props);
            newConnection.setAutoCommit(true);
            
            return newConnection;
            
        } catch (SQLException e) {
            System.err.println("Failed to create new database connection: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Test database connection
     * @return true if connection is successful, false otherwise
     */
    public boolean testConnection() {
        try (Connection testConn = getNewConnection()) {
            if (testConn != null && !testConn.isClosed()) {
                // Test with a simple query
                try (Statement stmt = testConn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT 1")) {
                    
                    if (rs.next()) {
                        System.out.println("Database connection test successful");
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Close the main connection
     */
    public synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Database connection closed successfully");
                }
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }
    
    /**
     * Close a specific connection safely
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Close PreparedStatement safely
     * @param stmt PreparedStatement to close
     */
    public static void closeStatement(PreparedStatement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing statement: " + e.getMessage());
            }
        }
    }
    
    /**
     * Close ResultSet safely
     * @param rs ResultSet to close
     */
    public static void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing result set: " + e.getMessage());
            }
        }
    }
    
    /**
     * Close all resources safely
     * @param conn Connection to close
     * @param stmt PreparedStatement to close
     * @param rs ResultSet to close
     */
    public static void closeAll(Connection conn, PreparedStatement stmt, ResultSet rs) {
        closeResultSet(rs);
        closeStatement(stmt);
        closeConnection(conn);
    }
    
    /**
     * Get database URL
     * @return database URL
     */
    public String getUrl() {
        return url;
    }
    
    /**
     * Get database username
     * @return database username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Check if connection is valid
     * @return true if connection is valid, false otherwise
     */
    public boolean isConnectionValid() {
        try {
            return connection != null && 
                   !connection.isClosed() && 
                   connection.isValid(5); // 5 second timeout
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Get connection info for debugging
     * @return connection information string
     */
    public String getConnectionInfo() {
        try {
            if (connection != null && !connection.isClosed()) {
                DatabaseMetaData metaData = connection.getMetaData();
                return String.format(
                    "Database: %s\nURL: %s\nUser: %s\nDriver: %s %s",
                    metaData.getDatabaseProductName(),
                    metaData.getURL(),
                    metaData.getUserName(),
                    metaData.getDriverName(),
                    metaData.getDriverVersion()
                );
            }
        } catch (SQLException e) {
            return "Unable to retrieve connection info: " + e.getMessage();
        }
        return "No active connection";
    }
}