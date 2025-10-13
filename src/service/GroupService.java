package service;

import database.GroupDAO;
import database.UserDAO;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.Group;
import model.GroupMember;
import model.User;

/**
 * Group Service for PingMe ChatApp
 * Handles group creation, management, and member operations
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class GroupService {
    
    private GroupDAO groupDAO;
    private UserDAO userDAO;
    
    /**
     * Constructor
     */
    public GroupService() {
        this.groupDAO = new GroupDAO();
        this.userDAO = new UserDAO();
    }
    
    /**
     * Create a new group
     * @param creatorId Creator user ID
     * @param groupName Group name
     * @param description Group description
     * @param isPrivate Whether group is private
     * @param maxMembers Maximum number of members
     * @return GroupResult with success status and group data
     */
    public GroupResult createGroup(UUID creatorId, String groupName, String description, 
                                 boolean isPrivate, int maxMembers) {
        
        // Validate input
        GroupResult validation = validateGroupInput(creatorId, groupName, maxMembers);
        if (!validation.isSuccess()) {
            return validation;
        }
        
        try {
            // Check if creator exists
            Optional<User> creator = userDAO.getUserById(creatorId);
            if (!creator.isPresent()) {
                return new GroupResult(false, "Creator user not found", null);
            }
            
            // Create group
            Group group = new Group.Builder()
                .name(groupName.trim())
                .description(description != null ? description.trim() : null)
                .creator(creatorId)
                .isPrivate(isPrivate)
                .maxMembers(maxMembers)
                .build();
            
            // Save to database
            boolean created = groupDAO.createGroup(group);
            if (created) {
                // Get the created group with complete data
                Optional<Group> createdGroup = groupDAO.getGroupById(group.getGroupId());
                return new GroupResult(true, "Group created successfully", createdGroup.orElse(group));
            } else {
                return new GroupResult(false, "Failed to create group", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error creating group: " + e.getMessage());
            return new GroupResult(false, "Failed to create group due to system error", null);
        }
    }
    
    /**
     * Get group by ID
     * @param groupId Group ID
     * @return GroupResult with group data
     */
    public GroupResult getGroup(UUID groupId) {
        try {
            Optional<Group> group = groupDAO.getGroupById(groupId);
            if (group.isPresent()) {
                return new GroupResult(true, "Group found", group.get());
            } else {
                return new GroupResult(false, "Group not found", null);
            }
        } catch (Exception e) {
            System.err.println("Error getting group: " + e.getMessage());
            return new GroupResult(false, "Failed to get group due to system error", null);
        }
    }
    
    /**
     * Update group information
     * @param groupId Group ID
     * @param userId User ID (must be admin or creator)
     * @param groupName New group name
     * @param description New description
     * @param isPrivate New privacy setting
     * @param maxMembers New max members
     * @return GroupResult with success status
     */
    public GroupResult updateGroup(UUID groupId, UUID userId, String groupName, String description, 
                                 boolean isPrivate, int maxMembers) {
        
        // Validate input
        GroupResult validation = validateGroupInput(null, groupName, maxMembers);
        if (!validation.isSuccess()) {
            return validation;
        }
        
        try {
            // Get existing group
            Optional<Group> groupOpt = groupDAO.getGroupById(groupId);
            if (!groupOpt.isPresent()) {
                return new GroupResult(false, "Group not found", null);
            }
            
            Group group = groupOpt.get();
            
            // Check if user has permission to update
            if (!canModerateGroup(groupId, userId)) {
                return new GroupResult(false, "You don't have permission to update this group", null);
            }
            
            // Check if reducing max members would exceed current member count
            int currentMemberCount = groupDAO.getMemberCount(groupId);
            if (maxMembers < currentMemberCount) {
                return new GroupResult(false, 
                    "Cannot reduce max members below current member count (" + currentMemberCount + ")", null);
            }
            
            // Update group data
            group.setGroupName(groupName.trim());
            group.setDescription(description != null ? description.trim() : null);
            group.setPrivate(isPrivate);
            group.setMaxMembers(maxMembers);
            
            // Save changes
            boolean updated = groupDAO.updateGroup(group);
            if (updated) {
                return new GroupResult(true, "Group updated successfully", group);
            } else {
                return new GroupResult(false, "Failed to update group", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error updating group: " + e.getMessage());
            return new GroupResult(false, "Failed to update group due to system error", null);
        }
    }
    
    /**
     * Delete a group (only by creator)
     * @param groupId Group ID
     * @param userId User ID (must be creator)
     * @return GroupResult with success status
     */
    public GroupResult deleteGroup(UUID groupId, UUID userId) {
        
        try {
            // Get group to verify creator
            Optional<Group> groupOpt = groupDAO.getGroupById(groupId);
            if (!groupOpt.isPresent()) {
                return new GroupResult(false, "Group not found", null);
            }
            
            Group group = groupOpt.get();
            
            // Check if user is creator
            if (!group.isCreator(userId)) {
                return new GroupResult(false, "Only the group creator can delete the group", null);
            }
            
            // Delete group
            boolean deleted = groupDAO.deleteGroup(groupId, userId);
            if (deleted) {
                return new GroupResult(true, "Group deleted successfully", null);
            } else {
                return new GroupResult(false, "Failed to delete group", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error deleting group: " + e.getMessage());
            return new GroupResult(false, "Failed to delete group due to system error", null);
        }
    }
    
    /**
     * Add member to group
     * @param groupId Group ID
     * @param userId User ID to add
     * @param addedBy User ID of who is adding (must be admin/moderator)
     * @param role Initial role for new member
     * @return GroupResult with success status
     */
    public GroupResult addMember(UUID groupId, UUID userId, UUID addedBy, GroupMember.MemberRole role) {
        
        try {
            // Get group
            Optional<Group> groupOpt = groupDAO.getGroupById(groupId);
            if (!groupOpt.isPresent()) {
                return new GroupResult(false, "Group not found", null);
            }
            
            Group group = groupOpt.get();
            
            // Check if user adding has permission (unless self-joining public group)
            if (!addedBy.equals(userId) && !canModerateGroup(groupId, addedBy)) {
                return new GroupResult(false, "You don't have permission to add members", null);
            }
            
            // Check if group is private and user is not self-joining with permission
            if (group.isPrivate() && !addedBy.equals(userId) && !canModerateGroup(groupId, addedBy)) {
                return new GroupResult(false, "Cannot add members to private group", null);
            }
            
            // Check if user to add exists
            Optional<User> user = userDAO.getUserById(userId);
            if (!user.isPresent()) {
                return new GroupResult(false, "User to add not found", null);
            }
            
            // Check if user is already a member
            if (groupDAO.isUserInGroup(groupId, userId)) {
                return new GroupResult(false, "User is already a member of this group", null);
            }
            
            // Check if group is full
            if (group.isFull()) {
                return new GroupResult(false, "Group is full", null);
            }
            
            // Only admins can add other admins
            if (role == GroupMember.MemberRole.ADMIN && !isGroupAdmin(groupId, addedBy)) {
                role = GroupMember.MemberRole.MEMBER;
            }
            
            // Create group member
            GroupMember member = new GroupMember.Builder()
                .groupId(groupId)
                .userId(userId)
                .role(role)
                .build();
            
            // Add to database
            boolean added = groupDAO.addGroupMember(member);
            if (added) {
                return new GroupResult(true, "Member added successfully", null);
            } else {
                return new GroupResult(false, "Failed to add member", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error adding group member: " + e.getMessage());
            return new GroupResult(false, "Failed to add member due to system error", null);
        }
    }
    
    /**
     * Remove member from group
     * @param groupId Group ID
     * @param userId User ID to remove
     * @param removedBy User ID of who is removing
     * @return GroupResult with success status
     */
    public GroupResult removeMember(UUID groupId, UUID userId, UUID removedBy) {
        
        try {
            // Get group
            Optional<Group> groupOpt = groupDAO.getGroupById(groupId);
            if (!groupOpt.isPresent()) {
                return new GroupResult(false, "Group not found", null);
            }
            
            Group group = groupOpt.get();
            
            // Check permissions
            boolean canRemove = userId.equals(removedBy) || // Self-removal
                               canModerateGroup(groupId, removedBy); // Admin/moderator removal
            
            if (!canRemove) {
                return new GroupResult(false, "You don't have permission to remove this member", null);
            }
            
            // Cannot remove group creator
            if (group.isCreator(userId)) {
                return new GroupResult(false, "Cannot remove group creator", null);
            }
            
            // Check if user is member
            if (!groupDAO.isUserInGroup(groupId, userId)) {
                return new GroupResult(false, "User is not a member of this group", null);
            }
            
            // Remove member
            boolean removed = groupDAO.removeGroupMember(groupId, userId);
            if (removed) {
                String message = userId.equals(removedBy) ? "Left group successfully" : "Member removed successfully";
                return new GroupResult(true, message, null);
            } else {
                return new GroupResult(false, "Failed to remove member", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error removing group member: " + e.getMessage());
            return new GroupResult(false, "Failed to remove member due to system error", null);
        }
    }
    
    /**
     * Update member role
     * @param groupId Group ID
     * @param userId User ID whose role to update
     * @param newRole New role
     * @param updatedBy User ID of who is updating (must be admin)
     * @return GroupResult with success status
     */
    public GroupResult updateMemberRole(UUID groupId, UUID userId, GroupMember.MemberRole newRole, UUID updatedBy) {
        
        try {
            // Check if updater is admin
            if (!isGroupAdmin(groupId, updatedBy)) {
                return new GroupResult(false, "Only admins can change member roles", null);
            }
            
            // Cannot change creator's role
            Optional<Group> groupOpt = groupDAO.getGroupById(groupId);
            if (groupOpt.isPresent() && groupOpt.get().isCreator(userId)) {
                return new GroupResult(false, "Cannot change group creator's role", null);
            }
            
            // Check if user is member
            if (!groupDAO.isUserInGroup(groupId, userId)) {
                return new GroupResult(false, "User is not a member of this group", null);
            }
            
            // Update role
            boolean updated = groupDAO.updateMemberRole(groupId, userId, newRole);
            if (updated) {
                return new GroupResult(true, "Member role updated successfully", null);
            } else {
                return new GroupResult(false, "Failed to update member role", null);
            }
            
        } catch (Exception e) {
            System.err.println("Error updating member role: " + e.getMessage());
            return new GroupResult(false, "Failed to update member role due to system error", null);
        }
    }
    
    /**
     * Get group members
     * @param groupId Group ID
     * @return List of GroupMember objects
     */
    public List<GroupMember> getGroupMembers(UUID groupId) {
        try {
            return groupDAO.getGroupMembers(groupId);
        } catch (Exception e) {
            System.err.println("Error getting group members: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get groups for a user
     * @param userId User ID
     * @return List of groups the user is a member of
     */
    public List<Group> getUserGroups(UUID userId) {
        try {
            return groupDAO.getUserGroups(userId);
        } catch (Exception e) {
            System.err.println("Error getting user groups: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Search public groups
     * @param query Search query
     * @param limit Maximum results
     * @return List of matching public groups
     */
    public List<Group> searchGroups(String query, int limit) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        
        try {
            return groupDAO.searchGroups(query.trim(), Math.min(limit, 50)); // Max 50 results
        } catch (Exception e) {
            System.err.println("Error searching groups: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Join a public group
     * @param groupId Group ID
     * @param userId User ID
     * @return GroupResult with success status
     */
    public GroupResult joinGroup(UUID groupId, UUID userId) {
        
        try {
            // Get group
            Optional<Group> groupOpt = groupDAO.getGroupById(groupId);
            if (!groupOpt.isPresent()) {
                return new GroupResult(false, "Group not found", null);
            }
            
            Group group = groupOpt.get();
            
            // Check if group is public
            if (group.isPrivate()) {
                return new GroupResult(false, "Cannot join private group without invitation", null);
            }
            
            // Add as regular member
            return addMember(groupId, userId, userId, GroupMember.MemberRole.MEMBER);
            
        } catch (Exception e) {
            System.err.println("Error joining group: " + e.getMessage());
            return new GroupResult(false, "Failed to join group due to system error", null);
        }
    }
    
    /**
     * Leave a group
     * @param groupId Group ID
     * @param userId User ID
     * @return GroupResult with success status
     */
    public GroupResult leaveGroup(UUID groupId, UUID userId) {
        return removeMember(groupId, userId, userId);
    }
    
    /**
     * Check if user can moderate group (is admin or moderator)
     * @param groupId Group ID
     * @param userId User ID
     * @return true if user can moderate
     */
    public boolean canModerateGroup(UUID groupId, UUID userId) {
        try {
            Optional<GroupMember> member = groupDAO.getGroupMember(groupId, userId);
            return member.isPresent() && member.get().canModerate();
        } catch (Exception e) {
            System.err.println("Error checking moderation permission: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if user is admin of group
     * @param groupId Group ID
     * @param userId User ID
     * @return true if user is admin
     */
    public boolean isGroupAdmin(UUID groupId, UUID userId) {
        try {
            Optional<GroupMember> member = groupDAO.getGroupMember(groupId, userId);
            return member.isPresent() && member.get().isAdmin();
        } catch (Exception e) {
            System.err.println("Error checking admin status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get group statistics
     * @param groupId Group ID
     * @return GroupStats object
     */
    public GroupStats getGroupStats(UUID groupId) {
        try {
            Optional<Group> groupOpt = groupDAO.getGroupById(groupId);
            if (!groupOpt.isPresent()) {
                return null;
            }
            
            Group group = groupOpt.get();
            List<GroupMember> members = groupDAO.getGroupMembers(groupId);
            
            int totalMembers = members.size();
            long onlineMembers = members.stream().filter(GroupMember::isOnline).count();
            long admins = members.stream().filter(GroupMember::isAdmin).count();
            long moderators = members.stream().filter(GroupMember::isModerator).count();
            
            return new GroupStats(totalMembers, (int)onlineMembers, (int)admins, (int)moderators, 
                                group.getMaxMembers(), group.getAvailableSlots());
            
        } catch (Exception e) {
            System.err.println("Error getting group stats: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Validate group input
     * @param creatorId Creator ID (can be null for updates)
     * @param groupName Group name
     * @param maxMembers Maximum members
     * @return GroupResult with validation result
     */
    private GroupResult validateGroupInput(UUID creatorId, String groupName, int maxMembers) {
        
        if (groupName == null || groupName.trim().isEmpty()) {
            return new GroupResult(false, "Group name is required", null);
        }
        
        if (groupName.trim().length() > 100) {
            return new GroupResult(false, "Group name cannot exceed 100 characters", null);
        }
        
        if (maxMembers < 2 || maxMembers > 500) {
            return new GroupResult(false, "Maximum members must be between 2 and 500", null);
        }
        
        return new GroupResult(true, "Validation successful", null);
    }
    
    /**
     * GroupResult inner class for returning group operation results
     */
    public static class GroupResult {
        private boolean success;
        private String message;
        private Group group;
        
        public GroupResult(boolean success, String message, Group group) {
            this.success = success;
            this.message = message;
            this.group = group;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public Group getGroup() {
            return group;
        }
        
        @Override
        public String toString() {
            return "GroupResult{" +
                    "success=" + success +
                    ", message='" + message + '\'' +
                    ", group=" + (group != null ? group.getGroupName() : "null") +
                    '}';
        }
    }
    
    /**
     * GroupStats inner class for group statistics
     */
    public static class GroupStats {
        private int totalMembers;
        private int onlineMembers;
        private int admins;
        private int moderators;
        private int maxMembers;
        private int availableSlots;
        
        public GroupStats(int totalMembers, int onlineMembers, int admins, int moderators, 
                         int maxMembers, int availableSlots) {
            this.totalMembers = totalMembers;
            this.onlineMembers = onlineMembers;
            this.admins = admins;
            this.moderators = moderators;
            this.maxMembers = maxMembers;
            this.availableSlots = availableSlots;
        }
        
        public int getTotalMembers() {
            return totalMembers;
        }
        
        public int getOnlineMembers() {
            return onlineMembers;
        }
        
        public int getAdmins() {
            return admins;
        }
        
        public int getModerators() {
            return moderators;
        }
        
        public int getMaxMembers() {
            return maxMembers;
        }
        
        public int getAvailableSlots() {
            return availableSlots;
        }
        
        @Override
        public String toString() {
            return "GroupStats{" +
                    "totalMembers=" + totalMembers +
                    ", onlineMembers=" + onlineMembers +
                    ", admins=" + admins +
                    ", moderators=" + moderators +
                    ", maxMembers=" + maxMembers +
                    ", availableSlots=" + availableSlots +
                    '}';
        }
    }
}