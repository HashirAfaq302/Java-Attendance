package com.attendance.model;

import java.time.LocalDateTime;

/**
 * Represents an Attendance Record in the attendance management system.
 * This class demonstrates association relationships with Student and ClassSession.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class AttendanceRecord {
    
    /** Unique record identifier */
    private String recordId;
    
    /** Student who marked attendance (Association relationship) */
    private Student student;
    
    /** Class session for which attendance is marked (Association relationship) */
    private ClassSession session;
    
    /** Time when attendance was marked */
    private LocalDateTime markedAt;
    
    /** Status of attendance (PRESENT, ABSENT, LATE) */
    private AttendanceStatus status;
    
    /** Token used to mark this attendance */
    private String token;
    
    /**
     * Enumeration for attendance status.
     */
    public enum AttendanceStatus {
        PRESENT, ABSENT, LATE
    }
    
    /**
     * Constructor for AttendanceRecord class.
     * 
     * @param recordId Unique record identifier
     * @param student Student who marked attendance
     * @param session Class session for which attendance is marked
     * @param token Token used to mark attendance
     */
    public AttendanceRecord(String recordId, Student student, ClassSession session, String token) {
        this.recordId = recordId;
        this.student = student;
        this.session = session;
        this.token = token;
        this.markedAt = LocalDateTime.now();
        this.status = AttendanceStatus.PRESENT;
    }
    
    /**
     * Gets the record identifier.
     * 
     * @return The record ID
     */
    public String getRecordId() {
        return recordId;
    }
    
    /**
     * Sets the record identifier.
     * 
     * @param recordId The record ID to set
     */
    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }
    
    /**
     * Gets the student associated with this record.
     * 
     * @return The Student object
     */
    public Student getStudent() {
        return student;
    }
    
    /**
     * Sets the student for this record.
     * 
     * @param student The Student object to set
     */
    public void setStudent(Student student) {
        this.student = student;
    }
    
    /**
     * Gets the class session associated with this record.
     * 
     * @return The ClassSession object
     */
    public ClassSession getSession() {
        return session;
    }
    
    /**
     * Sets the class session for this record.
     * 
     * @param session The ClassSession object to set
     */
    public void setSession(ClassSession session) {
        this.session = session;
    }
    
    /**
     * Gets the time when attendance was marked.
     * 
     * @return The marked time
     */
    public LocalDateTime getMarkedAt() {
        return markedAt;
    }
    
    /**
     * Sets the time when attendance was marked.
     * 
     * @param markedAt The marked time to set
     */
    public void setMarkedAt(LocalDateTime markedAt) {
        this.markedAt = markedAt;
    }
    
    /**
     * Gets the attendance status.
     * 
     * @return The attendance status
     */
    public AttendanceStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the attendance status.
     * 
     * @param status The status to set
     */
    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
    
    /**
     * Gets the token used to mark attendance.
     * 
     * @return The token
     */
    public String getToken() {
        return token;
    }
    
    /**
     * Sets the token used to mark attendance.
     * 
     * @param token The token to set
     */
    public void setToken(String token) {
        this.token = token;
    }
    
    /**
     * Returns a string representation of the attendance record.
     * 
     * @return String representation of the record
     */
    @Override
    public String toString() {
        return "AttendanceRecord{" +
                "recordId='" + recordId + '\'' +
                ", student=" + (student != null ? student.getName() : "None") +
                ", session=" + (session != null ? session.getSessionId() : "None") +
                ", markedAt=" + markedAt +
                ", status=" + status +
                ", token='" + token + '\'' +
                '}';
    }
}

