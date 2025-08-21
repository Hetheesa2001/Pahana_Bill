package com.pahana.bill.util;

import com.pahana.bill.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Session Manager for handling user sessions and cookies
 * Implements Singleton Pattern and Session Management Pattern
 * Provides advanced session features with security and performance optimization
 */
public class SessionManager {
    private static final Logger LOGGER = Logger.getLogger(SessionManager.class.getName());
    private static SessionManager instance;
    private final ConcurrentHashMap<String, SessionInfo> activeSessions;
    private final int SESSION_TIMEOUT_MINUTES = 30;
    private final int COOKIE_MAX_AGE = 3600; // 1 hour
    private final String SESSION_COOKIE_NAME = "PAHANA_SESSION";
    private final String USER_COOKIE_NAME = "PAHANA_USER";
    
    private SessionManager() {
        this.activeSessions = new ConcurrentHashMap<>();
        startSessionCleanupTask();
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    /**
     * Create new session for user
     */
    public SessionInfo createSession(HttpServletRequest request, HttpServletResponse response, User user) {
        HttpSession session = request.getSession(true);
        String sessionId = session.getId();
        
        SessionInfo sessionInfo = new SessionInfo(
            sessionId,
            user.getUserId(),
            user.getUsername(),
            user.getUserType(),
            LocalDateTime.now(),
            LocalDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES)
        );
        
        // Store session info
        activeSessions.put(sessionId, sessionInfo);
        
        // Set session attributes
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("userType", user.getUserType());
        session.setAttribute("loginTime", LocalDateTime.now());
        session.setAttribute("lastActivity", LocalDateTime.now());
        
        // Set cookies
        setSessionCookies(response, sessionId, user);
        
        LOGGER.info("Session created for user: " + user.getUsername() + " with ID: " + sessionId);
        return sessionInfo;
    }
    
    /**
     * Validate existing session
     */
    public SessionInfo validateSession(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        
        String sessionId = session.getId();
        SessionInfo sessionInfo = activeSessions.get(sessionId);
        
        if (sessionInfo == null || sessionInfo.isExpired()) {
            destroySession(request, response);
            return null;
        }
        
        // Update last activity
        sessionInfo.setLastActivity(LocalDateTime.now());
        session.setAttribute("lastActivity", LocalDateTime.now());
        
        // Extend session if needed
        if (sessionInfo.shouldExtend()) {
            extendSession(sessionInfo);
        }
        
        return sessionInfo;
    }
    
