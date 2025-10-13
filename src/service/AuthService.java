package service;

import database.UserDAO;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import java.util.regex.Pattern;
import model.User;

/**
 * Authentication Service for PingMe ChatApp
 * Handles user authentication, registration, and password management
 * 
 * @author Jinto Joseph (Backend Developer)
 * @version 1.0
 */
public class AuthService {
    
    private UserDAO userDAO;
    private User currentUser;
    
    // Password validation regex (min 8 chars, at least 1 uppercase, 1 lowercase, 1 number)
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$");
    
    // Email validation regex
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    
    // Username validation regex (alphanumeric and underscores, 3-30 chars)
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_]{3,30}$");
    
    /**
     * Constructor
     */
    public AuthService() {
        this.userDAO = new UserDAO();
        this.currentUser = null;
    }
    
    /**
     * Register a new user
     * @param username Username
     * @param email Email address
     * @param password Plain text password
     * @param firstName First name
     * @param lastName Last name
     * @return AuthResult with success status and message
     */
    public AuthResult register(String username, String email, String password, 
                              String firstName, String lastName) {
        
        // Validate input parameters
        AuthResult validationResult = validateRegistrationInput(username, email, password, firstName, lastName);
        if (!validationResult.isSuccess()) {
            return validationResult;
        }
        
        try {
            // Check if username already exists
            if (userDAO.usernameExists(username, null)) {
                return new AuthResult(false, "Username already exists", null);
            }
            
            // Check if email already exists
            if (userDAO.emailExists(email, null)) {
                return new AuthResult(false, "Email already exists", null);
            }
            
            // Hash the password
            String hashedPassword = hashPassword(password);
            if (hashedPassword == null) {
                return new AuthResult(false, "Password hashing failed", null);
            }
            
            // Create new user
            User newUser = new User.Builder()
                .username(username.toLowerCase().trim())
                .email(email.toLowerCase().trim())
                .passwordHash(hashedPassword)
                .firstName(firstName.trim())
                .lastName(lastName.trim())
                .build();
            
            // Save to database
            boolean created = userDAO.createUser(newUser);
            if (created) {
                // Remove password hash from returned user for security
                User safeUser = newUser.createSafeCopy();
                return new AuthResult(true, "Registration successful", safeUser);
            } else {
                return new AuthResult(false, "Failed to create user account", null);
            }
            
        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            return new AuthResult(false, "Registration failed due to system error", null);
        }
    }
    
    /**
     * Login user
     * @param usernameOrEmail Username or email address
     * @param password Plain text password
     * @return AuthResult with success status and user data
     */
    public AuthResult login(String usernameOrEmail, String password) {
        
        // Validate input
        if (usernameOrEmail == null || usernameOrEmail.trim().isEmpty()) {
            return new AuthResult(false, "Username or email is required", null);
        }
        
        if (password == null || password.trim().isEmpty()) {
            return new AuthResult(false, "Password is required", null);
        }
        
        try {
            usernameOrEmail = usernameOrEmail.toLowerCase().trim();
            
            // Find user by username or email
            Optional<User> userOptional;
            if (usernameOrEmail.contains("@")) {
                userOptional = userDAO.getUserByEmail(usernameOrEmail);
            } else {
                userOptional = userDAO.getUserByUsername(usernameOrEmail);
            }
            
            if (!userOptional.isPresent()) {
                return new AuthResult(false, "Invalid credentials", null);
            }
            
            User user = userOptional.get();
            
            // Verify password
            if (!verifyPassword(password, user.getPasswordHash())) {
                return new AuthResult(false, "Invalid credentials", null);
            }
            
            // Update user online status
            userDAO.updateUserOnlineStatus(user.getUserId(), true);
            user.setOnlineStatus();
            
            // Set current user
            this.currentUser = user;
            
            // Return safe copy without password hash
            User safeUser = user.createSafeCopy();
            return new AuthResult(true, "Login successful", safeUser);
            
        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
            return new AuthResult(false, "Login failed due to system error", null);
        }
    }
    
    /**
     * Logout current user
     * @return true if logout was successful
     */
    public boolean logout() {
        if (currentUser != null) {
            try {
                // Update user offline status
                userDAO.updateUserOnlineStatus(currentUser.getUserId(), false);
                currentUser = null;
                return true;
            } catch (Exception e) {
                System.err.println("Logout error: " + e.getMessage());
                return false;
            }
        }
        return true;
    }
    
    /**
     * Change user password
     * @param currentPassword Current password
     * @param newPassword New password
     * @return AuthResult with success status and message
     */
    public AuthResult changePassword(String currentPassword, String newPassword) {
        
        if (currentUser == null) {
            return new AuthResult(false, "User not logged in", null);
        }
        
        // Validate current password
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            return new AuthResult(false, "Current password is required", null);
        }
        
        // Validate new password
        if (!isValidPassword(newPassword)) {
            return new AuthResult(false, "New password does not meet requirements", null);
        }
        
        try {
            // Get fresh user data from database
            Optional<User> userOptional = userDAO.getUserById(currentUser.getUserId());
            if (!userOptional.isPresent()) {
                return new AuthResult(false, "User not found", null);
            }
            
            User user = userOptional.get();
            
            // Verify current password
            if (!verifyPassword(currentPassword, user.getPasswordHash())) {
                return new AuthResult(false, "Current password is incorrect", null);
            }
            
            // Hash new password
            String hashedNewPassword = hashPassword(newPassword);
            if (hashedNewPassword == null) {
                return new AuthResult(false, "Password hashing failed", null);
            }
            
            // Update password in database
            boolean updated = userDAO.updateUserPassword(user.getUserId(), hashedNewPassword);
            if (updated) {
                return new AuthResult(true, "Password changed successfully", null);
            } else {
                return new AuthResult(false, "Failed to update password", null);
            }
            
        } catch (Exception e) {
            System.err.println("Change password error: " + e.getMessage());
            return new AuthResult(false, "Password change failed due to system error", null);
        }
    }
    
    /**
     * Get current logged in user
     * @return Current user or null if not logged in
     */
    public User getCurrentUser() {
        return currentUser != null ? currentUser.createSafeCopy() : null;
    }
    
    /**
     * Check if user is logged in
     * @return true if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Refresh current user data from database
     * @return true if refresh was successful
     */
    public boolean refreshCurrentUser() {
        if (currentUser == null) {
            return false;
        }
        
        try {
            Optional<User> userOptional = userDAO.getUserById(currentUser.getUserId());
            if (userOptional.isPresent()) {
                this.currentUser = userOptional.get();
                return true;
            }
        } catch (Exception e) {
            System.err.println("Refresh user error: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Validate registration input
     * @param username Username
     * @param email Email
     * @param password Password
     * @param firstName First name
     * @param lastName Last name
     * @return AuthResult with validation result
     */
    private AuthResult validateRegistrationInput(String username, String email, String password, 
                                               String firstName, String lastName) {
        
        if (username == null || username.trim().isEmpty()) {
            return new AuthResult(false, "Username is required", null);
        }
        
        if (email == null || email.trim().isEmpty()) {
            return new AuthResult(false, "Email is required", null);
        }
        
        if (password == null || password.trim().isEmpty()) {
            return new AuthResult(false, "Password is required", null);
        }
        
        if (firstName == null || firstName.trim().isEmpty()) {
            return new AuthResult(false, "First name is required", null);
        }
        
        if (lastName == null || lastName.trim().isEmpty()) {
            return new AuthResult(false, "Last name is required", null);
        }
        
        // Validate username format
        if (!USERNAME_PATTERN.matcher(username.trim()).matches()) {
            return new AuthResult(false, "Username must be 3-30 characters, alphanumeric and underscores only", null);
        }
        
        // Validate email format
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return new AuthResult(false, "Invalid email format", null);
        }
        
        // Validate password strength
        if (!isValidPassword(password)) {
            return new AuthResult(false, 
                "Password must be at least 8 characters with uppercase, lowercase, and number", null);
        }
        
        return new AuthResult(true, "Validation successful", null);
    }
    
    /**
     * Validate password strength
     * @param password Password to validate
     * @return true if password meets requirements
     */
    private boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }
    
    /**
     * Hash password using SHA-256 with salt
     * @param password Plain text password
     * @return Hashed password or null if hashing fails
     */
    private String hashPassword(String password) {
        try {
            // Generate salt
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);
            
            // Hash password with salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes());
            
            // Combine salt and hash
            byte[] saltedHash = new byte[salt.length + hashedPassword.length];
            System.arraycopy(salt, 0, saltedHash, 0, salt.length);
            System.arraycopy(hashedPassword, 0, saltedHash, salt.length, hashedPassword.length);
            
            // Encode to Base64
            return Base64.getEncoder().encodeToString(saltedHash);
            
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Password hashing algorithm not available: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Verify password against hash
     * @param password Plain text password
     * @param hashedPassword Stored hashed password
     * @return true if password matches
     */
    private boolean verifyPassword(String password, String hashedPassword) {
        try {
            // Decode stored hash
            byte[] saltedHash = Base64.getDecoder().decode(hashedPassword);
            
            // Extract salt (first 16 bytes)
            byte[] salt = new byte[16];
            System.arraycopy(saltedHash, 0, salt, 0, 16);
            
            // Hash provided password with extracted salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedInput = md.digest(password.getBytes());
            
            // Compare with stored hash (skip salt bytes)
            if (saltedHash.length - 16 != hashedInput.length) {
                return false;
            }
            
            for (int i = 0; i < hashedInput.length; i++) {
                if (saltedHash[16 + i] != hashedInput[i]) {
                    return false;
                }
            }
            
            return true;
            
        } catch (Exception e) {
            System.err.println("Password verification error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * AuthResult inner class for returning authentication results
     */
    public static class AuthResult {
        private boolean success;
        private String message;
        private User user;
        
        public AuthResult(boolean success, String message, User user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public User getUser() {
            return user;
        }
        
        @Override
        public String toString() {
            return "AuthResult{" +
                    "success=" + success +
                    ", message='" + message + '\'' +
                    ", user=" + (user != null ? user.getUsername() : "null") +
                    '}';
        }
    }
}