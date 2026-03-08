package com.attendance.service;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.ClassSession;
import com.attendance.model.Course;
import com.attendance.model.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for managing attendance operations.
 * This class demonstrates Single Responsibility Principle (SRP) and 
 * Open-Closed Principle (OCP) from SOLID.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class AttendanceService {
    
    /** Map to store attendance records by record ID (in-memory storage) */
    private Map<String, AttendanceRecord> attendanceRecords;
    
    /** Map to store attendance records by session ID for quick lookup */
    private Map<String, List<AttendanceRecord>> recordsBySession;
    
    /** Map to store attendance records by student ID for quick lookup */
    private Map<String, List<AttendanceRecord>> recordsByStudent;
    
    /** QR service for token validation */
    private QRService qrService;
    
    /**
     * Constructor for AttendanceService class.
     * 
     * @param qrService QRService instance for token validation
     */
    public AttendanceService(QRService qrService) {
        this.attendanceRecords = new HashMap<>();
        this.recordsBySession = new HashMap<>();
        this.recordsByStudent = new HashMap<>();
        this.qrService = qrService;
    }
    
    /**
     * Marks attendance for a student using a QR token.
     * This method requires Student and ClassSession objects for proper validation.
     * 
     * @param studentId Student ID
     * @param sessionId Session ID
     * @param token QR token string
     * @return AttendanceRecord if successful, null if validation fails
     * @throws IllegalArgumentException if validation fails with specific reason
     * @deprecated Use markAttendance(Student, ClassSession, String) instead
     */
    @Deprecated
    public AttendanceRecord markAttendance(String studentId, String sessionId, String token) {
        throw new UnsupportedOperationException(
            "Please use markAttendance(Student, ClassSession, String) with proper objects");
    }
    
    /**
     * Marks attendance with full Student and ClassSession objects.
     * 
     * @param student Student object
     * @param session ClassSession object
     * @param token QR token string
     * @return AttendanceRecord if successful, null if validation fails
     */
    public AttendanceRecord markAttendance(Student student, ClassSession session, String token) {
        // Validate token exists and is not expired
        var qrToken = qrService.validateToken(token);
        if (qrToken == null) {
            throw new IllegalArgumentException("Invalid or expired token");
        }
        
        // Validate token matches session
        if (!qrToken.getSessionId().equals(session.getSessionId())) {
            throw new IllegalArgumentException("Token does not match session");
        }
        
        // Validate session is active
        if (!session.isActive()) {
            throw new IllegalArgumentException("Session is not active");
        }
        
        // Check if student is enrolled in the course
        Course course = session.getCourse();
        if (course == null || !student.isEnrolledInCourse(course.getCourseId())) {
            throw new IllegalArgumentException("Student is not enrolled in this course");
        }
        
        // Check if student has already marked attendance
        if (hasStudentMarkedAttendance(student.getId(), session.getSessionId())) {
            throw new IllegalArgumentException("Student has already marked attendance for this session");
        }
        
        // Mark token as used
        qrService.markTokenAsUsed(token);
        
        // Create attendance record
        String recordId = generateRecordId(student.getId(), session.getSessionId());
        AttendanceRecord record = new AttendanceRecord(recordId, student, session, token);
        
        // Store record
        attendanceRecords.put(recordId, record);
        
        // Update indexes
        recordsBySession.computeIfAbsent(session.getSessionId(), k -> new ArrayList<>()).add(record);
        recordsByStudent.computeIfAbsent(student.getId(), k -> new ArrayList<>()).add(record);
        
        return record;
    }
    
    /**
     * Checks if a student has already marked attendance for a session.
     * 
     * @param studentId Student ID
     * @param sessionId Session ID
     * @return true if attendance already marked, false otherwise
     */
    public boolean hasStudentMarkedAttendance(String studentId, String sessionId) {
        List<AttendanceRecord> sessionRecords = recordsBySession.get(sessionId);
        if (sessionRecords == null) {
            return false;
        }
        
        return sessionRecords.stream()
                .anyMatch(record -> record.getStudent() != null 
                        && record.getStudent().getId().equals(studentId));
    }
    
    /**
     * Gets all attendance records for a session.
     * 
     * @param sessionId Session ID
     * @return List of AttendanceRecord objects
     */
    public List<AttendanceRecord> getAttendanceBySession(String sessionId) {
        List<AttendanceRecord> records = recordsBySession.get(sessionId);
        return records != null ? new ArrayList<>(records) : new ArrayList<>();
    }
    
    /**
     * Gets all attendance records for a student.
     * 
     * @param studentId Student ID
     * @return List of AttendanceRecord objects
     */
    public List<AttendanceRecord> getAttendanceByStudent(String studentId) {
        List<AttendanceRecord> records = recordsByStudent.get(studentId);
        return records != null ? new ArrayList<>(records) : new ArrayList<>();
    }
    
    /**
     * Gets a specific attendance record by ID.
     * 
     * @param recordId Record ID
     * @return AttendanceRecord if found, null otherwise
     */
    public AttendanceRecord getAttendanceRecord(String recordId) {
        return attendanceRecords.get(recordId);
    }
    
    /**
     * Gets all attendance records.
     * 
     * @return List of all AttendanceRecord objects
     */
    public List<AttendanceRecord> getAllAttendanceRecords() {
        return new ArrayList<>(attendanceRecords.values());
    }
    
    /**
     * Generates a unique record ID.
     * 
     * @param studentId Student ID
     * @param sessionId Session ID
     * @return Unique record ID
     */
    private String generateRecordId(String studentId, String sessionId) {
        return "ATT-" + studentId + "-" + sessionId + "-" + System.currentTimeMillis();
    }
}

