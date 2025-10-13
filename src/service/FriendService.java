package service;

import database.FriendDAO;
import database.UserDAO;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import model.Friend;
import model.User;

/**
 * Friend Service for PingMe ChatApp
 * Handles friend requests, friendships, and friend-related operations
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class FriendService {
    
    private FriendDAO friendDAO;
    private UserDAO userDAO;
    
    /**
     * Constructor
     */
    public FriendService() {
        this.friendDAO = new FriendDAO();
        this.userDAO = new UserDAO();
    }
    
    /**
     * Send a friend request
     * @param requesterId ID of user sending the request
     * @param addresseeId ID of user receiving the request
     * @return FriendResult with success status and message
     */
    public FriendResult sendFriendRequest(UUID requesterId, UUID addresseeId) {
        
        // Validate input
        if (requesterId == null || addresseeId == null) {
            return new FriendResult(false, "User IDs cannot be null", null);
        }
        
        if (requesterId.equals(addresseeId)) {
            return new FriendResult(false, "Cannot send friend request to yourself", null);
        }
        
        try {
            // Check if both users exist
            Optional<User> requester = userDAO.getUserById(requesterId);
            Optional<User> addressee = userDAO.getUserById(addresseeId);
            
            if (!requester.isPresent()) {
                return new FriendResult(false, "Requester user not found", null);
            }
            
            if (!addressee.isPresent()) {
                return new FriendResult(false, "Target user not found", null);
            }
            
            // Check if friendship already exists
            if (friendDAO.friendshipExists(requesterId, addresseeId)) {
                Optional<Friend> existingFriendship = friendDAO.getFriendshipBetweenUsers(requesterId, addresseeId);
                if (existingFriendship.isPresent()) {
                    Friend friendship = existingFriendship.get();
                    switch (friendship.getStatus()) {
                        case PENDING:
                            if (friendship.isRequester(requesterId)) {
                                return new FriendResult(false, "Friend request already sent", null);
                            } else {
                                return new FriendResult(false, "You have a pending friend request from this user", null);
                            }
                        case ACCEPTED:
                            return new FriendResult(false, "You are already friends", null);
                        case BLOCKED:
                            return new FriendResult(false, "Cannot send friend request to this user", null);
                        case DECLINED:
                            // Allow sending new request after decline
                            break;
                    }
                }
            }
            
            // Send friend request
            boolean sent = friendDAO.sendFriendRequest(requesterId, addresseeId);
            if (sent) {
                return new FriendResult(true, "Friend request sent successfully", null);
            } else {
                return new FriendResult(false, "Failed to send friend request", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error sending friend request: " + e.getMessage());
            return new FriendResult(false, "Failed to send friend request due to system error", null);
        }
    }
    
    /**
     * Accept a friend request
     * @param friendId Friend relationship ID
     * @param userId User ID (must be the addressee)
     * @return FriendResult with success status and message
     */
    public FriendResult acceptFriendRequest(UUID friendId, UUID userId) {
        
        try {
            // Get friend request
            Optional<Friend> friendOpt = friendDAO.getFriendById(friendId);
            if (!friendOpt.isPresent()) {
                return new FriendResult(false, "Friend request not found", null);
            }
            
            Friend friendship = friendOpt.get();
            
            // Verify user is the addressee
            if (!friendship.isAddressee(userId)) {
                return new FriendResult(false, "You can only accept requests sent to you", null);
            }
            
            // Check if request is still pending
            if (!friendship.isPending()) {
                return new FriendResult(false, "Friend request is no longer pending", null);
            }
            
            // Accept the request
            boolean accepted = friendDAO.acceptFriendRequest(friendId);
            if (accepted) {
                return new FriendResult(true, "Friend request accepted", friendship);
            } else {
                return new FriendResult(false, "Failed to accept friend request", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error accepting friend request: " + e.getMessage());
            return new FriendResult(false, "Failed to accept friend request due to system error", null);
        }
    }
    
    /**
     * Decline a friend request
     * @param friendId Friend relationship ID
     * @param userId User ID (must be the addressee)
     * @return FriendResult with success status and message
     */
    public FriendResult declineFriendRequest(UUID friendId, UUID userId) {
        
        try {
            // Get friend request
            Optional<Friend> friendOpt = friendDAO.getFriendById(friendId);
            if (!friendOpt.isPresent()) {
                return new FriendResult(false, "Friend request not found", null);
            }
            
            Friend friendship = friendOpt.get();
            
            // Verify user is the addressee
            if (!friendship.isAddressee(userId)) {
                return new FriendResult(false, "You can only decline requests sent to you", null);
            }
            
            // Check if request is still pending
            if (!friendship.isPending()) {
                return new FriendResult(false, "Friend request is no longer pending", null);
            }
            
            // Decline the request
            boolean declined = friendDAO.declineFriendRequest(friendId);
            if (declined) {
                return new FriendResult(true, "Friend request declined", null);
            } else {
                return new FriendResult(false, "Failed to decline friend request", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error declining friend request: " + e.getMessage());
            return new FriendResult(false, "Failed to decline friend request due to system error", null);
        }
    }
    
    /**
     * Block a user
     * @param friendId Friend relationship ID
     * @param userId User ID
     * @return FriendResult with success status and message
     */
    public FriendResult blockUser(UUID friendId, UUID userId) {
        
        try {
            // Get friendship
            Optional<Friend> friendOpt = friendDAO.getFriendById(friendId);
            if (!friendOpt.isPresent()) {
                return new FriendResult(false, "Friendship not found", null);
            }
            
            Friend friendship = friendOpt.get();
            
            // Verify user is involved in the friendship
            if (!friendship.involvesUser(userId)) {
                return new FriendResult(false, "You are not involved in this friendship", null);
            }
            
            // Block the user
            boolean blocked = friendDAO.blockUser(friendId);
            if (blocked) {
                return new FriendResult(true, "User blocked successfully", null);
            } else {
                return new FriendResult(false, "Failed to block user", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error blocking user: " + e.getMessage());
            return new FriendResult(false, "Failed to block user due to system error", null);
        }
    }
    
    /**
     * Remove a friendship
     * @param friendId Friend relationship ID
     * @param userId User ID
     * @return FriendResult with success status and message
     */
    public FriendResult removeFriend(UUID friendId, UUID userId) {
        
        try {
            // Get friendship
            Optional<Friend> friendOpt = friendDAO.getFriendById(friendId);
            if (!friendOpt.isPresent()) {
                return new FriendResult(false, "Friendship not found", null);
            }
            
            Friend friendship = friendOpt.get();
            
            // Verify user is involved in the friendship
            if (!friendship.involvesUser(userId)) {
                return new FriendResult(false, "You are not involved in this friendship", null);
            }
            
            // Remove friendship
            boolean removed = friendDAO.removeFriendship(friendId);
            if (removed) {
                return new FriendResult(true, "Friend removed successfully", null);
            } else {
                return new FriendResult(false, "Failed to remove friend", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error removing friend: " + e.getMessage());
            return new FriendResult(false, "Failed to remove friend due to system error", null);
        }
    }
    
    /**
     * Get user's friends list
     * @param userId User ID
     * @return List of Friend objects
     */
    public List<Friend> getFriends(UUID userId) {
        try {
            return friendDAO.getUserFriends(userId);
        } catch (Exception e) {
            System.err.println("Error getting friends: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get pending friend requests (received by user)
     * @param userId User ID
     * @return List of pending Friend requests
     */
    public List<Friend> getPendingFriendRequests(UUID userId) {
        try {
            return friendDAO.getPendingFriendRequests(userId);
        } catch (Exception e) {
            System.err.println("Error getting pending friend requests: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get sent friend requests (sent by user)
     * @param userId User ID
     * @return List of sent Friend requests
     */
    public List<Friend> getSentFriendRequests(UUID userId) {
        try {
            return friendDAO.getSentFriendRequests(userId);
        } catch (Exception e) {
            System.err.println("Error getting sent friend requests: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Search for friends by name or username
     * @param userId User ID
     * @param query Search query
     * @return List of matching friends
     */
    public List<Friend> searchFriends(UUID userId, String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        
        try {
            return friendDAO.searchFriends(userId, query.trim(), 20); // Limit to 20 results
        } catch (Exception e) {
            System.err.println("Error searching friends: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get friends count for a user
     * @param userId User ID
     * @return Number of friends
     */
    public int getFriendsCount(UUID userId) {
        try {
            return friendDAO.getFriendsCount(userId);
        } catch (Exception e) {
            System.err.println("Error getting friends count: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Get pending requests count for a user
     * @param userId User ID
     * @return Number of pending friend requests
     */
    public int getPendingRequestsCount(UUID userId) {
        try {
            return friendDAO.getPendingRequestsCount(userId);
        } catch (Exception e) {
            System.err.println("Error getting pending requests count: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Check friendship status between two users
     * @param user1Id First user ID
     * @param user2Id Second user ID
     * @return FriendshipStatus enum or null if no relationship
     */
    public Friend.FriendshipStatus getFriendshipStatus(UUID user1Id, UUID user2Id) {
        try {
            Optional<Friend> friendship = friendDAO.getFriendshipBetweenUsers(user1Id, user2Id);
            return friendship.map(Friend::getStatus).orElse(null);
        } catch (Exception e) {
            System.err.println("Error getting friendship status: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Get online friends for a user
     * @param userId User ID
     * @return List of online friends
     */
    public List<Friend> getOnlineFriends(UUID userId) {
        try {
            return friendDAO.getUserFriends(userId).stream()
                    .filter(friend -> friend.isOtherUserOnline(userId))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("Error getting online friends: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get friend suggestions for a user (users not yet friends)
     * @param userId User ID
     * @param limit Maximum number of suggestions
     * @return List of suggested users
     */
    public List<User> getFriendSuggestions(UUID userId, int limit) {
        try {
            // Get all users except the current user and existing friends
            List<User> allUsers = userDAO.getAllUsers();
            List<Friend> friends = friendDAO.getUserFriends(userId);
            
            // Extract friend user IDs
            List<UUID> friendIds = friends.stream()
                    .map(friend -> friend.getOtherUserId(userId))
                    .collect(Collectors.toList());
            
            // Filter out current user and existing friends
            return allUsers.stream()
                    .filter(user -> !user.getUserId().equals(userId))
                    .filter(user -> !friendIds.contains(user.getUserId()))
                    .filter(user -> !friendDAO.friendshipExists(userId, user.getUserId()))
                    .limit(limit)
                    .collect(Collectors.toList());
            
        } catch (Exception e) {
            System.err.println("Error getting friend suggestions: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Cancel a sent friend request
     * @param friendId Friend relationship ID
     * @param userId User ID (must be the requester)
     * @return FriendResult with success status and message
     */
    public FriendResult cancelFriendRequest(UUID friendId, UUID userId) {
        
        try {
            // Get friend request
            Optional<Friend> friendOpt = friendDAO.getFriendById(friendId);
            if (!friendOpt.isPresent()) {
                return new FriendResult(false, "Friend request not found", null);
            }
            
            Friend friendship = friendOpt.get();
            
            // Verify user is the requester
            if (!friendship.isRequester(userId)) {
                return new FriendResult(false, "You can only cancel requests you sent", null);
            }
            
            // Check if request is still pending
            if (!friendship.isPending()) {
                return new FriendResult(false, "Friend request is no longer pending", null);
            }
            
            // Remove the request
            boolean cancelled = friendDAO.removeFriendship(friendId);
            if (cancelled) {
                return new FriendResult(true, "Friend request cancelled", null);
            } else {
                return new FriendResult(false, "Failed to cancel friend request", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error cancelling friend request: " + e.getMessage());
            return new FriendResult(false, "Failed to cancel friend request due to system error", null);
        }
    }
    
    /**
     * Get comprehensive friend statistics for a user
     * @param userId User ID
     * @return FriendStats object with various statistics
     */
    public FriendStats getFriendStats(UUID userId) {
        try {
            int friendsCount = getFriendsCount(userId);
            int pendingRequestsCount = getPendingRequestsCount(userId);
            int sentRequestsCount = getSentFriendRequests(userId).size();
            int onlineFriendsCount = getOnlineFriends(userId).size();
            
            return new FriendStats(friendsCount, pendingRequestsCount, sentRequestsCount, onlineFriendsCount);
            
        } catch (Exception e) {
            System.err.println("Error getting friend stats: " + e.getMessage());
            return new FriendStats(0, 0, 0, 0);
        }
    }
    
    /**
     * FriendResult inner class for returning friend operation results
     */
    public static class FriendResult {
        private boolean success;
        private String message;
        private Friend friendship;
        
        public FriendResult(boolean success, String message, Friend friendship) {
            this.success = success;
            this.message = message;
            this.friendship = friendship;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public Friend getFriendship() {
            return friendship;
        }
        
        @Override
        public String toString() {
            return "FriendResult{" +
                    "success=" + success +
                    ", message='" + message + '\'' +
                    ", friendship=" + (friendship != null ? friendship.getFriendId() : "null") +
                    '}';
        }
    }
    
    /**
     * FriendStats inner class for friend statistics
     */
    public static class FriendStats {
        private int friendsCount;
        private int pendingRequestsCount;
        private int sentRequestsCount;
        private int onlineFriendsCount;
        
        public FriendStats(int friendsCount, int pendingRequestsCount, int sentRequestsCount, int onlineFriendsCount) {
            this.friendsCount = friendsCount;
            this.pendingRequestsCount = pendingRequestsCount;
            this.sentRequestsCount = sentRequestsCount;
            this.onlineFriendsCount = onlineFriendsCount;
        }
        
        public int getFriendsCount() {
            return friendsCount;
        }
        
        public int getPendingRequestsCount() {
            return pendingRequestsCount;
        }
        
        public int getSentRequestsCount() {
            return sentRequestsCount;
        }
        
        public int getOnlineFriendsCount() {
            return onlineFriendsCount;
        }
        
        @Override
        public String toString() {
            return "FriendStats{" +
                    "friendsCount=" + friendsCount +
                    ", pendingRequestsCount=" + pendingRequestsCount +
                    ", sentRequestsCount=" + sentRequestsCount +
                    ", onlineFriendsCount=" + onlineFriendsCount +
                    '}';
        }
    }
}