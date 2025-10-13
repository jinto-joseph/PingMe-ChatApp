package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Group Model Class for PingMe ChatApp
 * Represents a group chat entity
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class Group {
    
    private UUID groupId;
    private String groupName;
    private String description;
    private UUID creatorId;
    private String groupPictureUrl;
    private boolean isPrivate;
    private int maxMembers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields for display purposes (not stored in DB)
    private String creatorUsername;
    private String creatorFullName;
    private int currentMemberCount;
    private List<GroupMember> members;
    
    // Default constructor
    public Group() {
        this.groupId = UUID.randomUUID();
        this.isPrivate = false;
        this.maxMembers = 50;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.members = new ArrayList<>();
        this.currentMemberCount = 0;
    }
    
    // Constructor with essential fields
    public Group(String groupName, String description, UUID creatorId) {
        this();
        this.groupName = groupName;
        this.description = description;
        this.creatorId = creatorId;
    }
    
    // Constructor with all fields
    public Group(UUID groupId, String groupName, String description, UUID creatorId,
                 String groupPictureUrl, boolean isPrivate, int maxMembers,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.groupId = groupId;
        this.groupName = groupName;
        this.description = description;
        this.creatorId = creatorId;
        this.groupPictureUrl = groupPictureUrl;
        this.isPrivate = isPrivate;
        this.maxMembers = maxMembers;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.members = new ArrayList<>();
        this.currentMemberCount = 0;
    }
    
    // Getters and Setters
    
    public UUID getGroupId() {
        return groupId;
    }
    
    public void setGroupId(UUID groupId) {
        this.groupId = groupId;
    }
    
    public String getGroupName() {
        return groupName;
    }
    
    public void setGroupName(String groupName) {
        this.groupName = groupName;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }
    
    public UUID getCreatorId() {
        return creatorId;
    }
    
    public void setCreatorId(UUID creatorId) {
        this.creatorId = creatorId;
    }
    
    public String getGroupPictureUrl() {
        return groupPictureUrl;
    }
    
    public void setGroupPictureUrl(String groupPictureUrl) {
        this.groupPictureUrl = groupPictureUrl;
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean isPrivate() {
        return isPrivate;
    }
    
    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
        this.updatedAt = LocalDateTime.now();
    }
    
    public int getMaxMembers() {
        return maxMembers;
    }
    
    public void setMaxMembers(int maxMembers) {
        this.maxMembers = maxMembers;
        this.updatedAt = LocalDateTime.now();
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
    
    // Additional display fields
    
    public String getCreatorUsername() {
        return creatorUsername;
    }
    
    public void setCreatorUsername(String creatorUsername) {
        this.creatorUsername = creatorUsername;
    }
    
    public String getCreatorFullName() {
        return creatorFullName;
    }
    
    public void setCreatorFullName(String creatorFullName) {
        this.creatorFullName = creatorFullName;
    }
    
    public int getCurrentMemberCount() {
        return currentMemberCount;
    }
    
    public void setCurrentMemberCount(int currentMemberCount) {
        this.currentMemberCount = currentMemberCount;
    }
    
    public List<GroupMember> getMembers() {
        return members;
    }
    
    public void setMembers(List<GroupMember> members) {
        this.members = members != null ? members : new ArrayList<>();
        this.currentMemberCount = this.members.size();
    }
    
    // Utility methods
    
    /**
     * Check if group has a picture
     * @return true if group picture URL is not null and not empty
     */
    public boolean hasGroupPicture() {
        return groupPictureUrl != null && !groupPictureUrl.trim().isEmpty();
    }
    
    /**
     * Get creator display name
     * @return Creator display name
     */
    public String getCreatorDisplayName() {
        if (creatorFullName != null && !creatorFullName.trim().isEmpty()) {
            return creatorFullName;
        } else if (creatorUsername != null) {
            return creatorUsername;
        } else {
            return "Unknown";
        }
    }
    
    /**
     * Check if group is at maximum capacity
     * @return true if group is full
     */
    public boolean isFull() {
        return currentMemberCount >= maxMembers;
    }
    
    /**
     * Get available slots in the group
     * @return Number of available member slots
     */
    public int getAvailableSlots() {
        return Math.max(0, maxMembers - currentMemberCount);
    }
    
    /**
     * Check if user is a member of this group
     * @param userId User ID to check
     * @return true if user is a member
     */
    public boolean isMember(UUID userId) {
        return members.stream()
                .anyMatch(member -> member.getUserId().equals(userId) && member.isActive());
    }
    
    /**
     * Get member by user ID
     * @param userId User ID
     * @return GroupMember object or null if not found
     */
    public GroupMember getMember(UUID userId) {
        return members.stream()
                .filter(member -> member.getUserId().equals(userId) && member.isActive())
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Check if user is an admin of this group
     * @param userId User ID to check
     * @return true if user is an admin
     */
    public boolean isAdmin(UUID userId) {
        GroupMember member = getMember(userId);
        return member != null && member.getRole() == GroupMember.MemberRole.ADMIN;
    }
    
    /**
     * Check if user is the creator of this group
     * @param userId User ID to check
     * @return true if user is the creator
     */
    public boolean isCreator(UUID userId) {
        return creatorId != null && creatorId.equals(userId);
    }
    
    /**
     * Check if user is a moderator or admin
     * @param userId User ID to check
     * @return true if user has moderation privileges
     */
    public boolean canModerate(UUID userId) {
        if (isCreator(userId)) return true;
        
        GroupMember member = getMember(userId);
        return member != null && 
               (member.getRole() == GroupMember.MemberRole.ADMIN || 
                member.getRole() == GroupMember.MemberRole.MODERATOR);
    }
    
    /**
     * Add a member to the group (in-memory only, not persisted)
     * @param member GroupMember to add
     * @return true if added successfully
     */
    public boolean addMember(GroupMember member) {
        if (member != null && !isFull() && !isMember(member.getUserId())) {
            members.add(member);
            currentMemberCount++;
            return true;
        }
        return false;
    }
    
    /**
     * Remove a member from the group (in-memory only, not persisted)
     * @param userId User ID to remove
     * @return true if removed successfully
     */
    public boolean removeMember(UUID userId) {
        boolean removed = members.removeIf(member -> member.getUserId().equals(userId));
        if (removed) {
            currentMemberCount--;
        }
        return removed;
    }
    
    /**
     * Get list of admin members
     * @return List of admin GroupMembers
     */
    public List<GroupMember> getAdmins() {
        return members.stream()
                .filter(member -> member.isActive() && 
                        member.getRole() == GroupMember.MemberRole.ADMIN)
                .toList();
    }
    
    /**
     * Get group privacy status text
     * @return "Private" or "Public"
     */
    public String getPrivacyStatusText() {
        return isPrivate ? "Private" : "Public";
    }
    
    /**
     * Get group info summary
     * @return Summary string with member count and privacy
     */
    public String getGroupInfoSummary() {
        return String.format("%s • %d/%d members • %s", 
                groupName, currentMemberCount, maxMembers, getPrivacyStatusText());
    }
    
    /**
     * Validate group data
     * @return true if group data is valid
     */
    public boolean isValid() {
        return groupName != null && !groupName.trim().isEmpty() &&
               creatorId != null &&
               maxMembers > 0;
    }
    
    /**
     * Update the group's updated timestamp
     */
    public void touch() {
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Group group = (Group) o;
        return Objects.equals(groupId, group.groupId) &&
               Objects.equals(groupName, group.groupName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(groupId, groupName);
    }
    
    @Override
    public String toString() {
        return "Group{" +
                "groupId=" + groupId +
                ", groupName='" + groupName + '\'' +
                ", creatorId=" + creatorId +
                ", isPrivate=" + isPrivate +
                ", currentMemberCount=" + currentMemberCount +
                ", maxMembers=" + maxMembers +
                ", createdAt=" + createdAt +
                '}';
    }
    
    /**
     * Builder pattern for Group construction
     */
    public static class Builder {
        private Group group;
        
        public Builder() {
            group = new Group();
        }
        
        public Builder name(String groupName) {
            group.groupName = groupName;
            return this;
        }
        
        public Builder description(String description) {
            group.description = description;
            return this;
        }
        
        public Builder creator(UUID creatorId) {
            group.creatorId = creatorId;
            return this;
        }
        
        public Builder pictureUrl(String pictureUrl) {
            group.groupPictureUrl = pictureUrl;
            return this;
        }
        
        public Builder isPrivate(boolean isPrivate) {
            group.isPrivate = isPrivate;
            return this;
        }
        
        public Builder maxMembers(int maxMembers) {
            group.maxMembers = maxMembers;
            return this;
        }
        
        public Group build() {
            if (!group.isValid()) {
                throw new IllegalStateException("Group data is not valid");
            }
            return group;
        }
    }
}