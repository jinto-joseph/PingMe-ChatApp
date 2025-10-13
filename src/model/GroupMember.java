package model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * GroupMember Model Class for PingMe ChatApp
 * Represents a member of a group chat
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class GroupMember {
    
    // Member roles enumeration
    public enum MemberRole {
        ADMIN, MODERATOR, MEMBER
    }
    
    private UUID memberId;
    private UUID groupId;
    private UUID userId;
    private MemberRole role;
    private LocalDateTime joinedAt;
    private boolean isActive;
    
    // Additional fields for display purposes (not stored in DB)
    private String username;
    private String fullName;
    private String profilePictureUrl;
    private boolean isOnline;
    private LocalDateTime lastSeen;
    
    // Default constructor
    public GroupMember() {
        this.memberId = UUID.randomUUID();
        this.role = MemberRole.MEMBER;
        this.joinedAt = LocalDateTime.now();
        this.isActive = true;
    }
    
    // Constructor with essential fields
    public GroupMember(UUID groupId, UUID userId) {
        this();
        this.groupId = groupId;
        this.userId = userId;
    }
    
    // Constructor with role
    public GroupMember(UUID groupId, UUID userId, MemberRole role) {
        this(groupId, userId);
        this.role = role;
    }
    
    // Constructor with all fields
    public GroupMember(UUID memberId, UUID groupId, UUID userId, MemberRole role,
                       LocalDateTime joinedAt, boolean isActive) {
        this.memberId = memberId;
        this.groupId = groupId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = joinedAt;
        this.isActive = isActive;
    }
    
    // Getters and Setters
    
    public UUID getMemberId() {
        return memberId;
    }
    
    public void setMemberId(UUID memberId) {
        this.memberId = memberId;
    }
    
    public UUID getGroupId() {
        return groupId;
    }
    
    public void setGroupId(UUID groupId) {
        this.groupId = groupId;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public MemberRole getRole() {
        return role;
    }
    
    public void setRole(MemberRole role) {
        this.role = role;
    }
    
    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
    
    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    // Additional display fields
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }
    
    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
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
    
    // Utility methods
    
    /**
     * Get display name for the member
     * @return Display name (full name if available, otherwise username)
     */
    public String getDisplayName() {
        if (fullName != null && !fullName.trim().isEmpty()) {
            return fullName;
        } else if (username != null) {
            return username;
        } else {
            return "Unknown Member";
        }
    }
    
    /**
     * Get role display text
     * @return Role as string
     */
    public String getRoleDisplayText() {
        return role.name().toLowerCase();
    }
    
    /**
     * Get role display text with capitalization
     * @return Capitalized role string
     */
    public String getRoleDisplayTextCapitalized() {
        String roleText = role.name().toLowerCase();
        return roleText.substring(0, 1).toUpperCase() + roleText.substring(1);
    }
    
    /**
     * Check if member is an admin
     * @return true if member is an admin
     */
    public boolean isAdmin() {
        return role == MemberRole.ADMIN;
    }
    
    /**
     * Check if member is a moderator
     * @return true if member is a moderator
     */
    public boolean isModerator() {
        return role == MemberRole.MODERATOR;
    }
    
    /**
     * Check if member is a regular member
     * @return true if member is a regular member
     */
    public boolean isRegularMember() {
        return role == MemberRole.MEMBER;
    }
    
    /**
     * Check if member has moderation privileges
     * @return true if member is admin or moderator
     */
    public boolean canModerate() {
        return role == MemberRole.ADMIN || role == MemberRole.MODERATOR;
    }
    
    /**
     * Check if member has admin privileges
     * @return true if member is admin
     */
    public boolean hasAdminPrivileges() {
        return role == MemberRole.ADMIN;
    }
    
    /**
     * Get online status text
     * @return "Online" or "Last seen at [time]" or "Offline"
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
     * Check if member has a profile picture
     * @return true if profile picture URL is not null and not empty
     */
    public boolean hasProfilePicture() {
        return profilePictureUrl != null && !profilePictureUrl.trim().isEmpty();
    }
    
    /**
     * Promote member to the next role level
     * @return true if promotion was successful
     */
    public boolean promote() {
        switch (role) {
            case MEMBER:
                role = MemberRole.MODERATOR;
                return true;
            case MODERATOR:
                role = MemberRole.ADMIN;
                return true;
            case ADMIN:
                return false; // Already at highest level
            default:
                return false;
        }
    }
    
    /**
     * Demote member to the previous role level
     * @return true if demotion was successful
     */
    public boolean demote() {
        switch (role) {
            case ADMIN:
                role = MemberRole.MODERATOR;
                return true;
            case MODERATOR:
                role = MemberRole.MEMBER;
                return true;
            case MEMBER:
                return false; // Already at lowest level
            default:
                return false;
        }
    }
    
    /**
     * Set member as admin
     */
    public void makeAdmin() {
        this.role = MemberRole.ADMIN;
    }
    
    /**
     * Set member as moderator
     */
    public void makeModerator() {
        this.role = MemberRole.MODERATOR;
    }
    
    /**
     * Set member as regular member
     */
    public void makeRegularMember() {
        this.role = MemberRole.MEMBER;
    }
    
    /**
     * Deactivate member (remove from group)
     */
    public void deactivate() {
        this.isActive = false;
    }
    
    /**
     * Reactivate member
     */
    public void reactivate() {
        this.isActive = true;
    }
    
    /**
     * Get member info summary
     * @return Summary string with name and role
     */
    public String getMemberInfoSummary() {
        String status = isOnline ? " (Online)" : "";
        return String.format("%s - %s%s", getDisplayName(), getRoleDisplayTextCapitalized(), status);
    }
    
    /**
     * Validate group member data
     * @return true if member data is valid
     */
    public boolean isValid() {
        return groupId != null && userId != null && role != null;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GroupMember that = (GroupMember) o;
        return Objects.equals(memberId, that.memberId) &&
               Objects.equals(groupId, that.groupId) &&
               Objects.equals(userId, that.userId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(memberId, groupId, userId);
    }
    
    @Override
    public String toString() {
        return "GroupMember{" +
                "memberId=" + memberId +
                ", groupId=" + groupId +
                ", userId=" + userId +
                ", role=" + role +
                ", isActive=" + isActive +
                ", joinedAt=" + joinedAt +
                '}';
    }
    
    /**
     * Builder pattern for GroupMember construction
     */
    public static class Builder {
        private GroupMember member;
        
        public Builder() {
            member = new GroupMember();
        }
        
        public Builder groupId(UUID groupId) {
            member.groupId = groupId;
            return this;
        }
        
        public Builder userId(UUID userId) {
            member.userId = userId;
            return this;
        }
        
        public Builder role(MemberRole role) {
            member.role = role;
            return this;
        }
        
        public Builder username(String username) {
            member.username = username;
            return this;
        }
        
        public Builder fullName(String fullName) {
            member.fullName = fullName;
            return this;
        }
        
        public Builder profilePictureUrl(String profilePictureUrl) {
            member.profilePictureUrl = profilePictureUrl;
            return this;
        }
        
        public Builder isOnline(boolean isOnline) {
            member.isOnline = isOnline;
            return this;
        }
        
        public GroupMember build() {
            if (!member.isValid()) {
                throw new IllegalStateException("GroupMember data is not valid");
            }
            return member;
        }
    }
}