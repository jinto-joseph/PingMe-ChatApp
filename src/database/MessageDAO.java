package database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.Message;

/**
 * Message Data Access Object for PingMe ChatApp
 * Handles all database operations related to messages
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class MessageDAO {
    
    private DBConnection dbConnection;
    
    // SQL Queries
    private static final String INSERT_MESSAGE = 
        "INSERT INTO messages (message_id, sender_id, receiver_id, group_id, message_content, " +
        "message_type, file_url, reply_to_message_id, is_ephemeral, ephemeral_duration, expires_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_MESSAGE_BY_ID = 
        "SELECT m.*, u.username as sender_username, u.first_name || ' ' || u.last_name as sender_full_name " +
        "FROM messages m JOIN users u ON m.sender_id = u.user_id WHERE m.message_id = ?";
    
    private static final String SELECT_PRIVATE_MESSAGES = 
        "SELECT m.*, u.username as sender_username, u.first_name || ' ' || u.last_name as sender_full_name " +
        "FROM messages m JOIN users u ON m.sender_id = u.user_id " +
        "WHERE ((m.sender_id = ? AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = ?)) " +
        "AND m.is_deleted = false AND (m.expires_at IS NULL OR m.expires_at > NOW()) " +
        "ORDER BY m.sent_at ASC LIMIT ? OFFSET ?";
    
    private static final String SELECT_GROUP_MESSAGES = 
        "SELECT m.*, u.username as sender_username, u.first_name || ' ' || u.last_name as sender_full_name " +
        "FROM messages m JOIN users u ON m.sender_id = u.user_id " +
        "WHERE m.group_id = ? AND m.is_deleted = false AND (m.expires_at IS NULL OR m.expires_at > NOW()) " +
        "ORDER BY m.sent_at ASC LIMIT ? OFFSET ?";
    
    private static final String UPDATE_MESSAGE_CONTENT = 
        "UPDATE messages SET message_content = ?, is_edited = true WHERE message_id = ? AND sender_id = ?";
    
    private static final String DELETE_MESSAGE = 
        "UPDATE messages SET is_deleted = true WHERE message_id = ? AND sender_id = ?";
    
    private static final String MARK_MESSAGE_DELIVERED = 
        "UPDATE messages SET delivered_at = ? WHERE message_id = ?";
    
    private static final String MARK_MESSAGE_READ = 
        "UPDATE messages SET read_at = ?, delivered_at = COALESCE(delivered_at, ?) WHERE message_id = ?";
    
    private static final String GET_UNREAD_MESSAGES_COUNT = 
        "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND read_at IS NULL AND is_deleted = false";
    
    private static final String GET_CONVERSATION_LIST = 
        "SELECT DISTINCT " +
        "CASE WHEN sender_id = ? THEN receiver_id ELSE sender_id END as other_user_id, " +
        "u.username, u.first_name || ' ' || u.last_name as full_name, u.profile_picture_url, u.is_online " +
        "FROM messages m " +
        "JOIN users u ON (CASE WHEN sender_id = ? THEN receiver_id ELSE sender_id END) = u.user_id " +
        "WHERE (sender_id = ? OR receiver_id = ?) AND group_id IS NULL AND is_deleted = false " +
        "ORDER BY u.username";
    
    private static final String GET_LAST_MESSAGE_IN_CONVERSATION = 
        "SELECT m.*, u.username as sender_username, u.first_name || ' ' || u.last_name as sender_full_name " +
        "FROM messages m JOIN users u ON m.sender_id = u.user_id " +
        "WHERE ((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) " +
        "AND group_id IS NULL AND is_deleted = false " +
        "ORDER BY sent_at DESC LIMIT 1";
    
    private static final String GET_EXPIRED_MESSAGES = 
        "SELECT message_id FROM messages WHERE is_ephemeral = true AND expires_at <= NOW() AND is_deleted = false";
    
    private static final String DELETE_EXPIRED_MESSAGES = 
        "UPDATE messages SET is_deleted = true, message_content = 'Message expired' WHERE message_id IN " +
        "(SELECT message_id FROM messages WHERE is_ephemeral = true AND expires_at <= NOW() AND is_deleted = false)";
    
    private static final String SEARCH_MESSAGES = 
        "SELECT m.*, u.username as sender_username, u.first_name || ' ' || u.last_name as sender_full_name " +
        "FROM messages m JOIN users u ON m.sender_id = u.user_id " +
        "WHERE ((sender_id = ? OR receiver_id = ?) OR group_id = ?) " +
        "AND message_content ILIKE ? AND is_deleted = false " +
        "ORDER BY sent_at DESC LIMIT ?";
    
    /**
     * Constructor
     */
    public MessageDAO() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    /**
     * Send a message
     * @param message Message object to send
     * @return true if message was sent successfully
     */
    public boolean sendMessage(Message message) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(INSERT_MESSAGE);
            
            stmt.setObject(1, message.getMessageId());
            stmt.setObject(2, message.getSenderId());
            stmt.setObject(3, message.getReceiverId());
            stmt.setObject(4, message.getGroupId());
            stmt.setString(5, message.getMessageContent());
            stmt.setString(6, message.getMessageType().name());
            stmt.setString(7, message.getFileUrl());
            stmt.setObject(8, message.getReplyToMessageId());
            stmt.setBoolean(9, message.isEphemeral());
            stmt.setObject(10, message.getEphemeralDuration());
            
            if (message.getExpiresAt() != null) {
                stmt.setTimestamp(11, Timestamp.valueOf(message.getExpiresAt()));
            } else {
                stmt.setNull(11, Types.TIMESTAMP);
            }
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error sending message: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Get message by ID
     * @param messageId Message ID
     * @return Optional Message object
     */
    public Optional<Message> getMessageById(UUID messageId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_MESSAGE_BY_ID);
            stmt.setObject(1, messageId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToMessage(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting message by ID: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Get private messages between two users
     * @param user1Id First user ID
     * @param user2Id Second user ID
     * @param limit Number of messages to retrieve
     * @param offset Offset for pagination
     * @return List of messages
     */
    public List<Message> getPrivateMessages(UUID user1Id, UUID user2Id, int limit, int offset) {
        List<Message> messages = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_PRIVATE_MESSAGES);
            
            stmt.setObject(1, user1Id);
            stmt.setObject(2, user2Id);
            stmt.setObject(3, user2Id);
            stmt.setObject(4, user1Id);
            stmt.setInt(5, limit);
            stmt.setInt(6, offset);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                messages.add(mapResultSetToMessage(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting private messages: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return messages;
    }
    
    /**
     * Get group messages
     * @param groupId Group ID
     * @param limit Number of messages to retrieve
     * @param offset Offset for pagination
     * @return List of messages
     */
    public List<Message> getGroupMessages(UUID groupId, int limit, int offset) {
        List<Message> messages = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_GROUP_MESSAGES);
            
            stmt.setObject(1, groupId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                messages.add(mapResultSetToMessage(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting group messages: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return messages;
    }
    
    /**
     * Update message content (edit message)
     * @param messageId Message ID
     * @param senderId Sender ID (for authorization)
     * @param newContent New message content
     * @return true if message was updated successfully
     */
    public boolean updateMessageContent(UUID messageId, UUID senderId, String newContent) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(UPDATE_MESSAGE_CONTENT);
            
            stmt.setString(1, newContent);
            stmt.setObject(2, messageId);
            stmt.setObject(3, senderId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating message content: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Delete message (soft delete)
     * @param messageId Message ID
     * @param senderId Sender ID (for authorization)
     * @return true if message was deleted successfully
     */
    public boolean deleteMessage(UUID messageId, UUID senderId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(DELETE_MESSAGE);
            
            stmt.setObject(1, messageId);
            stmt.setObject(2, senderId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting message: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Mark message as delivered
     * @param messageId Message ID
     * @return true if message was marked as delivered
     */
    public boolean markMessageAsDelivered(UUID messageId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(MARK_MESSAGE_DELIVERED);
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setObject(2, messageId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error marking message as delivered: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Mark message as read
     * @param messageId Message ID
     * @return true if message was marked as read
     */
    public boolean markMessageAsRead(UUID messageId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(MARK_MESSAGE_READ);
            
            LocalDateTime now = LocalDateTime.now();
            stmt.setTimestamp(1, Timestamp.valueOf(now));
            stmt.setTimestamp(2, Timestamp.valueOf(now));
            stmt.setObject(3, messageId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error marking message as read: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Get unread messages count for a user
     * @param userId User ID
     * @return Number of unread messages
     */
    public int getUnreadMessagesCount(UUID userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(GET_UNREAD_MESSAGES_COUNT);
            stmt.setObject(1, userId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting unread messages count: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return 0;
    }
    
    /**
     * Get conversation list for a user
     * @param userId User ID
     * @return List of conversation info
     */
    public List<ConversationInfo> getConversationList(UUID userId) {
        List<ConversationInfo> conversations = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(GET_CONVERSATION_LIST);
            stmt.setObject(1, userId);
            stmt.setObject(2, userId);
            stmt.setObject(3, userId);
            stmt.setObject(4, userId);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                ConversationInfo info = new ConversationInfo();
                info.otherUserId = UUID.fromString(rs.getString("other_user_id"));
                info.username = rs.getString("username");
                info.fullName = rs.getString("full_name");
                info.profilePictureUrl = rs.getString("profile_picture_url");
                info.isOnline = rs.getBoolean("is_online");
                
                // Get last message for this conversation
                Optional<Message> lastMessage = getLastMessageInConversation(userId, info.otherUserId);
                info.lastMessage = lastMessage.orElse(null);
                
                conversations.add(info);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting conversation list: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return conversations;
    }
    
    /**
     * Get last message in a conversation
     * @param user1Id First user ID
     * @param user2Id Second user ID
     * @return Optional last message
     */
    public Optional<Message> getLastMessageInConversation(UUID user1Id, UUID user2Id) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(GET_LAST_MESSAGE_IN_CONVERSATION);
            
            stmt.setObject(1, user1Id);
            stmt.setObject(2, user2Id);
            stmt.setObject(3, user2Id);
            stmt.setObject(4, user1Id);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToMessage(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting last message: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Clean up expired ephemeral messages
     * @return Number of messages cleaned up
     */
    public int cleanupExpiredMessages() {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(DELETE_EXPIRED_MESSAGES);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Cleaned up " + rowsAffected + " expired messages");
            }
            return rowsAffected;
            
        } catch (SQLException e) {
            System.err.println("Error cleaning up expired messages: " + e.getMessage());
            return 0;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Search messages by content
     * @param userId User ID (for private messages)
     * @param groupId Group ID (for group messages, can be null)
     * @param query Search query
     * @param limit Maximum results
     * @return List of matching messages
     */
    public List<Message> searchMessages(UUID userId, UUID groupId, String query, int limit) {
        List<Message> messages = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SEARCH_MESSAGES);
            
            stmt.setObject(1, userId);
            stmt.setObject(2, userId);
            stmt.setObject(3, groupId);
            stmt.setString(4, "%" + query + "%");
            stmt.setInt(5, limit);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                messages.add(mapResultSetToMessage(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching messages: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return messages;
    }
    
    /**
     * Map ResultSet to Message object
     * @param rs ResultSet
     * @return Message object
     * @throws SQLException if mapping fails
     */
    private Message mapResultSetToMessage(ResultSet rs) throws SQLException {
        Message message = new Message();
        message.setMessageId(UUID.fromString(rs.getString("message_id")));
        message.setSenderId(UUID.fromString(rs.getString("sender_id")));
        
        String receiverId = rs.getString("receiver_id");
        if (receiverId != null) {
            message.setReceiverId(UUID.fromString(receiverId));
        }
        
        String groupId = rs.getString("group_id");
        if (groupId != null) {
            message.setGroupId(UUID.fromString(groupId));
        }
        
        message.setMessageContent(rs.getString("message_content"));
        message.setMessageType(Message.MessageType.valueOf(rs.getString("message_type")));
        message.setFileUrl(rs.getString("file_url"));
        
        String replyToMessageId = rs.getString("reply_to_message_id");
        if (replyToMessageId != null) {
            message.setReplyToMessageId(UUID.fromString(replyToMessageId));
        }
        
        message.setEdited(rs.getBoolean("is_edited"));
        message.setDeleted(rs.getBoolean("is_deleted"));
        message.setEphemeral(rs.getBoolean("is_ephemeral"));
        
        Integer ephemeralDuration = (Integer) rs.getObject("ephemeral_duration");
        message.setEphemeralDuration(ephemeralDuration);
        
        Timestamp expiresAt = rs.getTimestamp("expires_at");
        if (expiresAt != null) {
            message.setExpiresAt(expiresAt.toLocalDateTime());
        }
        
        message.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
        
        Timestamp deliveredAt = rs.getTimestamp("delivered_at");
        if (deliveredAt != null) {
            message.setDeliveredAt(deliveredAt.toLocalDateTime());
        }
        
        Timestamp readAt = rs.getTimestamp("read_at");
        if (readAt != null) {
            message.setReadAt(readAt.toLocalDateTime());
        }
        
        // Set display fields
        message.setSenderUsername(rs.getString("sender_username"));
        message.setSenderFullName(rs.getString("sender_full_name"));
        
        return message;
    }
    
    /**
     * Inner class for conversation information
     */
    public static class ConversationInfo {
        public UUID otherUserId;
        public String username;
        public String fullName;
        public String profilePictureUrl;
        public boolean isOnline;
        public Message lastMessage;
        
        public String getDisplayName() {
            if (fullName != null && !fullName.trim().isEmpty()) {
                return fullName;
            } else if (username != null) {
                return username;
            } else {
                return "Unknown User";
            }
        }
    }
}