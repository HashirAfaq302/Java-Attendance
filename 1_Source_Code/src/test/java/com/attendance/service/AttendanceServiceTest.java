package com.attendance.service;

import com.attendance.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for AttendanceService.
 * Tests attendance marking, validation, and business logic.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
class AttendanceServiceTest {
    
    private AttendanceService attendanceService;
    private QRService qrService;
    private Student student;
    private Course course;
    private ClassSession session;
    
    /**
     * Sets up test fixtures before each test method.
     */
    @BeforeEach
    void setUp() {
        qrService = new QRService();
        attendanceService = new AttendanceService(qrService);
        
        // Create test student
        student = new Student("S001", "Alice Johnson", "alice@student.edu", "ENR001");
        
        // Create test course
        course = new Course("CS101", "Introduction to Programming", "CS101");
        
        // Enroll student in course
        student.enrollInCourse(course);
        course.addStudent(student);
        
        // Create test session
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(10);
        LocalDateTime endTime = LocalDateTime.now().plusHours(1);
        session = new ClassSession("SESSION001", course, startTime, endTime);
    }
    
    /**
     * Tests successful attendance marking.
     */
    @Test
    void testMarkAttendance_Success() {
        // Generate valid token
        QRToken token = qrService.generateToken(session, 60);
        
        // Mark attendance
        AttendanceRecord record = attendanceService.markAttendance(student, session, token.getToken());
        
        assertNotNull(record);
        assertEquals(student.getId(), record.getStudent().getId());
        assertEquals(session.getSessionId(), record.getSession().getSessionId());
        assertEquals(AttendanceRecord.AttendanceStatus.PRESENT, record.getStatus());
    }
    
    /**
     * Tests attendance marking fails with invalid token.
     */
    @Test
    void testMarkAttendance_InvalidToken() {
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.markAttendance(student, session, "INVALID_TOKEN");
        });
    }
    
    /**
     * Tests attendance marking fails with expired token.
     */
    @Test
    void testMarkAttendance_ExpiredToken() throws InterruptedException {
        // Generate token with 1 second expiration
        QRToken token = qrService.generateToken(session, 1);
        
        // Wait for expiration
        Thread.sleep(1100);
        
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.markAttendance(student, session, token.getToken());
        });
    }
    
    /**
     * Tests attendance marking fails when token doesn't match session.
     */
    @Test
    void testMarkAttendance_TokenMismatch() {
        // Create another session
        ClassSession anotherSession = new ClassSession("SESSION002", course, 
                LocalDateTime.now().minusMinutes(10), 
                LocalDateTime.now().plusHours(1));
        
        // Generate token for another session
        QRToken token = qrService.generateToken(anotherSession, 60);
        
        // Try to use token for different session
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.markAttendance(student, session, token.getToken());
        });
    }
    
    /**
     * Tests attendance marking fails when student is not enrolled.
     */
    @Test
    void testMarkAttendance_StudentNotEnrolled() {
        // Create unenrolled student
        Student unenrolledStudent = new Student("S002", "Bob Williams", 
                "bob@student.edu", "ENR002");
        
        // Generate token
        QRToken token = qrService.generateToken(session, 60);
        
        // Try to mark attendance
        assertThrows(IllegalArgumentException.class, () -> {
            attendanceService.markAttendance(unenrolledStudent, session, token.getToken());
        });
    }
    
    /**
     * Tests attendance marking fails when session is not active.
     */
    @Test
    void testMarkAttendance_InactiveSession() {
        // Create completed session
        ClassSession completedSession = new ClassSession("SESSION003", course,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().minusHours(1));
        completedSession.completeSession();
        
        // Generate token (this will fail because session is not active)
        assertThrows(IllegalStateException.class, () -> {
            qrService.generateToken(completedSession, 60);
        });
    }
    
    /**
     * Tests duplicate attendance marking prevention.
     */
    @Test
    void testMarkAttendance_DuplicatePrevention() {
        // Generate token
        QRToken token = qrService.generateToken(session, 60);
        
        // Mark attendance first time
        AttendanceRecord record1 = attendanceService.markAttendance(student, session, token.getToken());
        assertNotNull(record1);
        
        // Try to mark attendance again with same token (should fail)
        // Note: Token is already used, so this will fail at token validation
        assertThrows(IllegalArgumentException.class, () -> {
            // Generate new token for same session
            QRToken token2 = qrService.generateToken(session, 60);
            attendanceService.markAttendance(student, session, token2.getToken());
        });
    }
    
    /**
     * Tests checking if student has marked attendance.
     */
    @Test
    void testHasStudentMarkedAttendance() {
        // Initially, student hasn't marked attendance
        assertFalse(attendanceService.hasStudentMarkedAttendance(student.getId(), session.getSessionId()));
        
        // Generate token and mark attendance
        QRToken token = qrService.generateToken(session, 60);
        attendanceService.markAttendance(student, session, token.getToken());
        
        // Now student has marked attendance
        assertTrue(attendanceService.hasStudentMarkedAttendance(student.getId(), session.getSessionId()));
    }
    
    /**
     * Tests getting attendance by session.
     */
    @Test
    void testGetAttendanceBySession() {
        // Generate token and mark attendance
        QRToken token = qrService.generateToken(session, 60);
        attendanceService.markAttendance(student, session, token.getToken());
        
        // Get attendance records for session
        var records = attendanceService.getAttendanceBySession(session.getSessionId());
        
        assertEquals(1, records.size());
        assertEquals(student.getId(), records.get(0).getStudent().getId());
    }
    
    /**
     * Tests getting attendance by student.
     */
    @Test
    void testGetAttendanceByStudent() {
        // Generate token and mark attendance
        QRToken token = qrService.generateToken(session, 60);
        attendanceService.markAttendance(student, session, token.getToken());
        
        // Get attendance records for student
        var records = attendanceService.getAttendanceByStudent(student.getId());
        
        assertEquals(1, records.size());
        assertEquals(session.getSessionId(), records.get(0).getSession().getSessionId());
    }
}