    /**
     * Destroy session
     */
    public void destroySession(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            String sessionId = session.getId();
            activeSessions.remove(sessionId);
            session.invalidate();
            
            // Clear cookies
            clearSessionCookies(response);
            
            LOGGER.info("Session destroyed: " + sessionId);
        }
    }
    
    /**
     * Get current session info
     */
    public SessionInfo getCurrentSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        
        return activeSessions.get(session.getId());
    }
    
    /**
     * Check if user is authenticated
     */
    public boolean isAuthenticated(HttpServletRequest request) {
        SessionInfo sessionInfo = validateSession(request, null);
        return sessionInfo != null && !sessionInfo.isExpired();
    }
    
    /**
     * Check if user has specific role
     */
    public boolean hasRole(HttpServletRequest request, String role) {
        SessionInfo sessionInfo = getCurrentSession(request);
        return sessionInfo != null && role.equals(sessionInfo.getUserType());
    }
    
    /**
     * Get user ID from session
     */
    public Integer getUserId(HttpServletRequest request) {
        SessionInfo sessionInfo = getCurrentSession(request);
        return sessionInfo != null ? sessionInfo.getUserId() : null;
    }
    
    /**
     * Get username from session
     */
    public String getUsername(HttpServletRequest request) {
        SessionInfo sessionInfo = getCurrentSession(request);
        return sessionInfo != null ? sessionInfo.getUsername() : null;
    }
    
    /**
     * Get user type from session
     */
    public String getUserType(HttpServletRequest request) {
        SessionInfo sessionInfo = getCurrentSession(request);
        return sessionInfo != null ? sessionInfo.getUserType() : null;
    }
    
    /**
     * Update session activity
     */
    public void updateActivity(HttpServletRequest request) {
        SessionInfo sessionInfo = getCurrentSession(request);
        if (sessionInfo != null) {
            sessionInfo.setLastActivity(LocalDateTime.now());
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.setAttribute("lastActivity", LocalDateTime.now());
            }
        }
    }
    
    /**
     * Get session statistics
     */
    public SessionStatistics getSessionStatistics() {
        int totalSessions = activeSessions.size();
        int activeSessionsCount = (int) activeSessions.values().stream()
            .filter(session -> !session.isExpired())
            .count();
        int expiredSessionsCount = totalSessions - activeSessionsCount;
        
        return new SessionStatistics(totalSessions, activeSessionsCount, expiredSessionsCount);
    }
    
    /**
     * Force logout all sessions for a user
     */
    public void forceLogoutUser(int userId) {
        activeSessions.values().removeIf(session -> 
            session.getUserId() == userId
        );
        LOGGER.info("Force logged out all sessions for user ID: " + userId);
    }
    
    /**
     * Set session cookies
     */
    private void setSessionCookies(HttpServletResponse response, String sessionId, User user) {
        // Session cookie
        Cookie sessionCookie = new Cookie(SESSION_COOKIE_NAME, sessionId);
        sessionCookie.setMaxAge(COOKIE_MAX_AGE);
        sessionCookie.setPath("/");
        sessionCookie.setHttpOnly(true);
        sessionCookie.setSecure(false); // Set to true in production with HTTPS
        response.addCookie(sessionCookie);
        
        // User info cookie
        Cookie userCookie = new Cookie(USER_COOKIE_NAME, user.getUsername());
        userCookie.setMaxAge(COOKIE_MAX_AGE);
        userCookie.setPath("/");
        userCookie.setHttpOnly(false);
        response.addCookie(userCookie);
    }
    
    /**
     * Clear session cookies
     */
    private void clearSessionCookies(HttpServletResponse response) {
        Cookie sessionCookie = new Cookie(SESSION_COOKIE_NAME, "");
        sessionCookie.setMaxAge(0);
        sessionCookie.setPath("/");
        response.addCookie(sessionCookie);
        
        Cookie userCookie = new Cookie(USER_COOKIE_NAME, "");
        userCookie.setMaxAge(0);
        userCookie.setPath("/");
        response.addCookie(userCookie);
    }
    
    /**
     * Extend session timeout
     */
    private void extendSession(SessionInfo sessionInfo) {
        sessionInfo.setExpiresAt(LocalDateTime.now().plusMinutes(SESSION_TIMEOUT_MINUTES));
        LOGGER.info("Session extended for user: " + sessionInfo.getUsername());
    }
    
    /**
     * Start background task to clean up expired sessions
     */
    private void startSessionCleanupTask() {
        Thread cleanupThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(300000); // Run every 5 minutes
                    cleanupExpiredSessions();
                } catch (InterruptedException e) {
                    LOGGER.log(Level.WARNING, "Session cleanup thread interrupted", e);
                    break;
                }
            }
        });
        cleanupThread.setDaemon(true);
        cleanupThread.start();
        LOGGER.info("Session cleanup task started");
    }
    
    /**
     * Clean up expired sessions
     */
    private void cleanupExpiredSessions() {
        int beforeCount = activeSessions.size();
        activeSessions.values().removeIf(SessionInfo::isExpired);
        int afterCount = activeSessions.size();
        
        if (beforeCount != afterCount) {
            LOGGER.info("Cleaned up " + (beforeCount - afterCount) + " expired sessions");
        }
    }
    
    /**
     * Session Info class
     */
    public static class SessionInfo {
        private String sessionId;
        private int userId;
        private String username;
        private String userType;
        private LocalDateTime createdAt;
        private LocalDateTime lastActivity;
        private LocalDateTime expiresAt;
        
        public SessionInfo(String sessionId, int userId, String username, String userType, 
                         LocalDateTime createdAt, LocalDateTime expiresAt) {
            this.sessionId = sessionId;
            this.userId = userId;
            this.username = username;
            this.userType = userType;
            this.createdAt = createdAt;
            this.lastActivity = createdAt;
            this.expiresAt = expiresAt;
        }
        
        // Getters and Setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        
        public int getUserId() { return userId; }
        public void setUserId(int userId) { this.userId = userId; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getUserType() { return userType; }
        public void setUserType(String userType) { this.userType = userType; }
        
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        
        public LocalDateTime getLastActivity() { return lastActivity; }
        public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }
        
        public LocalDateTime getExpiresAt() { return expiresAt; }
        public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
        
        public boolean isExpired() {
            return LocalDateTime.now().isAfter(expiresAt);
        }
        
        public boolean shouldExtend() {
            return LocalDateTime.now().isAfter(expiresAt.minusMinutes(5));
        }
        
        public long getSessionDurationMinutes() {
            return java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes();
        }
        
        public long getInactivityMinutes() {
            return java.time.Duration.between(lastActivity, LocalDateTime.now()).toMinutes();
        }
    }
    
    /**
     * Session Statistics class
     */
    public static class SessionStatistics {
        private int totalSessions;
        private int activeSessions;
        private int expiredSessions;
        private String generatedAt;
        
        public SessionStatistics(int totalSessions, int activeSessions, int expiredSessions) {
            this.totalSessions = totalSessions;
            this.activeSessions = activeSessions;
            this.expiredSessions = expiredSessions;
            this.generatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        
        // Getters
        public int getTotalSessions() { return totalSessions; }
        public int getActiveSessions() { return activeSessions; }
        public int getExpiredSessions() { return expiredSessions; }
        public String getGeneratedAt() { return generatedAt; }
    }
} 