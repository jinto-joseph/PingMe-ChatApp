package service;

import database.GroupDAO;
import database.MessageDAO;
import database.UserDAO;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import model.Message;
import model.User;

/**
 * Chat Service for PingMe ChatApp
 * Handles messaging operations, message delivery, and chat management
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class ChatService {
    
    private MessageDAO messageDAO;
    private GroupDAO groupDAO;
    private UserDAO userDAO;
    private ScheduledExecutorService scheduler;
    
    // Default message pagination
    private static final int DEFAULT_MESSAGE_LIMIT = 50;
    
    /**
     * Constructor
     */
    public ChatService() {
        this.messageDAO = new MessageDAO();
        this.groupDAO = new GroupDAO();
        this.userDAO = new UserDAO();
        this.scheduler = Executors.newScheduledThreadPool(2);
        
        // Start cleanup scheduler for ephemeral messages
        startEphemeralMessageCleanup();
    }
    
    /**
     * Send a private message
     * @param senderId Sender user ID
     * @param receiverId Receiver user ID
     * @param content Message content
     * @return ChatResult with success status and message
     */
    public ChatResult sendPrivateMessage(UUID senderId, UUID receiverId, String content) {
        return sendPrivateMessage(senderId, receiverId, content, Message.MessageType.TEXT, null);
    }
    
    /**
     * Send a private message with type and file
     * @param senderId Sender user ID
     * @param receiverId Receiver user ID
     * @param content Message content
     * @param messageType Message type
     * @param fileUrl File URL (for image/file messages)
     * @return ChatResult with success status and message
     */
    public ChatResult sendPrivateMessage(UUID senderId, UUID receiverId, String content, 
                                       Message.MessageType messageType, String fileUrl) {
        
        // Validate input
        ChatResult validation = validateMessageInput(senderId, receiverId, null, content);
        if (!validation.isSuccess()) {
            return validation;
        }
        
        try {
            // Check if receiver exists
            Optional<User> receiver = userDAO.getUserById(receiverId);
            if (!receiver.isPresent()) {
                return new ChatResult(false, "Receiver not found", null);
            }
            
            // Create message
            Message message = new Message.Builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .content(content)
                .type(messageType)
                .fileUrl(fileUrl)
                .build();
            
            // Send message
            boolean sent = messageDAO.sendMessage(message);
            if (sent) {
                // Get complete message with sender info
                Optional<Message> sentMessage = messageDAO.getMessageById(message.getMessageId());
                return new ChatResult(true, "Message sent successfully", sentMessage.orElse(message));
            } else {
                return new ChatResult(false, "Failed to send message", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error sending private message: " + e.getMessage());
            return new ChatResult(false, "Failed to send message due to system error", null);
        }
    }
    
    /**
     * Send a group message
     * @param senderId Sender user ID
     * @param groupId Group ID
     * @param content Message content
     * @return ChatResult with success status and message
     */
    public ChatResult sendGroupMessage(UUID senderId, UUID groupId, String content) {
        return sendGroupMessage(senderId, groupId, content, Message.MessageType.TEXT, null);
    }
    
    /**
     * Send a group message with type and file
     * @param senderId Sender user ID
     * @param groupId Group ID
     * @param content Message content
     * @param messageType Message type
     * @param fileUrl File URL (for image/file messages)
     * @return ChatResult with success status and message
     */
    public ChatResult sendGroupMessage(UUID senderId, UUID groupId, String content, 
                                     Message.MessageType messageType, String fileUrl) {
        
        // Validate input
        ChatResult validation = validateMessageInput(senderId, null, groupId, content);
        if (!validation.isSuccess()) {
            return validation;
        }
        
        try {
            // Check if group exists and user is a member
            if (!groupDAO.isUserInGroup(groupId, senderId)) {
                return new ChatResult(false, "You are not a member of this group", null);
            }
            
            // Create message
            Message message = new Message.Builder()
                .senderId(senderId)
                .groupId(groupId)
                .content(content)
                .type(messageType)
                .fileUrl(fileUrl)
                .build();
            
            // Send message
            boolean sent = messageDAO.sendMessage(message);
            if (sent) {
                // Get complete message with sender info
                Optional<Message> sentMessage = messageDAO.getMessageById(message.getMessageId());
                return new ChatResult(true, "Message sent successfully", sentMessage.orElse(message));
            } else {
                return new ChatResult(false, "Failed to send message", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error sending group message: " + e.getMessage());
            return new ChatResult(false, "Failed to send message due to system error", null);
        }
    }
    
    /**
     * Send ephemeral (self-destructing) message
     * @param senderId Sender user ID
     * @param receiverId Receiver user ID (null for group)
     * @param groupId Group ID (null for private)
     * @param content Message content
     * @param durationSeconds Duration in seconds before message expires
     * @return ChatResult with success status and message
     */
    public ChatResult sendEphemeralMessage(UUID senderId, UUID receiverId, UUID groupId, 
                                         String content, int durationSeconds) {
        
        // Validate input
        ChatResult validation = validateMessageInput(senderId, receiverId, groupId, content);
        if (!validation.isSuccess()) {
            return validation;
        }
        
        if (durationSeconds < 5 || durationSeconds > 86400) { // 5 seconds to 24 hours
            return new ChatResult(false, "Ephemeral duration must be between 5 seconds and 24 hours", null);
        }
        
        try {
            // Create ephemeral message
            Message.Builder builder = new Message.Builder()
                .senderId(senderId)
                .content(content)
                .ephemeral(durationSeconds);
            
            if (receiverId != null) {
                builder.receiverId(receiverId);
            } else {
                builder.groupId(groupId);
            }
            
            Message message = builder.build();
            
            // Send message
            boolean sent = messageDAO.sendMessage(message);
            if (sent) {
                return new ChatResult(true, "Ephemeral message sent successfully", message);
            } else {
                return new ChatResult(false, "Failed to send ephemeral message", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error sending ephemeral message: " + e.getMessage());
            return new ChatResult(false, "Failed to send ephemeral message due to system error", null);
        }
    }
    
    /**
     * Get private messages between two users
     * @param user1Id First user ID
     * @param user2Id Second user ID
     * @param page Page number (0-based)
     * @return List of messages
     */
    public List<Message> getPrivateMessages(UUID user1Id, UUID user2Id, int page) {
        int offset = page * DEFAULT_MESSAGE_LIMIT;
        return messageDAO.getPrivateMessages(user1Id, user2Id, DEFAULT_MESSAGE_LIMIT, offset);
    }
    
    /**
     * Get group messages
     * @param groupId Group ID
     * @param page Page number (0-based)
     * @return List of messages
     */
    public List<Message> getGroupMessages(UUID groupId, int page) {
        int offset = page * DEFAULT_MESSAGE_LIMIT;
        return messageDAO.getGroupMessages(groupId, DEFAULT_MESSAGE_LIMIT, offset);
    }
    
    /**
     * Edit a message
     * @param messageId Message ID
     * @param senderId Sender ID (for authorization)
     * @param newContent New message content
     * @return ChatResult with success status
     */
    public ChatResult editMessage(UUID messageId, UUID senderId, String newContent) {
        
        if (newContent == null || newContent.trim().isEmpty()) {
            return new ChatResult(false, "Message content cannot be empty", null);
        }
        
        try {
            // Get original message to verify ownership
            Optional<Message> messageOpt = messageDAO.getMessageById(messageId);
            if (!messageOpt.isPresent()) {
                return new ChatResult(false, "Message not found", null);
            }
            
            Message message = messageOpt.get();
            if (!message.getSenderId().equals(senderId)) {
                return new ChatResult(false, "You can only edit your own messages", null);
            }
            
            if (message.isDeleted()) {
                return new ChatResult(false, "Cannot edit deleted message", null);
            }
            
            if (message.isExpired()) {
                return new ChatResult(false, "Cannot edit expired message", null);
            }
            
            // Update message
            boolean updated = messageDAO.updateMessageContent(messageId, senderId, newContent.trim());
            if (updated) {
                return new ChatResult(true, "Message edited successfully", null);
            } else {
                return new ChatResult(false, "Failed to edit message", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error editing message: " + e.getMessage());
            return new ChatResult(false, "Failed to edit message due to system error", null);
        }
    }
    
    /**
     * Delete a message
     * @param messageId Message ID
     * @param senderId Sender ID (for authorization)
     * @return ChatResult with success status
     */
    public ChatResult deleteMessage(UUID messageId, UUID senderId) {
        
        try {
            // Get original message to verify ownership
            Optional<Message> messageOpt = messageDAO.getMessageById(messageId);
            if (!messageOpt.isPresent()) {
                return new ChatResult(false, "Message not found", null);
            }
            
            Message message = messageOpt.get();
            if (!message.getSenderId().equals(senderId)) {
                return new ChatResult(false, "You can only delete your own messages", null);
            }
            
            if (message.isDeleted()) {
                return new ChatResult(false, "Message already deleted", null);
            }
            
            // Delete message
            boolean deleted = messageDAO.deleteMessage(messageId, senderId);
            if (deleted) {
                return new ChatResult(true, "Message deleted successfully", null);
            } else {
                return new ChatResult(false, "Failed to delete message", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error deleting message: " + e.getMessage());
            return new ChatResult(false, "Failed to delete message due to system error", null);
        }
    }
    
    /**
     * Mark message as delivered
     * @param messageId Message ID
     * @return true if marked successfully
     */
    public boolean markMessageAsDelivered(UUID messageId) {
        return messageDAO.markMessageAsDelivered(messageId);
    }
    
    /**
     * Mark message as read
     * @param messageId Message ID
     * @return true if marked successfully
     */
    public boolean markMessageAsRead(UUID messageId) {
        return messageDAO.markMessageAsRead(messageId);
    }
    
    /**
     * Get unread messages count for a user
     * @param userId User ID
     * @return Number of unread messages
     */
    public int getUnreadMessagesCount(UUID userId) {
        return messageDAO.getUnreadMessagesCount(userId);
    }
    
    /**
     * Get conversation list for a user
     * @param userId User ID
     * @return List of conversation information
     */
    public List<MessageDAO.ConversationInfo> getConversationList(UUID userId) {
        return messageDAO.getConversationList(userId);
    }
    
    /**
     * Search messages
     * @param userId User ID (for private messages)
     * @param groupId Group ID (for group messages, can be null)
     * @param query Search query
     * @param limit Maximum results
     * @return List of matching messages
     */
    public List<Message> searchMessages(UUID userId, UUID groupId, String query, int limit) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        
        return messageDAO.searchMessages(userId, groupId, query.trim(), limit);
    }
    
    /**
     * Reply to a message
     * @param senderId Sender user ID
     * @param originalMessageId ID of message being replied to
     * @param content Reply content
     * @return ChatResult with success status and message
     */
    public ChatResult replyToMessage(UUID senderId, UUID originalMessageId, String content) {
        
        try {
            // Get original message
            Optional<Message> originalOpt = messageDAO.getMessageById(originalMessageId);
            if (!originalOpt.isPresent()) {
                return new ChatResult(false, "Original message not found", null);
            }
            
            Message originalMessage = originalOpt.get();
            
            // Create reply message
            Message.Builder builder = new Message.Builder()
                .senderId(senderId)
                .content(content)
                .replyTo(originalMessageId);
            
            // Set receiver or group based on original message
            if (originalMessage.isPrivateMessage()) {
                // For private message reply, receiver is the sender of original message
                UUID receiverId = originalMessage.getSenderId().equals(senderId) ? 
                    originalMessage.getReceiverId() : originalMessage.getSenderId();
                builder.receiverId(receiverId);
            } else {
                builder.groupId(originalMessage.getGroupId());
            }
            
            Message replyMessage = builder.build();
            
            // Send reply
            boolean sent = messageDAO.sendMessage(replyMessage);
            if (sent) {
                return new ChatResult(true, "Reply sent successfully", replyMessage);
            } else {
                return new ChatResult(false, "Failed to send reply", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error replying to message: " + e.getMessage());
            return new ChatResult(false, "Failed to send reply due to system error", null);
        }
    }
    
    /**
     * Start automated cleanup of expired ephemeral messages
     */
    private void startEphemeralMessageCleanup() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                int cleanedUp = messageDAO.cleanupExpiredMessages();
                if (cleanedUp > 0) {
                    System.out.println("Cleaned up " + cleanedUp + " expired ephemeral messages");
                }
            } catch (Exception e) {
                System.err.println("Error during ephemeral message cleanup: " + e.getMessage());
            }
        }, 1, 5, TimeUnit.MINUTES); // Run every 5 minutes
    }
    
    /**
     * Validate message input
     * @param senderId Sender ID
     * @param receiverId Receiver ID (can be null)
     * @param groupId Group ID (can be null)
     * @param content Message content
     * @return ChatResult with validation result
     */
    private ChatResult validateMessageInput(UUID senderId, UUID receiverId, UUID groupId, String content) {
        
        if (senderId == null) {
            return new ChatResult(false, "Sender ID is required", null);
        }
        
        if (receiverId == null && groupId == null) {
            return new ChatResult(false, "Either receiver ID or group ID is required", null);
        }
        
        if (receiverId != null && groupId != null) {
            return new ChatResult(false, "Cannot specify both receiver ID and group ID", null);
        }
        
        if (content == null || content.trim().isEmpty()) {
            return new ChatResult(false, "Message content cannot be empty", null);
        }
        
        if (content.trim().length() > 4000) {
            return new ChatResult(false, "Message content too long (max 4000 characters)", null);
        }
        
        return new ChatResult(true, "Validation successful", null);
    }
    
    /**
     * Shutdown the service and cleanup resources
     */
    public void shutdown() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * ChatResult inner class for returning chat operation results
     */
    public static class ChatResult {
        private boolean success;
        private String message;
        private Message messageData;
        
        public ChatResult(boolean success, String message, Message messageData) {
            this.success = success;
            this.message = message;
            this.messageData = messageData;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public Message getMessageData() {
            return messageData;
        }
        
        @Override
        public String toString() {
            return "ChatResult{" +
                    "success=" + success +
                    ", message='" + message + '\'' +
                    ", messageData=" + (messageData != null ? messageData.getMessageId() : "null") +
                    '}';
        }
    }
}