package com.pahana.bill.service;

import com.pahana.bill.dao.UserDAO;
import com.pahana.bill.model.User;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * User Service Layer using Service Pattern
 * Handles business logic for User operations
 */
public class UserService {
    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());
    private final UserDAO userDAO;
    
    public UserService() {
        this.userDAO = new UserDAO();
    }
    
    /**
     * Register a new user with validation
     */
    public ServiceResult<User> registerUser(String username, String email, String password, int roleId) {
        try {
            // Validate input parameters
            if (username == null || username.trim().isEmpty()) {
                return new ServiceResult<>(false, "Username is required", null);
            }
            
            if (email == null || email.trim().isEmpty()) {
                return new ServiceResult<>(false, "Email is required", null);
            }
            
            if (password == null || password.trim().isEmpty()) {
                return new ServiceResult<>(false, "Password is required", null);
            }
            
            if (password.length() < 6) {
                return new ServiceResult<>(false, "Password must be at least 6 characters", null);
            }
            
            // Check if username already exists
            if (userDAO.usernameExists(username)) {
                return new ServiceResult<>(false, "Username already exists", null);
            }
            
            // Check if email already exists
            if (userDAO.emailExists(email)) {
                return new ServiceResult<>(false, "Email already exists", null);
            }
            
            // Hash password
            String passwordHash = hashPassword(password);
            
            // Create user object
            User user = new User.Builder()
                    .username(username.trim())
                    .email(email.trim().toLowerCase())
                    .passwordHash(passwordHash)
                    .roleId(roleId)
                    .isActive(true)
                    .build();
            
            // Save to database
            boolean success = userDAO.createUser(user);
            
            if (success) {
                return new ServiceResult<>(true, "User registered successfully", user);
            } else {
                return new ServiceResult<>(false, "Failed to register user", null);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error registering user", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Authenticate user login
     */
    public ServiceResult<User> authenticateUser(String username, String password) {
        try {
            if (username == null || username.trim().isEmpty()) {
                return new ServiceResult<>(false, "Username is required", null);
            }
            
            if (password == null || password.trim().isEmpty()) {
                return new ServiceResult<>(false, "Password is required", null);
            }
            
            // Get user by username
            User user = userDAO.getUserByUsername(username.trim());
            
            if (user == null) {
                return new ServiceResult<>(false, "Invalid username or password", null);
            }
            
            // Check if user is active
            if (!user.isActive()) {
                return new ServiceResult<>(false, "Account is deactivated", null);
            }
            
            // Verify password
            String passwordHash = hashPassword(password);
            if (!user.getPasswordHash().equals(passwordHash)) {
                return new ServiceResult<>(false, "Invalid username or password", null);
            }
            
            return new ServiceResult<>(true, "Login successful", user);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error authenticating user", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Get user by ID
     */
    public ServiceResult<User> getUserById(int userId) {
        try {
            User user = userDAO.getUserById(userId);
            
            if (user == null) {
                return new ServiceResult<>(false, "User not found", null);
            }
            
            return new ServiceResult<>(true, "User retrieved successfully", user);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting user by ID", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Get all users
     */
    public ServiceResult<List<User>> getAllUsers() {
        try {
            List<User> users = userDAO.getAllUsers();
            return new ServiceResult<>(true, "Users retrieved successfully", users);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting all users", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Update user profile
     */
    public ServiceResult<User> updateUser(int userId, String username, String email, int roleId, boolean isActive) {
        try {
            // Get existing user
            User existingUser = userDAO.getUserById(userId);
            if (existingUser == null) {
                return new ServiceResult<>(false, "User not found", null);
            }
            
            // Validate input
            if (username == null || username.trim().isEmpty()) {
                return new ServiceResult<>(false, "Username is required", null);
            }
            
            if (email == null || email.trim().isEmpty()) {
                return new ServiceResult<>(false, "Email is required", null);
            }
            
            // Check if username exists for other users
            User userWithUsername = userDAO.getUserByUsername(username.trim());
            if (userWithUsername != null && userWithUsername.getUserId() != userId) {
                return new ServiceResult<>(false, "Username already exists", null);
            }
            
            // Check if email exists for other users
            User userWithEmail = userDAO.getUserByEmail(email.trim().toLowerCase());
            if (userWithEmail != null && userWithEmail.getUserId() != userId) {
                return new ServiceResult<>(false, "Email already exists", null);
            }
            
            // Create updated user object
            User updatedUser = new User.Builder()
                    .userId(userId)
                    .username(username.trim())
                    .email(email.trim().toLowerCase())
                    .passwordHash(existingUser.getPasswordHash())
                    .roleId(roleId)
                    .isActive(isActive)
                    .createdAt(existingUser.getCreatedAt())
                    .updatedAt(existingUser.getUpdatedAt())
                    .build();
            
            // Update in database
            boolean success = userDAO.updateUser(updatedUser);
            
            if (success) {
                return new ServiceResult<>(true, "User updated successfully", updatedUser);
            } else {
                return new ServiceResult<>(false, "Failed to update user", null);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating user", e);
            return new ServiceResult<>(false, "System error occurred", null);
        }
    }
    
    /**
     * Change user password
     */
    public ServiceResult<Boolean> changePassword(int userId, String currentPassword, String newPassword) {
        try {
            // Get user
            User user = userDAO.getUserById(userId);
            if (user == null) {
                return new ServiceResult<>(false, "User not found", false);
            }
            
            // Validate new password
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return new ServiceResult<>(false, "New password is required", false);
            }
            
            if (newPassword.length() < 6) {
                return new ServiceResult<>(false, "New password must be at least 6 characters", false);
            }
            
            // Verify current password
            String currentPasswordHash = hashPassword(currentPassword);
            if (!user.getPasswordHash().equals(currentPasswordHash)) {
                return new ServiceResult<>(false, "Current password is incorrect", false);
            }
            
            // Hash new password
            String newPasswordHash = hashPassword(newPassword);
            
            // Update password
            boolean success = userDAO.updatePassword(userId, newPasswordHash);
            
            if (success) {
                return new ServiceResult<>(true, "Password changed successfully", true);
            } else {
                return new ServiceResult<>(false, "Failed to change password", false);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing password", e);
            return new ServiceResult<>(false, "System error occurred", false);
        }
    }
    
    /**
     * Delete user
     */
    public ServiceResult<Boolean> deleteUser(int userId) {
        try {
            // Check if user exists
            User user = userDAO.getUserById(userId);
            if (user == null) {
                return new ServiceResult<>(false, "User not found", false);
            }
            
            // Delete user
            boolean success = userDAO.deleteUser(userId);
            
            if (success) {
                return new ServiceResult<>(true, "User deleted successfully", true);
            } else {
                return new ServiceResult<>(false, "Failed to delete user", false);
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting user", e);
            return new ServiceResult<>(false, "System error occurred", false);
        }
    }
    
    /**
     * Hash password using SHA-256
     */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
            
        } catch (NoSuchAlgorithmException e) {
            LOGGER.log(Level.SEVERE, "Error hashing password", e);
            throw new RuntimeException("Password hashing failed", e);
        }
    }
} 