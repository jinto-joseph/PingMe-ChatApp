package model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Friend Model Class for PingMe ChatApp
 * Represents a friendship relationship between users
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class Friend {
    
    // Friendship status enumeration
    public enum FriendshipStatus {
        PENDING, ACCEPTED, BLOCKED, DECLINED
    }
    
    private UUID friendId;
    private UUID requesterId;
    private UUID addresseeId;
    private FriendshipStatus status;
    private LocalDateTime requestedAt;
    private LocalDateTime respondedAt;
    
    // Additional fields for display purposes (not stored in DB)
    private String requesterUsername;
    private String requesterFullName;
    private String requesterProfilePicture;
    private String addresseeUsername;
    private String addresseeFullName;
    private String addresseeProfilePicture;
    private boolean requesterOnline;
    private boolean addresseeOnline;
    
    // Default constructor
    public Friend() {
        this.friendId = UUID.randomUUID();
        this.status = FriendshipStatus.PENDING;
        this.requestedAt = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public Friend(UUID requesterId, UUID addresseeId) {
        this();
        this.requesterId = requesterId;
        this.addresseeId = addresseeId;
    }
    
    // Constructor with status
    public Friend(UUID requesterId, UUID addresseeId, FriendshipStatus status) {
        this(requesterId, addresseeId);
        this.status = status;
        if (status != FriendshipStatus.PENDING) {
            this.respondedAt = LocalDateTime.now();
        }
    }
    
    // Constructor with all fields
    public Friend(UUID friendId, UUID requesterId, UUID addresseeId, FriendshipStatus status,
                  LocalDateTime requestedAt, LocalDateTime respondedAt) {
        this.friendId = friendId;
        this.requesterId = requesterId;
        this.addresseeId = addresseeId;
        this.status = status;
        this.requestedAt = requestedAt;
        this.respondedAt = respondedAt;
    }
    
    // Getters and Setters
    
    public UUID getFriendId() {
        return friendId;
    }
    
    public void setFriendId(UUID friendId) {
        this.friendId = friendId;
    }
    
    public UUID getRequesterId() {
        return requesterId;
    }
    
    public void setRequesterId(UUID requesterId) {
        this.requesterId = requesterId;
    }
    
    public UUID getAddresseeId() {
        return addresseeId;
    }
    
    public void setAddresseeId(UUID addresseeId) {
        this.addresseeId = addresseeId;
    }
    
    public FriendshipStatus getStatus() {
        return status;
    }
    
    public void setStatus(FriendshipStatus status) {
        this.status = status;
        if (status != FriendshipStatus.PENDING && this.respondedAt == null) {
            this.respondedAt = LocalDateTime.now();
        }
    }
    
    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }
    
    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }
    
    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }
    
    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }
    
    // Additional display fields
    
    public String getRequesterUsername() {
        return requesterUsername;
    }
    
    public void setRequesterUsername(String requesterUsername) {
        this.requesterUsername = requesterUsername;
    }
    
    public String getRequesterFullName() {
        return requesterFullName;
    }
    
    public void setRequesterFullName(String requesterFullName) {
        this.requesterFullName = requesterFullName;
    }
    
    public String getRequesterProfilePicture() {
        return requesterProfilePicture;
    }
    
    public void setRequesterProfilePicture(String requesterProfilePicture) {
        this.requesterProfilePicture = requesterProfilePicture;
    }
    
    public String getAddresseeUsername() {
        return addresseeUsername;
    }
    
    public void setAddresseeUsername(String addresseeUsername) {
        this.addresseeUsername = addresseeUsername;
    }
    
    public String getAddresseeFullName() {
        return addresseeFullName;
    }
    
    public void setAddresseeFullName(String addresseeFullName) {
        this.addresseeFullName = addresseeFullName;
    }
    
    public String getAddresseeProfilePicture() {
        return addresseeProfilePicture;
    }
    
    public void setAddresseeProfilePicture(String addresseeProfilePicture) {
        this.addresseeProfilePicture = addresseeProfilePicture;
    }
    
    public boolean isRequesterOnline() {
        return requesterOnline;
    }
    
    public void setRequesterOnline(boolean requesterOnline) {
        this.requesterOnline = requesterOnline;
    }
    
    public boolean isAddresseeOnline() {
        return addresseeOnline;
    }
    
    public void setAddresseeOnline(boolean addresseeOnline) {
        this.addresseeOnline = addresseeOnline;
    }
    
    // Utility methods
    
    /**
     * Check if friendship is pending
     * @return true if status is pending
     */
    public boolean isPending() {
        return status == FriendshipStatus.PENDING;
    }
    
    /**
     * Check if friendship is accepted
     * @return true if status is accepted
     */
    public boolean isAccepted() {
        return status == FriendshipStatus.ACCEPTED;
    }
    
    /**
     * Check if friendship is blocked
     * @return true if status is blocked
     */
    public boolean isBlocked() {
        return status == FriendshipStatus.BLOCKED;
    }
    
    /**
     * Check if friendship is declined
     * @return true if status is declined
     */
    public boolean isDeclined() {
        return status == FriendshipStatus.DECLINED;
    }
    
    /**
     * Accept the friend request
     */
    public void accept() {
        this.status = FriendshipStatus.ACCEPTED;
        this.respondedAt = LocalDateTime.now();
    }
    
    /**
     * Decline the friend request
     */
    public void decline() {
        this.status = FriendshipStatus.DECLINED;
        this.respondedAt = LocalDateTime.now();
    }
    
    /**
     * Block the user
     */
    public void block() {
        this.status = FriendshipStatus.BLOCKED;
        this.respondedAt = LocalDateTime.now();
    }
    
    /**
     * Get the other user's ID (not the specified user)
     * @param userId The current user's ID
     * @return The other user's ID
     */
    public UUID getOtherUserId(UUID userId) {
        if (userId.equals(requesterId)) {
            return addresseeId;
        } else if (userId.equals(addresseeId)) {
            return requesterId;
        }
        return null;
    }
    
    /**
     * Get the other user's username
     * @param userId The current user's ID
     * @return The other user's username
     */
    public String getOtherUserUsername(UUID userId) {
        if (userId.equals(requesterId)) {
            return addresseeUsername;
        } else if (userId.equals(addresseeId)) {
            return requesterUsername;
        }
        return null;
    }
    
    /**
     * Get the other user's full name
     * @param userId The current user's ID
     * @return The other user's full name
     */
    public String getOtherUserFullName(UUID userId) {
        if (userId.equals(requesterId)) {
            return addresseeFullName;
        } else if (userId.equals(addresseeId)) {
            return requesterFullName;
        }
        return null;
    }
    
    /**
     * Get the other user's display name
     * @param userId The current user's ID
     * @return The other user's display name (full name or username)
     */
    public String getOtherUserDisplayName(UUID userId) {
        String fullName = getOtherUserFullName(userId);
        String username = getOtherUserUsername(userId);
        
        if (fullName != null && !fullName.trim().isEmpty()) {
            return fullName;
        } else if (username != null) {
            return username;
        } else {
            return "Unknown User";
        }
    }
    
    /**
     * Get the other user's profile picture
     * @param userId The current user's ID
     * @return The other user's profile picture URL
     */
    public String getOtherUserProfilePicture(UUID userId) {
        if (userId.equals(requesterId)) {
            return addresseeProfilePicture;
        } else if (userId.equals(addresseeId)) {
            return requesterProfilePicture;
        }
        return null;
    }
    
    /**
     * Check if the other user is online
     * @param userId The current user's ID
     * @return true if the other user is online
     */
    public boolean isOtherUserOnline(UUID userId) {
        if (userId.equals(requesterId)) {
            return addresseeOnline;
        } else if (userId.equals(addresseeId)) {
            return requesterOnline;
        }
        return false;
    }
    
    /**
     * Check if user is the requester
     * @param userId User ID to check
     * @return true if user is the requester
     */
    public boolean isRequester(UUID userId) {
        return requesterId != null && requesterId.equals(userId);
    }
    
    /**
     * Check if user is the addressee
     * @param userId User ID to check
     * @return true if user is the addressee
     */
    public boolean isAddressee(UUID userId) {
        return addresseeId != null && addresseeId.equals(userId);
    }
    
    /**
     * Check if user is involved in this friendship
     * @param userId User ID to check
     * @return true if user is either requester or addressee
     */
    public boolean involvesUser(UUID userId) {
        return isRequester(userId) || isAddressee(userId);
    }
    
    /**
     * Get requester display name
     * @return Requester display name
     */
    public String getRequesterDisplayName() {
        if (requesterFullName != null && !requesterFullName.trim().isEmpty()) {
            return requesterFullName;
        } else if (requesterUsername != null) {
            return requesterUsername;
        } else {
            return "Unknown User";
        }
    }
    
    /**
     * Get addressee display name
     * @return Addressee display name
     */
    public String getAddresseeDisplayName() {
        if (addresseeFullName != null && !addresseeFullName.trim().isEmpty()) {
            return addresseeFullName;
        } else if (addresseeUsername != null) {
            return addresseeUsername;
        } else {
            return "Unknown User";
        }
    }
    
    /**
     * Get status display text
     * @return Status as readable text
     */
    public String getStatusDisplayText() {
        switch (status) {
            case PENDING:
                return "Pending";
            case ACCEPTED:
                return "Friends";
            case BLOCKED:
                return "Blocked";
            case DECLINED:
                return "Declined";
            default:
                return "Unknown";
        }
    }
    
    /**
     * Get friendship summary from a user's perspective
     * @param userId The current user's ID
     * @return Summary string
     */
    public String getFriendshipSummary(UUID userId) {
        String otherUser = getOtherUserDisplayName(userId);
        String status = getStatusDisplayText();
        String onlineStatus = isOtherUserOnline(userId) ? " (Online)" : " (Offline)";
        
        if (isAccepted()) {
            return otherUser + onlineStatus;
        } else {
            return otherUser + " - " + status;
        }
    }
    
    /**
     * Check if friendship can be responded to by the user
     * @param userId User ID
     * @return true if user can respond (is addressee and status is pending)
     */
    public boolean canRespondTo(UUID userId) {
        return isAddressee(userId) && isPending();
    }
    
    /**
     * Validate friend data
     * @return true if friend data is valid
     */
    public boolean isValid() {
        return requesterId != null && 
               addresseeId != null && 
               !requesterId.equals(addresseeId) &&
               status != null;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Friend friend = (Friend) o;
        return Objects.equals(friendId, friend.friendId) ||
               (Objects.equals(requesterId, friend.requesterId) && 
                Objects.equals(addresseeId, friend.addresseeId)) ||
               (Objects.equals(requesterId, friend.addresseeId) && 
                Objects.equals(addresseeId, friend.requesterId));
    }
    
    @Override
    public int hashCode() {
        // Use a combination that's symmetric for both directions of friendship
        UUID smaller = requesterId.compareTo(addresseeId) < 0 ? requesterId : addresseeId;
        UUID larger = requesterId.compareTo(addresseeId) > 0 ? requesterId : addresseeId;
        return Objects.hash(smaller, larger);
    }
    
    @Override
    public String toString() {
        return "Friend{" +
                "friendId=" + friendId +
                ", requesterId=" + requesterId +
                ", addresseeId=" + addresseeId +
                ", status=" + status +
                ", requestedAt=" + requestedAt +
                ", respondedAt=" + respondedAt +
                '}';
    }
    
    /**
     * Builder pattern for Friend construction
     */
    public static class Builder {
        private Friend friend;
        
        public Builder() {
            friend = new Friend();
        }
        
        public Builder requester(UUID requesterId) {
            friend.requesterId = requesterId;
            return this;
        }
        
        public Builder addressee(UUID addresseeId) {
            friend.addresseeId = addresseeId;
            return this;
        }
        
        public Builder status(FriendshipStatus status) {
            friend.setStatus(status);
            return this;
        }
        
        public Builder requesterUsername(String username) {
            friend.requesterUsername = username;
            return this;
        }
        
        public Builder requesterFullName(String fullName) {
            friend.requesterFullName = fullName;
            return this;
        }
        
        public Builder addresseeUsername(String username) {
            friend.addresseeUsername = username;
            return this;
        }
        
        public Builder addresseeFullName(String fullName) {
            friend.addresseeFullName = fullName;
            return this;
        }
        
        public Friend build() {
            if (!friend.isValid()) {
                throw new IllegalStateException("Friend data is not valid");
            }
            return friend;
        }
    }
}