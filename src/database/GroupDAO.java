package database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.Group;
import model.GroupMember;

/**
 * Group Data Access Object for PingMe ChatApp
 * Handles all database operations related to groups and group members
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class GroupDAO {
    
    private DBConnection dbConnection;
    
    // Group SQL Queries
    private static final String INSERT_GROUP = 
        "INSERT INTO groups (group_id, group_name, description, creator_id, group_picture_url, " +
        "is_private, max_members) VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_GROUP_BY_ID = 
        "SELECT g.*, u.username as creator_username, u.first_name || ' ' || u.last_name as creator_full_name " +
        "FROM groups g JOIN users u ON g.creator_id = u.user_id WHERE g.group_id = ?";
    
    private static final String SELECT_USER_GROUPS = 
        "SELECT g.*, u.username as creator_username, u.first_name || ' ' || u.last_name as creator_full_name, " +
        "(SELECT COUNT(*) FROM group_members WHERE group_id = g.group_id AND is_active = true) as member_count " +
        "FROM groups g " +
        "JOIN users u ON g.creator_id = u.user_id " +
        "JOIN group_members gm ON g.group_id = gm.group_id " +
        "WHERE gm.user_id = ? AND gm.is_active = true " +
        "ORDER BY g.group_name";
    
    private static final String UPDATE_GROUP = 
        "UPDATE groups SET group_name = ?, description = ?, group_picture_url = ?, " +
        "is_private = ?, max_members = ?, updated_at = ? WHERE group_id = ?";
    
    private static final String DELETE_GROUP = 
        "DELETE FROM groups WHERE group_id = ? AND creator_id = ?";
    
    private static final String SEARCH_GROUPS = 
        "SELECT g.*, u.username as creator_username, u.first_name || ' ' || u.last_name as creator_full_name, " +
        "(SELECT COUNT(*) FROM group_members WHERE group_id = g.group_id AND is_active = true) as member_count " +
        "FROM groups g JOIN users u ON g.creator_id = u.user_id " +
        "WHERE (g.group_name ILIKE ? OR g.description ILIKE ?) AND g.is_private = false " +
        "ORDER BY g.group_name LIMIT ?";
    
    // Group Member SQL Queries
    private static final String INSERT_GROUP_MEMBER = 
        "INSERT INTO group_members (member_id, group_id, user_id, role) VALUES (?, ?, ?, ?)";
    
    private static final String SELECT_GROUP_MEMBERS = 
        "SELECT gm.*, u.username, u.first_name || ' ' || u.last_name as full_name, " +
        "u.profile_picture_url, u.is_online, u.last_seen " +
        "FROM group_members gm JOIN users u ON gm.user_id = u.user_id " +
        "WHERE gm.group_id = ? AND gm.is_active = true " +
        "ORDER BY gm.role DESC, u.username";
    
    private static final String SELECT_GROUP_MEMBER = 
        "SELECT gm.*, u.username, u.first_name || ' ' || u.last_name as full_name " +
        "FROM group_members gm JOIN users u ON gm.user_id = u.user_id " +
        "WHERE gm.group_id = ? AND gm.user_id = ? AND gm.is_active = true";
    
    private static final String UPDATE_MEMBER_ROLE = 
        "UPDATE group_members SET role = ? WHERE group_id = ? AND user_id = ?";
    
    private static final String REMOVE_GROUP_MEMBER = 
        "UPDATE group_members SET is_active = false WHERE group_id = ? AND user_id = ?";
    
    private static final String GET_MEMBER_COUNT = 
        "SELECT COUNT(*) FROM group_members WHERE group_id = ? AND is_active = true";
    
    private static final String CHECK_USER_IN_GROUP = 
        "SELECT COUNT(*) FROM group_members WHERE group_id = ? AND user_id = ? AND is_active = true";
    
    /**
     * Constructor
     */
    public GroupDAO() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    /**
     * Create a new group
     * @param group Group object to create
     * @return true if group was created successfully
     */
    public boolean createGroup(Group group) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // Insert group
            stmt = conn.prepareStatement(INSERT_GROUP);
            stmt.setObject(1, group.getGroupId());
            stmt.setString(2, group.getGroupName());
            stmt.setString(3, group.getDescription());
            stmt.setObject(4, group.getCreatorId());
            stmt.setString(5, group.getGroupPictureUrl());
            stmt.setBoolean(6, group.isPrivate());
            stmt.setInt(7, group.getMaxMembers());
            
            int groupRowsAffected = stmt.executeUpdate();
            
            if (groupRowsAffected > 0) {
                // Add creator as admin member
                GroupMember creatorMember = new GroupMember(
                    group.getGroupId(), 
                    group.getCreatorId(), 
                    GroupMember.MemberRole.ADMIN
                );
                
                stmt.close();
                stmt = conn.prepareStatement(INSERT_GROUP_MEMBER);
                stmt.setObject(1, creatorMember.getMemberId());
                stmt.setObject(2, creatorMember.getGroupId());
                stmt.setObject(3, creatorMember.getUserId());
                stmt.setString(4, creatorMember.getRole().name());
                
                int memberRowsAffected = stmt.executeUpdate();
                
                if (memberRowsAffected > 0) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            } else {
                conn.rollback();
                return false;
            }
            
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
            }
            System.err.println("Error creating group: " + e.getMessage());
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit: " + e.getMessage());
            }
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Get group by ID
     * @param groupId Group ID
     * @return Optional Group object
     */
    public Optional<Group> getGroupById(UUID groupId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_GROUP_BY_ID);
            stmt.setObject(1, groupId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                Group group = mapResultSetToGroup(rs);
                
                // Get member count
                int memberCount = getMemberCount(groupId);
                group.setCurrentMemberCount(memberCount);
                
                return Optional.of(group);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting group by ID: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Get groups for a user
     * @param userId User ID
     * @return List of groups the user is a member of
     */
    public List<Group> getUserGroups(UUID userId) {
        List<Group> groups = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_USER_GROUPS);
            stmt.setObject(1, userId);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                Group group = mapResultSetToGroup(rs);
                group.setCurrentMemberCount(rs.getInt("member_count"));
                groups.add(group);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user groups: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return groups;
    }
    
    /**
     * Update group information
     * @param group Group object with updated information
     * @return true if group was updated successfully
     */
    public boolean updateGroup(Group group) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(UPDATE_GROUP);
            
            stmt.setString(1, group.getGroupName());
            stmt.setString(2, group.getDescription());
            stmt.setString(3, group.getGroupPictureUrl());
            stmt.setBoolean(4, group.isPrivate());
            stmt.setInt(5, group.getMaxMembers());
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setObject(7, group.getGroupId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating group: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Delete group (only by creator)
     * @param groupId Group ID
     * @param creatorId Creator ID (for authorization)
     * @return true if group was deleted successfully
     */
    public boolean deleteGroup(UUID groupId, UUID creatorId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(DELETE_GROUP);
            stmt.setObject(1, groupId);
            stmt.setObject(2, creatorId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting group: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Search public groups
     * @param query Search query
     * @param limit Maximum results
     * @return List of matching groups
     */
    public List<Group> searchGroups(String query, int limit) {
        List<Group> groups = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SEARCH_GROUPS);
            
            String searchPattern = "%" + query + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setInt(3, limit);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                Group group = mapResultSetToGroup(rs);
                group.setCurrentMemberCount(rs.getInt("member_count"));
                groups.add(group);
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching groups: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return groups;
    }
    
    /**
     * Add member to group
     * @param groupMember GroupMember object
     * @return true if member was added successfully
     */
    public boolean addGroupMember(GroupMember groupMember) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(INSERT_GROUP_MEMBER);
            
            stmt.setObject(1, groupMember.getMemberId());
            stmt.setObject(2, groupMember.getGroupId());
            stmt.setObject(3, groupMember.getUserId());
            stmt.setString(4, groupMember.getRole().name());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding group member: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Get group members
     * @param groupId Group ID
     * @return List of group members
     */
    public List<GroupMember> getGroupMembers(UUID groupId) {
        List<GroupMember> members = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_GROUP_MEMBERS);
            stmt.setObject(1, groupId);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                members.add(mapResultSetToGroupMember(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting group members: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return members;
    }
    
    /**
     * Get specific group member
     * @param groupId Group ID
     * @param userId User ID
     * @return Optional GroupMember object
     */
    public Optional<GroupMember> getGroupMember(UUID groupId, UUID userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(SELECT_GROUP_MEMBER);
            stmt.setObject(1, groupId);
            stmt.setObject(2, userId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToGroupMember(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting group member: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return Optional.empty();
    }
    
    /**
     * Update member role
     * @param groupId Group ID
     * @param userId User ID
     * @param newRole New role
     * @return true if role was updated successfully
     */
    public boolean updateMemberRole(UUID groupId, UUID userId, GroupMember.MemberRole newRole) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(UPDATE_MEMBER_ROLE);
            
            stmt.setString(1, newRole.name());
            stmt.setObject(2, groupId);
            stmt.setObject(3, userId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating member role: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Remove member from group
     * @param groupId Group ID
     * @param userId User ID
     * @return true if member was removed successfully
     */
    public boolean removeGroupMember(UUID groupId, UUID userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(REMOVE_GROUP_MEMBER);
            
            stmt.setObject(1, groupId);
            stmt.setObject(2, userId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error removing group member: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeAll(conn, stmt, null);
        }
    }
    
    /**
     * Get member count for a group
     * @param groupId Group ID
     * @return Number of active members
     */
    public int getMemberCount(UUID groupId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(GET_MEMBER_COUNT);
            stmt.setObject(1, groupId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting member count: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return 0;
    }
    
    /**
     * Check if user is member of group
     * @param groupId Group ID
     * @param userId User ID
     * @return true if user is a member
     */
    public boolean isUserInGroup(UUID groupId, UUID userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getNewConnection();
            stmt = conn.prepareStatement(CHECK_USER_IN_GROUP);
            stmt.setObject(1, groupId);
            stmt.setObject(2, userId);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking user in group: " + e.getMessage());
        } finally {
            DBConnection.closeAll(conn, stmt, rs);
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to Group object
     * @param rs ResultSet
     * @return Group object
     * @throws SQLException if mapping fails
     */
    private Group mapResultSetToGroup(ResultSet rs) throws SQLException {
        Group group = new Group();
        group.setGroupId(UUID.fromString(rs.getString("group_id")));
        group.setGroupName(rs.getString("group_name"));
        group.setDescription(rs.getString("description"));
        group.setCreatorId(UUID.fromString(rs.getString("creator_id")));
        group.setGroupPictureUrl(rs.getString("group_picture_url"));
        group.setPrivate(rs.getBoolean("is_private"));
        group.setMaxMembers(rs.getInt("max_members"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            group.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            group.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        // Set display fields
        group.setCreatorUsername(rs.getString("creator_username"));
        group.setCreatorFullName(rs.getString("creator_full_name"));
        
        return group;
    }
    
    /**
     * Map ResultSet to GroupMember object
     * @param rs ResultSet
     * @return GroupMember object
     * @throws SQLException if mapping fails
     */
    private GroupMember mapResultSetToGroupMember(ResultSet rs) throws SQLException {
        GroupMember member = new GroupMember();
        member.setMemberId(UUID.fromString(rs.getString("member_id")));
        member.setGroupId(UUID.fromString(rs.getString("group_id")));
        member.setUserId(UUID.fromString(rs.getString("user_id")));
        member.setRole(GroupMember.MemberRole.valueOf(rs.getString("role")));
        member.setActive(rs.getBoolean("is_active"));
        
        Timestamp joinedAt = rs.getTimestamp("joined_at");
        if (joinedAt != null) {
            member.setJoinedAt(joinedAt.toLocalDateTime());
        }
        
        // Set display fields
        member.setUsername(rs.getString("username"));
        member.setFullName(rs.getString("full_name"));
        member.setProfilePictureUrl(rs.getString("profile_picture_url"));
        member.setOnline(rs.getBoolean("is_online"));
        
        Timestamp lastSeen = rs.getTimestamp("last_seen");
        if (lastSeen != null) {
            member.setLastSeen(lastSeen.toLocalDateTime());
        }
        
        return member;
    }
}