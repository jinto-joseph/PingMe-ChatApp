-- PingMe ChatApp Database Schema
-- Database: pingme
-- Author: Jinto Joseph (Backend Developer)
-- Description: PostgreSQL schema for PingMe instant messaging application

-- Create database (run this separately)
-- CREATE DATABASE pingme;
-- \c pingme;

-- Enable UUID extension for unique identifiers
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Users table - stores user account information
CREATE TABLE users (
    user_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    profile_picture_url VARCHAR(255),
    bio TEXT,
    is_online BOOLEAN DEFAULT FALSE,
    last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Friends table - manages friend relationships
CREATE TABLE friends (
    friend_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    requester_id UUID NOT NULL,
    addressee_id UUID NOT NULL,
    status VARCHAR(20) DEFAULT 'pending', -- pending, accepted, blocked
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP,
    FOREIGN KEY (requester_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (addressee_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE(requester_id, addressee_id)
);

-- Groups table - stores group chat information
CREATE TABLE groups (
    group_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    group_name VARCHAR(100) NOT NULL,
    description TEXT,
    creator_id UUID NOT NULL,
    group_picture_url VARCHAR(255),
    is_private BOOLEAN DEFAULT FALSE,
    max_members INTEGER DEFAULT 50,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Group members table - manages group membership
CREATE TABLE group_members (
    member_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    group_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(20) DEFAULT 'member', -- admin, moderator, member
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (group_id) REFERENCES groups(group_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE(group_id, user_id)
);

-- Messages table - stores all messages (private and group)
CREATE TABLE messages (
    message_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    sender_id UUID NOT NULL,
    receiver_id UUID, -- NULL for group messages
    group_id UUID, -- NULL for private messages
    message_content TEXT NOT NULL,
    message_type VARCHAR(20) DEFAULT 'text', -- text, image, file, system
    file_url VARCHAR(255),
    reply_to_message_id UUID,
    is_edited BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN DEFAULT FALSE,
    is_ephemeral BOOLEAN DEFAULT FALSE,
    ephemeral_duration INTEGER, -- in seconds, NULL if not ephemeral
    expires_at TIMESTAMP,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    delivered_at TIMESTAMP,
    read_at TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (group_id) REFERENCES groups(group_id) ON DELETE CASCADE,
    FOREIGN KEY (reply_to_message_id) REFERENCES messages(message_id) ON DELETE SET NULL,
    -- Ensure either receiver_id or group_id is set, not both
    CONSTRAINT check_message_target CHECK (
        (receiver_id IS NOT NULL AND group_id IS NULL) OR 
        (receiver_id IS NULL AND group_id IS NOT NULL)
    )
);

-- Message reactions table - for emoji reactions (future enhancement)
CREATE TABLE message_reactions (
    reaction_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    message_id UUID NOT NULL,
    user_id UUID NOT NULL,
    emoji VARCHAR(10) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE(message_id, user_id, emoji)
);

-- User sessions table - for tracking active sessions
CREATE TABLE user_sessions (
    session_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL,
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    logout_time TIMESTAMP,
    ip_address INET,
    user_agent TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Chat analytics table - for dashboard analytics
CREATE TABLE chat_analytics (
    analytics_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL,
    date DATE DEFAULT CURRENT_DATE,
    messages_sent INTEGER DEFAULT 0,
    messages_received INTEGER DEFAULT 0,
    groups_joined INTEGER DEFAULT 0,
    friends_added INTEGER DEFAULT 0,
    active_time_minutes INTEGER DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE(user_id, date)
);

-- Indexes for performance optimization
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_online ON users(is_online);
CREATE INDEX idx_friends_requester ON friends(requester_id);
CREATE INDEX idx_friends_addressee ON friends(addressee_id);
CREATE INDEX idx_friends_status ON friends(status);
CREATE INDEX idx_messages_sender ON messages(sender_id);
CREATE INDEX idx_messages_receiver ON messages(receiver_id);
CREATE INDEX idx_messages_group ON messages(group_id);
CREATE INDEX idx_messages_sent_at ON messages(sent_at);
CREATE INDEX idx_group_members_group ON group_members(group_id);
CREATE INDEX idx_group_members_user ON group_members(user_id);
CREATE INDEX idx_sessions_user ON user_sessions(user_id);
CREATE INDEX idx_sessions_active ON user_sessions(is_active);

-- Functions and Triggers

-- Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers for updated_at
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_groups_updated_at BEFORE UPDATE ON groups
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Function to handle ephemeral message expiry
CREATE OR REPLACE FUNCTION set_ephemeral_expiry()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.is_ephemeral = TRUE AND NEW.ephemeral_duration IS NOT NULL THEN
        NEW.expires_at = NEW.sent_at + (NEW.ephemeral_duration || ' seconds')::INTERVAL;
    END IF;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Trigger for ephemeral messages
CREATE TRIGGER set_message_expiry BEFORE INSERT ON messages
    FOR EACH ROW EXECUTE FUNCTION set_ephemeral_expiry();

-- Sample data (optional - for testing)
INSERT INTO users (username, email, password_hash, first_name, last_name, bio) VALUES
('jinto_joseph', 'jinto@example.com', '$2a$10$example_hash_1', 'Jinto', 'Joseph', 'Backend Developer | Java enthusiast'),
('lukson_akhi', 'lukson@example.com', '$2a$10$example_hash_2', 'Lukson', 'Akhi', 'Frontend Developer | UI/UX Designer'),
('demo_user', 'demo@example.com', '$2a$10$example_hash_3', 'Demo', 'User', 'Test user for demonstration');

-- Create a sample group
INSERT INTO groups (group_name, description, creator_id) VALUES
('PingMe Developers', 'Official developer group for PingMe ChatApp', 
 (SELECT user_id FROM users WHERE username = 'jinto_joseph'));

-- Add members to the group
INSERT INTO group_members (group_id, user_id, role) VALUES
((SELECT group_id FROM groups WHERE group_name = 'PingMe Developers'), 
 (SELECT user_id FROM users WHERE username = 'jinto_joseph'), 'admin'),
((SELECT group_id FROM groups WHERE group_name = 'PingMe Developers'), 
 (SELECT user_id FROM users WHERE username = 'lukson_akhi'), 'admin');

-- Sample friend request
INSERT INTO friends (requester_id, addressee_id, status, responded_at) VALUES
((SELECT user_id FROM users WHERE username = 'jinto_joseph'),
 (SELECT user_id FROM users WHERE username = 'lukson_akhi'),
 'accepted', CURRENT_TIMESTAMP);

-- Sample messages
INSERT INTO messages (sender_id, receiver_id, message_content) VALUES
((SELECT user_id FROM users WHERE username = 'jinto_joseph'),
 (SELECT user_id FROM users WHERE username = 'lukson_akhi'),
 'Hey Lukson! Ready to build the best chat app ever? 🚀');

INSERT INTO messages (sender_id, group_id, message_content) VALUES
((SELECT user_id FROM users WHERE username = 'jinto_joseph'),
 (SELECT group_id FROM groups WHERE group_name = 'PingMe Developers'),
 'Welcome to the PingMe development team! Let''s create something amazing together! 💬');

-- Views for common queries

-- View for active friendships
CREATE VIEW active_friendships AS
SELECT 
    f.friend_id,
    u1.user_id as user1_id,
    u1.username as user1_username,
    u1.first_name || ' ' || u1.last_name as user1_name,
    u2.user_id as user2_id,
    u2.username as user2_username,
    u2.first_name || ' ' || u2.last_name as user2_name,
    f.requested_at,
    f.responded_at
FROM friends f
JOIN users u1 ON f.requester_id = u1.user_id
JOIN users u2 ON f.addressee_id = u2.user_id
WHERE f.status = 'accepted';

-- View for user message counts
CREATE VIEW user_message_stats AS
SELECT 
    u.user_id,
    u.username,
    u.first_name || ' ' || u.last_name as full_name,
    COUNT(m.message_id) as total_messages_sent,
    COUNT(CASE WHEN m.sent_at >= CURRENT_DATE THEN 1 END) as messages_today
FROM users u
LEFT JOIN messages m ON u.user_id = m.sender_id
WHERE m.is_deleted = FALSE OR m.is_deleted IS NULL
GROUP BY u.user_id, u.username, u.first_name, u.last_name;

-- View for group information with member count
CREATE VIEW group_info AS
SELECT 
    g.group_id,
    g.group_name,
    g.description,
    u.username as creator_username,
    u.first_name || ' ' || u.last_name as creator_name,
    COUNT(gm.member_id) as member_count,
    g.created_at
FROM groups g
JOIN users u ON g.creator_id = u.user_id
LEFT JOIN group_members gm ON g.group_id = gm.group_id AND gm.is_active = TRUE
GROUP BY g.group_id, g.group_name, g.description, u.username, u.first_name, u.last_name, g.created_at;

COMMIT;