package com.attendance.service;

import com.attendance.model.ClassSession;
import com.attendance.model.Course;
import com.attendance.model.QRToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for QRService.
 * Tests token generation, validation, and expiration logic.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
class QRServiceTest {
    
    private QRService qrService;
    private ClassSession activeSession;
    private Course course;
    
    /**
     * Sets up test fixtures before each test method.
     */
    @BeforeEach
    void setUp() {
        qrService = new QRService();
        course = new Course("CS101", "Introduction to Programming", "CS101");
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(10);
        LocalDateTime endTime = LocalDateTime.now().plusHours(1);
        activeSession = new ClassSession("SESSION001", course, startTime, endTime);
    }
    
    /**
     * Tests token generation for an active session.
     */
    @Test
    void testGenerateToken_Success() {
        QRToken token = qrService.generateToken(activeSession, 60);
        
        assertNotNull(token);
        assertNotNull(token.getToken());
        assertEquals("SESSION001", token.getSessionId());
        assertEquals("CS101", token.getCourseId());
        assertFalse(token.isExpired());
        assertFalse(token.isUsed());
        assertTrue(token.isValid());
    }
    
    /**
     * Tests token generation with default expiration time.
     */
    @Test
    void testGenerateToken_DefaultExpiration() {
        QRToken token = qrService.generateToken(activeSession);
        
        assertNotNull(token);
        assertTrue(token.isValid());
    }
    
    /**
     * Tests token generation fails for null session.
     */
    @Test
    void testGenerateToken_NullSession() {
        assertThrows(IllegalArgumentException.class, () -> {
            qrService.generateToken(null, 60);
        });
    }
    
    /**
     * Tests token validation with valid token.
     */
    @Test
    void testValidateToken_ValidToken() {
        QRToken generatedToken = qrService.generateToken(activeSession, 60);
        String tokenString = generatedToken.getToken();
        
        QRToken validatedToken = qrService.validateToken(tokenString);
        
        assertNotNull(validatedToken);
        assertEquals(tokenString, validatedToken.getToken());
    }
    
    /**
     * Tests token validation with invalid token.
     */
    @Test
    void testValidateToken_InvalidToken() {
        QRToken validatedToken = qrService.validateToken("INVALID_TOKEN");
        
        assertNull(validatedToken);
    }
    
    /**
     * Tests token validation with null token.
     */
    @Test
    void testValidateToken_NullToken() {
        QRToken validatedToken = qrService.validateToken(null);
        
        assertNull(validatedToken);
    }
    
    /**
     * Tests marking token as used.
     */
    @Test
    void testMarkTokenAsUsed_Success() {
        QRToken token = qrService.generateToken(activeSession, 60);
        String tokenString = token.getToken();
        
        boolean marked = qrService.markTokenAsUsed(tokenString);
        
        assertTrue(marked);
        QRToken validatedToken = qrService.validateToken(tokenString);
        assertNull(validatedToken); // Should be null because token is now used
    }
    
    /**
     * Tests token expiration.
     */
    @Test
    void testTokenExpiration() throws InterruptedException {
        QRToken token = qrService.generateToken(activeSession, 1); // 1 second expiration
        
        assertTrue(token.isValid());
        
        Thread.sleep(1100); // Wait for expiration
        
        assertTrue(token.isExpired());
        assertFalse(token.isValid());
        
        QRToken validatedToken = qrService.validateToken(token.getToken());
        assertNull(validatedToken); // Should be null because token expired
    }
    
    /**
     * Tests getting token as JSON.
     */
    @Test
    void testGetTokenAsJSON() {
        QRToken token = qrService.generateToken(activeSession, 60);
        String json = qrService.getTokenAsJSON(token.getToken());
        
        assertNotNull(json);
        assertTrue(json.contains("session_id"));
        assertTrue(json.contains("token"));
        assertTrue(json.contains("expires_at"));
    }
}

