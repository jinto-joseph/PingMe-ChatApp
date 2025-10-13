package database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.Friend;

/**
 * Friend Data Access Object for PingMe ChatApp
 * Handles all database operations related to friendships
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class FriendDAO {
    
    private DBConnection dbConnection;
    
    // SQL Queries
    private static final String INSERT_FRIEND_REQUEST = 
        "INSERT INTO friends (friend_id, requester_id, addressee_id, status) VALUES (?, ?, ?, ?)";
    
    private static final String SELECT_FRIEND_BY_ID = 
        "SELECT f.*, " +
        "u1.username as requester_username, u1.first_name || ' ' || u1.last_name as requester_full_name, " +
        "u1.profile_picture_url as requester_profile_picture, u1.is_online as requester_online, " +
        "u2.username as addressee_username, u2.first_name || ' ' || u2.last_name as addressee_full_name, " +
        "u2.profile_picture_url as addressee_profile_picture, u2.is_online as addressee_online " +
        "FROM friends f " +
        "JOIN users u1 ON f.requester_id = u1.user_id " +
        "JOIN users u2 ON f.addressee_id = u2.user_id " +
        "WHERE f.friend_id = ?";
    
    private static final String SELECT_FRIENDSHIP_BETWEEN_USERS = 
        "SELECT f.*, " +
        "u1.username as requester_username, u1.first_name || ' ' || u1.last_name as requester_full_name, " +
        "u1.profile_picture_url as requester_profile_picture, u1.is_online as requester_online, " +
        "u2.username as addressee_username, u2.first_name || ' ' || u2.last_name as addressee_full_name, " +
        "u2.profile_picture_url as addressee_profile_picture, u2.is_online as addressee_online " +
        "FROM friends f " +
        "JOIN users u1 ON f.requester_id = u1.user_id " +
        "JOIN users u2 ON f.addressee_id = u2.user_id " +
        "WHERE ((f.requester_id = ? AND f.addressee_id = ?) OR (f.requester_id = ? AND f.addressee_id = ?))";
    
    private static final String SELECT_USER_FRIENDS = 
        "SELECT f.*, " +
        "u1.username as requester_username, u1.first_name || ' ' || u1.last_name as requester_full_name, " +
        "u1.profile_picture_url as requester_profile_picture, u1.is_online as requester_online, " +
        "u2.username as addressee_username, u2.first_name || ' ' || u2.last_name as addressee_full_name, " +
        "u2.profile_picture_url as addressee_profile_picture, u2.is_online as addressee_online " +
        "FROM friends f " +
        "JOIN users u1 ON f.requester_id = u1.user_id " +
        "JOIN users u2 ON f.addressee_id = u2.user_id " +
        "WHERE (f.requester_id = ? OR f.addressee_id = ?) AND f.status = 'accepted' " +
        "ORDER BY u1.username, u2.username";
    
    private static final String SELECT_PENDING_FRIEND_REQUESTS = 
        "SELECT f.*, " +
        "u1.username as requester_username, u1.first_name || ' ' || u1.last_name as requester_full_name, " +
        "u1.profile_picture_url as requester_profile_picture, u1.is_online as requester_online, " +
        "u2.username as addressee_username, u2.first_name || ' ' || u2.last_name as addressee_full_name, " +
        "u2.profile_picture_url as addressee_profile_picture, u2.is_online as addressee_online " +
        "FROM friends f " +
        "JOIN users u1 ON f.requester_id = u1.user_id " +
        "JOIN users u2 ON f.addressee_id = u2.user_id " +
        "WHERE f.addressee_id = ? AND f.status = 'pending' " +
        "ORDER BY f.requested_at DESC";
    
    private static final String SELECT_SENT_FRIEND_REQUESTS = 
        "SELECT f.*, " +
        "u1.username as requester_username, u1.first_name || ' ' || u1.last_name as requester_full_name, " +
        "u1.profile_picture_url as requester_profile_picture, u1.is_online as requester_online, " +
        "u2.username as addressee_username, u2.first_name || ' ' || u2.last_name as addressee_full_name, " +
        "u2.profile_picture_url as addressee_profile_picture, u2.is_online as addressee_online " +
        "FROM friends f " +
        "JOIN users u1 ON f.requester_id = u1.user_id " +
        "JOIN users u2 ON f.addressee_id = u2.user_id " +
        "WHERE f.requester_id = ? AND f.status = 'pending' " +
        "ORDER BY f.requested_at DESC";
    
    private static final String UPDATE_FRIEND_STATUS = 
        "UPDATE friends SET status = ?, responded_at = ? WHERE friend_id = ?";
    
    private static final String DELETE_FRIENDSHIP = 
        "DELETE FROM friends WHERE friend_id = ?";
    
    private static final String GET_FRIENDS_COUNT = 
        "SELECT COUNT(*) FROM friends WHERE (requester_id = ? OR addressee_id = ?) AND status = 'accepted'";
    
    private static final String GET_PENDING_REQUESTS_COUNT = 
        "SELECT COUNT(*) FROM friends WHERE addressee_id = ? AND status = 'pending'";
    
    private static final String CHECK_FRIENDSHIP_EXISTS = 
        "SELECT COUNT(*) FROM friends WHERE ((requester_id = ? AND addressee_id = ?) OR (requester_id = ? AND addressee_id = ?))";
    
    private static final String SEARCH_FRIENDS = 
        "SELECT f.*, " +
        "u1.username as requester_username, u1.first_name || ' ' || u1.last_name as requester_full_name, " +
        "u1.profile_picture_url as requester_profile_picture, u1.is_online as requester_online, " +
        "u2.username as addressee_username, u2.first_name || ' ' || u2.last_name as addressee_full_name, " +
        "u2.profile_picture_url as addressee_profile_picture, u2.is_online as addressee_online " +
        "FROM friends f " +
        "JOIN users u1 ON f.requester_id = u1.user_id " +
        "JOIN users u2 ON f.addressee_id = u2.user_id " +
        "WHERE (f.requester_id = ? OR f.addressee_id = ?) AND f.status = 'accepted' " +
        "AND ((u1.username ILIKE ? OR u1.first_name ILIKE ? OR u1.last_name ILIKE ?) OR " +
        "(u2.username ILIKE ? OR u2.first_name ILIKE ? OR u2.last_name ILIKE ?)) " +
        "ORDER BY u1.username, u2.username LIMIT ?";
    
    /**
     * Constructor
     */
    public FriendDAO() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    /**
     * Send a friend request
     * @param requesterId ID of the user sending the request
     * @param addresseeId ID of the user receiving the request
     * @return true if friend request was sent successfully
     */
    public boolean sendFriendRequest(UUID requesterId, UUID addresseeId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            // Check if friendship already exists
            if (friendshipExists(requesterId, addresseeId)) {
                System.out.println("Friendship already exists between users");
                return false;
            }
            
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(INSERT_FRIEND_REQUEST);
            
            UUID friendId = UUID.randomUUID();
            stmt.setObject(1, friendId);
            stmt.setObject(2, requesterId);
            stmt.setObject(3, addresseeId);
            stmt.setString(4, Friend.FriendshipStatus.PENDING.name());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error sending friend request: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Get friend relationship by ID
     * @param friendId Friend relationship ID
     * @return Optional Friend object
     */
    public Optional<Friend> getFriendById(UUID friendId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_FRIEND_BY_ID);
            stmt.setObject(1, friendId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToFriend(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting friend by ID: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Get friendship between two users
     * @param user1Id First user ID
     * @param user2Id Second user ID
     * @return Optional Friend object
     */
    public Optional<Friend> getFriendshipBetweenUsers(UUID user1Id, UUID user2Id) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_FRIENDSHIP_BETWEEN_USERS);
            stmt.setObject(1, user1Id);
            stmt.setObject(2, user2Id);
            stmt.setObject(3, user2Id);
            stmt.setObject(4, user1Id);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToFriend(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting friendship between users: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Get all friends for a user
     * @param userId User ID
     * @return List of Friend objects with status 'accepted'
     */
    public List<Friend> getUserFriends(UUID userId) {
        List<Friend> friends = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_USER_FRIENDS);
            stmt.setObject(1, userId);
            stmt.setObject(2, userId);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                friends.add(mapResultSetToFriend(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user friends: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return friends;
    }
    
    /**
     * Get pending friend requests for a user (received)
     * @param userId User ID
     * @return List of pending Friend requests
     */
    public List<Friend> getPendingFriendRequests(UUID userId) {
        List<Friend> requests = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_PENDING_FRIEND_REQUESTS);
            stmt.setObject(1, userId);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                requests.add(mapResultSetToFriend(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting pending friend requests: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return requests;
    }
    
    /**
     * Get sent friend requests for a user
     * @param userId User ID
     * @return List of sent Friend requests
     */
    public List<Friend> getSentFriendRequests(UUID userId) {
        List<Friend> requests = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_SENT_FRIEND_REQUESTS);
            stmt.setObject(1, userId);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                requests.add(mapResultSetToFriend(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting sent friend requests: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return requests;
    }
    
    /**
     * Accept a friend request
     * @param friendId Friend relationship ID
     * @return true if request was accepted successfully
     */
    public boolean acceptFriendRequest(UUID friendId) {
        return updateFriendStatus(friendId, Friend.FriendshipStatus.ACCEPTED);
    }
    
    /**
     * Decline a friend request
     * @param friendId Friend relationship ID
     * @return true if request was declined successfully
     */
    public boolean declineFriendRequest(UUID friendId) {
        return updateFriendStatus(friendId, Friend.FriendshipStatus.DECLINED);
    }
    
    /**
     * Block a user
     * @param friendId Friend relationship ID
     * @return true if user was blocked successfully
     */
    public boolean blockUser(UUID friendId) {
        return updateFriendStatus(friendId, Friend.FriendshipStatus.BLOCKED);
    }
    
    /**
     * Update friend status
     * @param friendId Friend relationship ID
     * @param status New status
     * @return true if status was updated successfully
     */
    private boolean updateFriendStatus(UUID friendId, Friend.FriendshipStatus status) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(UPDATE_FRIEND_STATUS);
            
            stmt.setString(1, status.name());
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setObject(3, friendId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating friend status: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Remove friendship (delete)
     * @param friendId Friend relationship ID
     * @return true if friendship was removed successfully
     */
    public boolean removeFriendship(UUID friendId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(DELETE_FRIENDSHIP);
            stmt.setObject(1, friendId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error removing friendship: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Get friends count for a user
     * @param userId User ID
     * @return Number of friends
     */
    public int getFriendsCount(UUID userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(GET_FRIENDS_COUNT);
            stmt.setObject(1, userId);
            stmt.setObject(2, userId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting friends count: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return 0;
    }
    
    /**
     * Get pending requests count for a user
     * @param userId User ID
     * @return Number of pending friend requests
     */
    public int getPendingRequestsCount(UUID userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(GET_PENDING_REQUESTS_COUNT);
            stmt.setObject(1, userId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting pending requests count: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return 0;
    }
    
    /**
     * Check if friendship exists between two users
     * @param user1Id First user ID
     * @param user2Id Second user ID
     * @return true if any form of friendship exists
     */
    public boolean friendshipExists(UUID user1Id, UUID user2Id) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(CHECK_FRIENDSHIP_EXISTS);
            stmt.setObject(1, user1Id);
            stmt.setObject(2, user2Id);
            stmt.setObject(3, user2Id);
            stmt.setObject(4, user1Id);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking friendship exists: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return false;
    }
    
    /**
     * Search friends by name or username
     * @param userId User ID
     * @param query Search query
     * @param limit Maximum results
     * @return List of matching friends
     */
    public List<Friend> searchFriends(UUID userId, String query, int limit) {
        List<Friend> friends = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SEARCH_FRIENDS);
            
            stmt.setObject(1, userId);
            stmt.setObject(2, userId);
            
            String searchPattern = "%" + query + "%";
            for (int i = 3; i <= 8; i++) {
                stmt.setString(i, searchPattern);
            }
            stmt.setInt(9, limit);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                friends.add(mapResultSetToFriend(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching friends: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return friends;
    }
    
    /**
     * Map ResultSet to Friend object
     * @param rs ResultSet
     * @return Friend object
     * @throws SQLException if mapping fails
     */
    private Friend mapResultSetToFriend(ResultSet rs) throws SQLException {
        Friend friend = new Friend();
        friend.setFriendId(UUID.fromString(rs.getString("friend_id")));
        friend.setRequesterId(UUID.fromString(rs.getString("requester_id")));
        friend.setAddresseeId(UUID.fromString(rs.getString("addressee_id")));
        friend.setStatus(Friend.FriendshipStatus.valueOf(rs.getString("status")));
        
        Timestamp requestedAt = rs.getTimestamp("requested_at");
        if (requestedAt != null) {
            friend.setRequestedAt(requestedAt.toLocalDateTime());
        }
        
        Timestamp respondedAt = rs.getTimestamp("responded_at");
        if (respondedAt != null) {
            friend.setRespondedAt(respondedAt.toLocalDateTime());
        }
        
        // Set display fields
        friend.setRequesterUsername(rs.getString("requester_username"));
        friend.setRequesterFullName(rs.getString("requester_full_name"));
        friend.setRequesterProfilePicture(rs.getString("requester_profile_picture"));
        friend.setRequesterOnline(rs.getBoolean("requester_online"));
        
        friend.setAddresseeUsername(rs.getString("addressee_username"));
        friend.setAddresseeFullName(rs.getString("addressee_full_name"));
        friend.setAddresseeProfilePicture(rs.getString("addressee_profile_picture"));
        friend.setAddresseeOnline(rs.getBoolean("addressee_online"));
        
        return friend;
    }
}