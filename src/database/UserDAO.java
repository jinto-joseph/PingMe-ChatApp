package database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.User;

/**
 * User Data Access Object for PingMe ChatApp
 * Handles all database operations related to users
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class UserDAO {
    
    private DBConnection dbConnection;
    
    // SQL Queries
    private static final String INSERT_USER = 
        "INSERT INTO users (user_id, username, email, password_hash, first_name, last_name, " +
        "profile_picture_url, bio, is_online, last_seen) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_USER_BY_ID = 
        "SELECT * FROM users WHERE user_id = ?";
    
    private static final String SELECT_USER_BY_USERNAME = 
        "SELECT * FROM users WHERE username = ?";
    
    private static final String SELECT_USER_BY_EMAIL = 
        "SELECT * FROM users WHERE email = ?";
    
    private static final String SELECT_ALL_USERS = 
        "SELECT * FROM users ORDER BY created_at DESC";
    
    private static final String UPDATE_USER = 
        "UPDATE users SET username = ?, email = ?, first_name = ?, last_name = ?, " +
        "profile_picture_url = ?, bio = ?, updated_at = ? WHERE user_id = ?";
    
    private static final String UPDATE_USER_PASSWORD = 
        "UPDATE users SET password_hash = ?, updated_at = ? WHERE user_id = ?";
    
    private static final String UPDATE_USER_ONLINE_STATUS = 
        "UPDATE users SET is_online = ?, last_seen = ?, updated_at = ? WHERE user_id = ?";
    
    private static final String DELETE_USER = 
        "DELETE FROM users WHERE user_id = ?";
    
    private static final String SEARCH_USERS = 
        "SELECT * FROM users WHERE (username ILIKE ? OR first_name ILIKE ? OR last_name ILIKE ? " +
        "OR CONCAT(first_name, ' ', last_name) ILIKE ?) AND user_id != ? ORDER BY username";
    
    private static final String GET_ONLINE_USERS = 
        "SELECT * FROM users WHERE is_online = true ORDER BY username";
    
    private static final String CHECK_USERNAME_EXISTS = 
        "SELECT COUNT(*) FROM users WHERE username = ? AND user_id != ?";
    
    private static final String CHECK_EMAIL_EXISTS = 
        "SELECT COUNT(*) FROM users WHERE email = ? AND user_id != ?";
    
    /**
     * Constructor
     */
    public UserDAO() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    /**
     * Create a new user
     * @param user User object to create
     * @return true if user was created successfully
     */
    public boolean createUser(User user) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(INSERT_USER);
            
            stmt.setObject(1, user.getUserId());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPasswordHash());
            stmt.setString(5, user.getFirstName());
            stmt.setString(6, user.getLastName());
            stmt.setString(7, user.getProfilePictureUrl());
            stmt.setString(8, user.getBio());
            stmt.setBoolean(9, user.isOnline());
            stmt.setTimestamp(10, Timestamp.valueOf(user.getLastSeen()));
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Get user by ID
     * @param userId User ID
     * @return Optional User object
     */
    public Optional<User> getUserById(UUID userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_USER_BY_ID);
            stmt.setObject(1, userId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user by ID: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Get user by username
     * @param username Username
     * @return Optional User object
     */
    public Optional<User> getUserByUsername(String username) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_USER_BY_USERNAME);
            stmt.setString(1, username);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user by username: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Get user by email
     * @param email Email address
     * @return Optional User object
     */
    public Optional<User> getUserByEmail(String email) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_USER_BY_EMAIL);
            stmt.setString(1, email);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user by email: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Get all users
     * @return List of all users
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_ALL_USERS);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all users: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return users;
    }
    
    /**
     * Update user information
     * @param user User object with updated information
     * @return true if user was updated successfully
     */
    public boolean updateUser(User user) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(UPDATE_USER);
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getFirstName());
            stmt.setString(4, user.getLastName());
            stmt.setString(5, user.getProfilePictureUrl());
            stmt.setString(6, user.getBio());
            stmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setObject(8, user.getUserId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Update user password
     * @param userId User ID
     * @param newPasswordHash New password hash
     * @return true if password was updated successfully
     */
    public boolean updateUserPassword(UUID userId, String newPasswordHash) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(UPDATE_USER_PASSWORD);
            
            stmt.setString(1, newPasswordHash);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setObject(3, userId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user password: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Update user online status
     * @param userId User ID
     * @param isOnline Online status
     * @return true if status was updated successfully
     */
    public boolean updateUserOnlineStatus(UUID userId, boolean isOnline) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(UPDATE_USER_ONLINE_STATUS);
            
            LocalDateTime now = LocalDateTime.now();
            stmt.setBoolean(1, isOnline);
            stmt.setTimestamp(2, Timestamp.valueOf(now));
            stmt.setTimestamp(3, Timestamp.valueOf(now));
            stmt.setObject(4, userId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user online status: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Delete user
     * @param userId User ID
     * @return true if user was deleted successfully
     */
    public boolean deleteUser(UUID userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(DELETE_USER);
            stmt.setObject(1, userId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Search users by query string
     * @param query Search query
     * @param excludeUserId User ID to exclude from results (optional)
     * @return List of matching users
     */
    public List<User> searchUsers(String query, UUID excludeUserId) {
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SEARCH_USERS);
            
            String searchPattern = "%" + query + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            stmt.setObject(5, excludeUserId != null ? excludeUserId : UUID.randomUUID());
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching users: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return users;
    }
    
    /**
     * Get all online users
     * @return List of online users
     */
    public List<User> getOnlineUsers() {
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(GET_ONLINE_USERS);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting online users: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return users;
    }
    
    /**
     * Check if username exists
     * @param username Username to check
     * @param excludeUserId User ID to exclude from check (for updates)
     * @return true if username exists
     */
    public boolean usernameExists(String username, UUID excludeUserId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(CHECK_USERNAME_EXISTS);
            stmt.setString(1, username);
            stmt.setObject(2, excludeUserId != null ? excludeUserId : UUID.randomUUID());
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking username exists: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return false;
    }
    
    /**
     * Check if email exists
     * @param email Email to check
     * @param excludeUserId User ID to exclude from check (for updates)
     * @return true if email exists
     */
    public boolean emailExists(String email, UUID excludeUserId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(CHECK_EMAIL_EXISTS);
            stmt.setString(1, email);
            stmt.setObject(2, excludeUserId != null ? excludeUserId : UUID.randomUUID());
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking email exists: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to User object
     * @param rs ResultSet
     * @return User object
     * @throws SQLException if mapping fails
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(UUID.fromString(rs.getString("user_id")));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setProfilePictureUrl(rs.getString("profile_picture_url"));
        user.setBio(rs.getString("bio"));
        user.setOnline(rs.getBoolean("is_online"));
        
        Timestamp lastSeen = rs.getTimestamp("last_seen");
        if (lastSeen != null) {
            user.setLastSeen(lastSeen.toLocalDateTime());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            user.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return user;
    }
}