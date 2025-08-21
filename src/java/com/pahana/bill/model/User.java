package com.pahana.bill.model;

import java.time.LocalDateTime;

/**
 * User Model Class with Builder Pattern
 * Represents user entity with proper encapsulation
 */
public class User {
    private int userId;
    private String username;
    private String email;
    private String passwordHash;
    private int roleId;
    private String roleName;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Private constructor for Builder pattern
    private User() {}
    
    // Getters
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public int getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
    public String getUserType() { return roleName; } // Alias for getUserType()
    public boolean isActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    // Builder class
    public static class Builder {
        private User user;
        
        public Builder() {
            user = new User();
        }
        
        public Builder userId(int userId) {
            user.userId = userId;
            return this;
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
        
        public Builder roleId(int roleId) {
            user.roleId = roleId;
            return this;
        }
        
        public Builder roleName(String roleName) {
            user.roleName = roleName;
            return this;
        }
        
        public Builder isActive(boolean isActive) {
            user.isActive = isActive;
            return this;
        }
        
        public Builder createdAt(LocalDateTime createdAt) {
            user.createdAt = createdAt;
            return this;
        }
        
        public Builder updatedAt(LocalDateTime updatedAt) {
            user.updatedAt = updatedAt;
            return this;
        }
        
        public User build() {
            return user;
        }
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", roleId=" + roleId +
                ", roleName='" + roleName + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
} 