package com.attendance.model;

import java.time.LocalDateTime;

/**
 * Represents a QR Token used for attendance marking.
 * This class contains the data encoded in the QR code.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class QRToken {
    
    /** Unique token string */
    private String token;
    
    /** Session ID associated with this token */
    private String sessionId;
    
    /** Course ID associated with this token */
    private String courseId;
    
    /** Time when the token was created */
    private LocalDateTime createdAt;
    
    /** Time when the token expires */
    private LocalDateTime expiresAt;
    
    /** Whether the token has been used */
    private boolean used;
    
    /**
     * Constructor for QRToken class.
     * 
     * @param token Unique token string
     * @param sessionId Session ID associated with this token
     * @param courseId Course ID associated with this token
     * @param expiresAt Time when the token expires
     */
    public QRToken(String token, String sessionId, String courseId, LocalDateTime expiresAt) {
        this.token = token;
        this.sessionId = sessionId;
        this.courseId = courseId;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
        this.used = false;
    }
    
    /**
     * Gets the token string.
     * 
     * @return The token
     */
    public String getToken() {
        return token;
    }
    
    /**
     * Sets the token string.
     * 
     * @param token The token to set
     */
    public void setToken(String token) {
        this.token = token;
    }
    
    /**
     * Gets the session ID.
     * 
     * @return The session ID
     */
    public String getSessionId() {
        return sessionId;
    }
    
    /**
     * Sets the session ID.
     * 
     * @param sessionId The session ID to set
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    /**
     * Gets the course ID.
     * 
     * @return The course ID
     */
    public String getCourseId() {
        return courseId;
    }
    
    /**
     * Sets the course ID.
     * 
     * @param courseId The course ID to set
     */
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
    
    /**
     * Gets the creation time.
     * 
     * @return The creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Sets the creation time.
     * 
     * @param createdAt The creation time to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Gets the expiration time.
     * 
     * @return The expiration time
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    /**
     * Sets the expiration time.
     * 
     * @param expiresAt The expiration time to set
     */
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    /**
     * Checks if the token has been used.
     * 
     * @return true if used, false otherwise
     */
    public boolean isUsed() {
        return used;
    }
    
    /**
     * Sets the used status of the token.
     * 
     * @param used The used status to set
     */
    public void setUsed(boolean used) {
        this.used = used;
    }
    
    /**
     * Checks if the token is expired.
     * 
     * @return true if expired, false otherwise
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * Checks if the token is valid (not expired and not used).
     * 
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return !isExpired() && !used;
    }
    
    /**
     * Returns a string representation of the QR token.
     * 
     * @return String representation of the token
     */
    @Override
    public String toString() {
        return "QRToken{" +
                "token='" + token + '\'' +
                ", sessionId='" + sessionId + '\'' +
                ", courseId='" + courseId + '\'' +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", used=" + used +
                '}';
    }
}

