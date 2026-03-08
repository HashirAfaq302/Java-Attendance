package com.attendance.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for QRToken model.
 * Tests token validation and expiration logic.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
class QRTokenTest {
    
    private QRToken token;
    
    /**
     * Sets up test fixtures before each test method.
     */
    @BeforeEach
    void setUp() {
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(5);
        token = new QRToken("TEST_TOKEN", "SESSION001", "CS101", expiresAt);
    }
    
    /**
     * Tests token creation and getters.
     */
    @Test
    void testTokenCreation() {
        assertEquals("TEST_TOKEN", token.getToken());
        assertEquals("SESSION001", token.getSessionId());
        assertEquals("CS101", token.getCourseId());
        assertNotNull(token.getCreatedAt());
        assertFalse(token.isUsed());
    }
    
    /**
     * Tests token validity when not expired and not used.
     */
    @Test
    void testIsValid_ValidToken() {
        assertTrue(token.isValid());
        assertFalse(token.isExpired());
        assertFalse(token.isUsed());
    }
    
    /**
     * Tests token validity when used.
     */
    @Test
    void testIsValid_UsedToken() {
        token.setUsed(true);
        
        assertFalse(token.isValid());
        assertTrue(token.isUsed());
    }
    
    /**
     * Tests token expiration.
     */
    @Test
    void testIsExpired() {
        LocalDateTime pastTime = LocalDateTime.now().minusMinutes(1);
        QRToken expiredToken = new QRToken("EXPIRED", "SESSION001", "CS101", pastTime);
        
        assertTrue(expiredToken.isExpired());
        assertFalse(expiredToken.isValid());
    }
}

