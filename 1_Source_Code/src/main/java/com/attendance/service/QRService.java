package com.attendance.service;

import com.attendance.model.ClassSession;
import com.attendance.model.Course;
import com.attendance.model.QRToken;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Service class for QR code token generation and management.
 * This class demonstrates Single Responsibility Principle (SRP) from SOLID.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class QRService {
    
    /** Map to store active QR tokens (in-memory storage using HashMap) */
    private Map<String, QRToken> activeTokens;
    
    /** Secure random generator for token creation */
    private SecureRandom random;
    
    /** Default expiration time in seconds (60 seconds) */
    private static final int DEFAULT_EXPIRATION_SECONDS = 60;
    
    /**
     * Constructor for QRService class.
     */
    public QRService() {
        this.activeTokens = new HashMap<>();
        this.random = new SecureRandom();
    }
    
    /**
     * Generates a QR token for a class session.
     * 
     * @param session The class session for which to generate the token
     * @param expirationSeconds Expiration time in seconds (default: 60)
     * @return QRToken object containing the generated token
     */
    public QRToken generateToken(ClassSession session, int expirationSeconds) {
        if (session == null) {
            throw new IllegalArgumentException("Session cannot be null");
        }
        
        if (!session.isActive()) {
            throw new IllegalStateException("Session is not active");
        }
        
        // Generate unique token
        String token = generateUniqueToken();
        
        // Calculate expiration time
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(expirationSeconds);
        
        // Create QR token
        Course course = session.getCourse();
        QRToken qrToken = new QRToken(token, session.getSessionId(), 
                                      course != null ? course.getCourseId() : null, 
                                      expiresAt);
        
        // Store token
        activeTokens.put(token, qrToken);
        
        return qrToken;
    }
    
    /**
     * Generates a QR token with default expiration time (60 seconds).
     * 
     * @param session The class session for which to generate the token
     * @return QRToken object containing the generated token
     */
    public QRToken generateToken(ClassSession session) {
        return generateToken(session, DEFAULT_EXPIRATION_SECONDS);
    }
    
    /**
     * Validates a QR token.
     * 
     * @param token The token string to validate
     * @return QRToken if valid, null otherwise
     */
    public QRToken validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        
        QRToken qrToken = activeTokens.get(token);
        
        if (qrToken == null) {
            return null; // Token doesn't exist
        }
        
        if (qrToken.isExpired()) {
            activeTokens.remove(token); // Clean up expired token
            return null;
        }
        
        if (qrToken.isUsed()) {
            return null; // Token already used
        }
        
        return qrToken;
    }
    
    /**
     * Marks a token as used.
     * 
     * @param token The token string to mark as used
     * @return true if successfully marked, false otherwise
     */
    public boolean markTokenAsUsed(String token) {
        QRToken qrToken = activeTokens.get(token);
        if (qrToken != null && qrToken.isValid()) {
            qrToken.setUsed(true);
            return true;
        }
        return false;
    }
    
    /**
     * Gets the QR token data as JSON string for encoding in QR code.
     * 
     * @param token The token string
     * @return JSON string representation of the token data
     */
    public String getTokenAsJSON(String token) {
        QRToken qrToken = activeTokens.get(token);
        if (qrToken == null) {
            return null;
        }
        
        // Simple JSON construction (in production, use a JSON library)
        return String.format(
            "{\"session_id\":\"%s\",\"token\":\"%s\",\"expires_at\":\"%s\"}",
            qrToken.getSessionId(),
            qrToken.getToken(),
            qrToken.getExpiresAt().toString()
        );
    }
    
    /**
     * Generates a QR code image as a byte array (PNG format).
     * 
     * @param token The token string
     * @param width Width of the QR code image (default: 300)
     * @param height Height of the QR code image (default: 300)
     * @return Byte array containing PNG image data, or null if token not found
     * @throws IOException if image generation fails
     * @throws WriterException if QR code encoding fails
     */
    public byte[] generateQRCodeImage(String token, int width, int height) 
            throws IOException, WriterException {
        QRToken qrToken = activeTokens.get(token);
        if (qrToken == null) {
            return null;
        }
        
        // Get JSON data to encode in QR code
        String qrData = getTokenAsJSON(token);
        if (qrData == null) {
            return null;
        }
        
        // Generate QR code
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(qrData, BarcodeFormat.QR_CODE, width, height);
        
        // Convert to PNG image
        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
        
        return pngOutputStream.toByteArray();
    }
    
    /**
     * Generates a QR code image with default size (300x300).
     * 
     * @param token The token string
     * @return Byte array containing PNG image data, or null if token not found
     * @throws IOException if image generation fails
     * @throws WriterException if QR code encoding fails
     */
    public byte[] generateQRCodeImage(String token) throws IOException, WriterException {
        return generateQRCodeImage(token, 300, 300);
    }
    
    /**
     * Generates a QR code image and returns it as a Base64-encoded string.
     * This is useful for embedding QR codes in JSON responses or HTML.
     * 
     * @param token The token string
     * @param width Width of the QR code image (default: 300)
     * @param height Height of the QR code image (default: 300)
     * @return Base64-encoded string of the PNG image, or null if token not found
     * @throws IOException if image generation fails
     * @throws WriterException if QR code encoding fails
     */
    public String generateQRCodeImageBase64(String token, int width, int height) 
            throws IOException, WriterException {
        byte[] imageBytes = generateQRCodeImage(token, width, height);
        if (imageBytes == null) {
            return null;
        }
        
        return Base64.getEncoder().encodeToString(imageBytes);
    }
    
    /**
     * Generates a QR code image and returns it as a Base64-encoded string (default size).
     * 
     * @param token The token string
     * @return Base64-encoded string of the PNG image, or null if token not found
     * @throws IOException if image generation fails
     * @throws WriterException if QR code encoding fails
     */
    public String generateQRCodeImageBase64(String token) throws IOException, WriterException {
        return generateQRCodeImageBase64(token, 300, 300);
    }
    
    /**
     * Cleans up expired tokens from memory.
     */
    public void cleanupExpiredTokens() {
        activeTokens.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
    
    /**
     * Generates a unique token string.
     * 
     * @return Unique token string
     */
    private String generateUniqueToken() {
        StringBuilder token = new StringBuilder();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        
        for (int i = 0; i < 32; i++) {
            token.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        // Ensure uniqueness
        while (activeTokens.containsKey(token.toString())) {
            token = new StringBuilder();
            for (int i = 0; i < 32; i++) {
                token.append(chars.charAt(random.nextInt(chars.length())));
            }
        }
        
        return token.toString();
    }
    
    /**
     * Gets all active tokens (for testing/debugging purposes).
     * 
     * @return Map of active tokens
     */
    public Map<String, QRToken> getActiveTokens() {
        return new HashMap<>(activeTokens); // Return copy for encapsulation
    }
}

