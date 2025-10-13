package model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Message Model Class for PingMe ChatApp
 * Represents a message entity for both private and group chats
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class Message {
    
    // Message types enumeration
    public enum MessageType {
        TEXT, IMAGE, FILE, SYSTEM
    }
    
    private UUID messageId;
    private UUID senderId;
    private UUID receiverId;  // null for group messages
    private UUID groupId;     // null for private messages
    private String messageContent;
    private MessageType messageType;
    private String fileUrl;
    private UUID replyToMessageId;
    private boolean isEdited;
    private boolean isDeleted;
    private boolean isEphemeral;
    private Integer ephemeralDuration; // in seconds
    private LocalDateTime expiresAt;
    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    
    // Additional fields for display purposes (not stored in DB)
    private String senderUsername;
    private String senderFullName;
    private String receiverUsername;
    private String groupName;
    
    // Default constructor
    public Message() {
        this.messageId = UUID.randomUUID();
        this.messageType = MessageType.TEXT;
        this.isEdited = false;
        this.isDeleted = false;
        this.isEphemeral = false;
        this.sentAt = LocalDateTime.now();
    }
    
    // Constructor for private message
    public Message(UUID senderId, UUID receiverId, String messageContent) {
        this();
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.messageContent = messageContent;
    }
    
    // Constructor for group message
    public Message(UUID senderId, UUID groupId, String messageContent, boolean isGroupMessage) {
        this();
        this.senderId = senderId;
        this.groupId = groupId;
        this.messageContent = messageContent;
    }
    
    // Constructor with all fields
    public Message(UUID messageId, UUID senderId, UUID receiverId, UUID groupId,
                   String messageContent, MessageType messageType, String fileUrl,
                   UUID replyToMessageId, boolean isEdited, boolean isDeleted,
                   boolean isEphemeral, Integer ephemeralDuration, LocalDateTime expiresAt,
                   LocalDateTime sentAt, LocalDateTime deliveredAt, LocalDateTime readAt) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.groupId = groupId;
        this.messageContent = messageContent;
        this.messageType = messageType;
        this.fileUrl = fileUrl;
        this.replyToMessageId = replyToMessageId;
        this.isEdited = isEdited;
        this.isDeleted = isDeleted;
        this.isEphemeral = isEphemeral;
        this.ephemeralDuration = ephemeralDuration;
        this.expiresAt = expiresAt;
        this.sentAt = sentAt;
        this.deliveredAt = deliveredAt;
        this.readAt = readAt;
    }
    
    // Getters and Setters
    
    public UUID getMessageId() {
        return messageId;
    }
    
    public void setMessageId(UUID messageId) {
        this.messageId = messageId;
    }
    
    public UUID getSenderId() {
        return senderId;
    }
    
    public void setSenderId(UUID senderId) {
        this.senderId = senderId;
    }
    
    public UUID getReceiverId() {
        return receiverId;
    }
    
    public void setReceiverId(UUID receiverId) {
        this.receiverId = receiverId;
    }
    
    public UUID getGroupId() {
        return groupId;
    }
    
    public void setGroupId(UUID groupId) {
        this.groupId = groupId;
    }
    
    public String getMessageContent() {
        return messageContent;
    }
    
    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }
    
    public MessageType getMessageType() {
        return messageType;
    }
    
    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }
    
    public String getFileUrl() {
        return fileUrl;
    }
    
    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }
    
    public UUID getReplyToMessageId() {
        return replyToMessageId;
    }
    
    public void setReplyToMessageId(UUID replyToMessageId) {
        this.replyToMessageId = replyToMessageId;
    }
    
    public boolean isEdited() {
        return isEdited;
    }
    
    public void setEdited(boolean edited) {
        isEdited = edited;
    }
    
    public boolean isDeleted() {
        return isDeleted;
    }
    
    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
    
    public boolean isEphemeral() {
        return isEphemeral;
    }
    
    public void setEphemeral(boolean ephemeral) {
        isEphemeral = ephemeral;
    }
    
    public Integer getEphemeralDuration() {
        return ephemeralDuration;
    }
    
    public void setEphemeralDuration(Integer ephemeralDuration) {
        this.ephemeralDuration = ephemeralDuration;
        if (ephemeralDuration != null && isEphemeral) {
            this.expiresAt = sentAt.plusSeconds(ephemeralDuration);
        }
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public LocalDateTime getSentAt() {
        return sentAt;
    }
    
    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
    
    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }
    
    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
    
    public LocalDateTime getReadAt() {
        return readAt;
    }
    
    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }
    
    // Additional display fields
    
    public String getSenderUsername() {
        return senderUsername;
    }
    
    public void setSenderUsername(String senderUsername) {
        this.senderUsername = senderUsername;
    }
    
    public String getSenderFullName() {
        return senderFullName;
    }
    
    public void setSenderFullName(String senderFullName) {
        this.senderFullName = senderFullName;
    }
    
    public String getReceiverUsername() {
        return receiverUsername;
    }
    
    public void setReceiverUsername(String receiverUsername) {
        this.receiverUsername = receiverUsername;
    }
    
    public String getGroupName() {
        return groupName;
    }
    
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    
    // Utility methods
    
    /**
     * Check if this is a group message
     * @return true if it's a group message, false for private message
     */
    public boolean isGroupMessage() {
        return groupId != null;
    }
    
    /**
     * Check if this is a private message
     * @return true if it's a private message, false for group message
     */
    public boolean isPrivateMessage() {
        return receiverId != null;
    }
    
    /**
     * Check if message has been delivered
     * @return true if delivered
     */
    public boolean isDelivered() {
        return deliveredAt != null;
    }
    
    /**
     * Check if message has been read
     * @return true if read
     */
    public boolean isRead() {
        return readAt != null;
    }
    
    /**
     * Check if message has expired (for ephemeral messages)
     * @return true if expired
     */
    public boolean isExpired() {
        return isEphemeral && expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * Check if message is a reply to another message
     * @return true if it's a reply
     */
    public boolean isReply() {
        return replyToMessageId != null;
    }
    
    /**
     * Check if message contains a file
     * @return true if message has a file attachment
     */
    public boolean hasFile() {
        return fileUrl != null && !fileUrl.trim().isEmpty() && 
               (messageType == MessageType.IMAGE || messageType == MessageType.FILE);
    }
    
    /**
     * Mark message as delivered
     */
    public void markAsDelivered() {
        if (deliveredAt == null) {
            this.deliveredAt = LocalDateTime.now();
        }
    }
    
    /**
     * Mark message as read
     */
    public void markAsRead() {
        if (readAt == null) {
            this.readAt = LocalDateTime.now();
            // Auto-mark as delivered if not already delivered
            markAsDelivered();
        }
    }
    
    /**
     * Get message status as string
     * @return Status string (sent, delivered, read, expired)
     */
    public String getStatusText() {
        if (isExpired()) {
            return "Expired";
        } else if (isRead()) {
            return "Read";
        } else if (isDelivered()) {
            return "Delivered";
        } else {
            return "Sent";
        }
    }
    
    /**
     * Get display content (handles deleted/expired messages)
     * @return Display content
     */
    public String getDisplayContent() {
        if (isDeleted) {
            return "This message was deleted";
        } else if (isExpired()) {
            return "This message has expired";
        } else {
            return messageContent;
        }
    }
    
    /**
     * Get sender display name
     * @return Sender display name
     */
    public String getSenderDisplayName() {
        if (senderFullName != null && !senderFullName.trim().isEmpty()) {
            return senderFullName;
        } else if (senderUsername != null) {
            return senderUsername;
        } else {
            return "Unknown";
        }
    }
    
    /**
     * Validate message data
     * @return true if message data is valid
     */
    public boolean isValid() {
        return senderId != null &&
               messageContent != null && !messageContent.trim().isEmpty() &&
               ((receiverId != null && groupId == null) || 
                (receiverId == null && groupId != null));
    }
    
    /**
     * Create ephemeral message with duration
     * @param durationSeconds Duration in seconds
     */
    public void makeEphemeral(int durationSeconds) {
        this.isEphemeral = true;
        this.ephemeralDuration = durationSeconds;
        if (sentAt != null) {
            this.expiresAt = sentAt.plusSeconds(durationSeconds);
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message = (Message) o;
        return Objects.equals(messageId, message.messageId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(messageId);
    }
    
    @Override
    public String toString() {
        return "Message{" +
                "messageId=" + messageId +
                ", senderId=" + senderId +
                ", receiverId=" + receiverId +
                ", groupId=" + groupId +
                ", messageType=" + messageType +
                ", isGroupMessage=" + isGroupMessage() +
                ", sentAt=" + sentAt +
                ", isDelivered=" + isDelivered() +
                ", isRead=" + isRead() +
                '}';
    }
    
    /**
     * Builder pattern for Message construction
     */
    public static class Builder {
        private Message message;
        
        public Builder() {
            message = new Message();
        }
        
        public Builder senderId(UUID senderId) {
            message.senderId = senderId;
            return this;
        }
        
        public Builder receiverId(UUID receiverId) {
            message.receiverId = receiverId;
            return this;
        }
        
        public Builder groupId(UUID groupId) {
            message.groupId = groupId;
            return this;
        }
        
        public Builder content(String content) {
            message.messageContent = content;
            return this;
        }
        
        public Builder type(MessageType type) {
            message.messageType = type;
            return this;
        }
        
        public Builder fileUrl(String fileUrl) {
            message.fileUrl = fileUrl;
            return this;
        }
        
        public Builder replyTo(UUID replyToMessageId) {
            message.replyToMessageId = replyToMessageId;
            return this;
        }
        
        public Builder ephemeral(int durationSeconds) {
            message.makeEphemeral(durationSeconds);
            return this;
        }
        
        public Message build() {
            if (!message.isValid()) {
                throw new IllegalStateException("Message data is not valid");
            }
            return message;
        }
    }
}