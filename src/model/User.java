package model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * User Model Class for PingMe ChatApp
 * Represents a user entity with all user-related information
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class User {
    
    private UUID userId;
    private String username;
    private String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private String profilePictureUrl;
    private String bio;
    private boolean isOnline;
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Default constructor
    public User() {
        this.userId = UUID.randomUUID();
        this.isOnline = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.lastSeen = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public User(String username, String email, String passwordHash, 
                String firstName, String lastName) {
        this();
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
    }
    
    // Constructor with all fields
    public User(UUID userId, String username, String email, String passwordHash,
                String firstName, String lastName, String profilePictureUrl,
                String bio, boolean isOnline, LocalDateTime lastSeen,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.profilePictureUrl = profilePictureUrl;
        this.bio = bio;
        this.isOnline = isOnline;
        this.lastSeen = lastSeen;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }
    
    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }
    
    public String getBio() {
        return bio;
    }
    
    public void setBio(String bio) {
        this.bio = bio;
    }
    
    public boolean isOnline() {
        return isOnline;
    }
    
    public void setOnline(boolean online) {
        isOnline = online;
    }
    
    public LocalDateTime getLastSeen() {
        return lastSeen;
    }
    
    public void setLastSeen(LocalDateTime lastSeen) {
        this.lastSeen = lastSeen;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Utility methods
    
    /**
     * Get full name of the user
     * @return Full name (firstName + lastName)
     */
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        } else if (firstName != null) {
            return firstName;
        } else if (lastName != null) {
            return lastName;
        } else {
            return username;
        }
    }
    
    /**
     * Get display name (full name if available, otherwise username)
     * @return Display name
     */
    public String getDisplayName() {
        String fullName = getFullName();
        return fullName.equals(username) ? username : fullName;
    }
    
    /**
     * Check if user has a profile picture
     * @return true if profile picture URL is not null and not empty
     */
    public boolean hasProfilePicture() {
        return profilePictureUrl != null && !profilePictureUrl.trim().isEmpty();
    }
    
    /**
     * Get online status text
     * @return "Online" or "Last seen at [time]"
     */
    public String getOnlineStatusText() {
        if (isOnline) {
            return "Online";
        } else if (lastSeen != null) {
            return "Last seen at " + lastSeen.toString();
        } else {
            return "Offline";
        }
    }
    
    /**
     * Update the last seen timestamp to current time
     */
    public void updateLastSeen() {
        this.lastSeen = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Set user as online and update last seen
     */
    public void setOnlineStatus() {
        this.isOnline = true;
        updateLastSeen();
    }
    
    /**
     * Set user as offline and update last seen
     */
    public void setOfflineStatus() {
        this.isOnline = false;
        updateLastSeen();
    }
    
    /**
     * Validate user data
     * @return true if user data is valid
     */
    public boolean isValid() {
        return username != null && !username.trim().isEmpty() &&
               email != null && !email.trim().isEmpty() &&
               firstName != null && !firstName.trim().isEmpty() &&
               lastName != null && !lastName.trim().isEmpty() &&
               passwordHash != null && !passwordHash.trim().isEmpty();
    }
    
    /**
     * Create a safe copy of user (without sensitive data like password hash)
     * @return User object without password hash
     */
    public User createSafeCopy() {
        User safeCopy = new User();
        safeCopy.userId = this.userId;
        safeCopy.username = this.username;
        safeCopy.email = this.email;
        safeCopy.firstName = this.firstName;
        safeCopy.lastName = this.lastName;
        safeCopy.profilePictureUrl = this.profilePictureUrl;
        safeCopy.bio = this.bio;
        safeCopy.isOnline = this.isOnline;
        safeCopy.lastSeen = this.lastSeen;
        safeCopy.createdAt = this.createdAt;
        safeCopy.updatedAt = this.updatedAt;
        // Note: passwordHash is NOT copied for security
        return safeCopy;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId) &&
               Objects.equals(username, user.username) &&
               Objects.equals(email, user.email);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(userId, username, email);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", isOnline=" + isOnline +
                ", lastSeen=" + lastSeen +
                ", createdAt=" + createdAt +
                '}';
    }
    
    /**
     * Builder pattern for User construction
     */
    public static class Builder {
        private User user;
        
        public Builder() {
            user = new User();
        }
        
        public Builder username(String username) {
            user.username = username;
            return this;
        }
        
        public Builder email(String email) {
            user.email = email;
            return this;
        }
        
        public Builder passwordHash(String passwordHash) {
            user.passwordHash = passwordHash;
            return this;
        }
        
        public Builder firstName(String firstName) {
            user.firstName = firstName;
            return this;
        }
        
        public Builder lastName(String lastName) {
            user.lastName = lastName;
            return this;
        }
        
        public Builder profilePictureUrl(String profilePictureUrl) {
            user.profilePictureUrl = profilePictureUrl;
            return this;
        }
        
        public Builder bio(String bio) {
            user.bio = bio;
            return this;
        }
        
        public User build() {
            if (!user.isValid()) {
                throw new IllegalStateException("User data is not valid");
            }
            return user;
        }
    }
}