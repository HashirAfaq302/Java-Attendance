package com.attendance.model;

import java.time.LocalDateTime;

/**
 * Represents a Class Session in the attendance management system.
 * This class demonstrates composition relationship with Course.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class ClassSession {
    
    /** Unique session identifier */
    private String sessionId;
    
    /** Course associated with this session (Composition relationship) */
    private Course course;
    
    /** Date and time when the session starts */
    private LocalDateTime startTime;
    
    /** Date and time when the session ends */
    private LocalDateTime endTime;
    
    /** Status of the session (ACTIVE, COMPLETED, CANCELLED) */
    private SessionStatus status;
    
    /**
     * Enumeration for session status.
     */
    public enum SessionStatus {
        ACTIVE, COMPLETED, CANCELLED
    }
    
    /**
     * Constructor for ClassSession class.
     * 
     * @param sessionId Unique session identifier
     * @param course Course associated with this session
     * @param startTime Start time of the session
     * @param endTime End time of the session
     */
    public ClassSession(String sessionId, Course course, LocalDateTime startTime, LocalDateTime endTime) {
        this.sessionId = sessionId;
        this.course = course;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = SessionStatus.ACTIVE;
    }
    
    /**
     * Gets the session identifier.
     * 
     * @return The session ID
     */
    public String getSessionId() {
        return sessionId;
    }
    
    /**
     * Sets the session identifier.
     * 
     * @param sessionId The session ID to set
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    /**
     * Gets the course associated with this session.
     * 
     * @return The Course object
     */
    public Course getCourse() {
        return course;
    }
    
    /**
     * Sets the course for this session.
     * 
     * @param course The Course object to set
     */
    public void setCourse(Course course) {
        this.course = course;
    }
    
    /**
     * Gets the start time of the session.
     * 
     * @return The start time
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    /**
     * Sets the start time of the session.
     * 
     * @param startTime The start time to set
     */
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    /**
     * Gets the end time of the session.
     * 
     * @return The end time
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    /**
     * Sets the end time of the session.
     * 
     * @param endTime The end time to set
     */
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    /**
     * Gets the status of the session.
     * 
     * @return The session status
     */
    public SessionStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the status of the session.
     * 
     * @param status The status to set
     */
    public void setStatus(SessionStatus status) {
        this.status = status;
    }
    
    /**
     * Checks if the session is currently active.
     * 
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        if (status != SessionStatus.ACTIVE || startTime == null || endTime == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        return !now.isBefore(startTime) && now.isBefore(endTime);
    }
    
    /**
     * Marks the session as completed.
     */
    public void completeSession() {
        this.status = SessionStatus.COMPLETED;
    }
    
    /**
     * Returns a string representation of the class session.
     * 
     * @return String representation of the session
     */
    @Override
    public String toString() {
        return "ClassSession{" +
                "sessionId='" + sessionId + '\'' +
                ", course=" + (course != null ? course.getCourseCode() : "None") +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", status=" + status +
                '}';
    }
}

