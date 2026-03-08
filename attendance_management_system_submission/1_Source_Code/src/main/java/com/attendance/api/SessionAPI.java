package com.attendance.api;

import com.attendance.database.DatabaseConnection;
import com.attendance.model.ClassSession;
import com.attendance.model.Course;
import com.attendance.model.QRToken;
import com.attendance.repository.JDBCCourseRepository;
import com.attendance.service.QRService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.logging.Logger;

/**
 * RESTful API handler for class session operations.
 * Provides endpoints for starting sessions and generating QR codes.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class SessionAPI {
    
    private static final Logger logger = Logger.getLogger(SessionAPI.class.getName());
    private final QRService qrService;
    private final JDBCCourseRepository courseRepository;
    
    /**
     * Constructor for SessionAPI.
     * 
     * @param qrService QRService instance
     * @param courseRepository JDBCCourseRepository instance
     */
    public SessionAPI(QRService qrService, JDBCCourseRepository courseRepository) {
        this.qrService = qrService;
        this.courseRepository = courseRepository;
    }
    
    /**
     * Handler for GET /qr/{token} endpoint.
     * Returns QR code image as PNG.
     */
    public class GetQRCodeImageHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                String path = exchange.getRequestURI().getPath();
                // Extract token from path like /qr/{token}
                String token = path.substring(path.lastIndexOf("/") + 1);
                
                if (token == null || token.isEmpty() || token.equals("qr")) {
                    sendResponse(exchange, 400, "Token required");
                    return;
                }
                
                // Generate QR code image
                byte[] qrImage = qrService.generateQRCodeImage(token, 300, 300);
                
                if (qrImage == null) {
                    sendResponse(exchange, 404, "Token not found or invalid");
                    return;
                }
                
                // Send image response
                exchange.getResponseHeaders().set("Content-Type", "image/png");
                exchange.sendResponseHeaders(200, qrImage.length);
                
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(qrImage);
                }
                
                logger.info("QR code image served for token: " + token);
                
            } catch (Exception e) {
                String response = "{\"success\": false, \"error\": \"Failed to generate QR code image\"}";
                sendResponse(exchange, 500, response);
                logger.severe("Error generating QR code image: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handler for GET /sessions endpoint.
     * Gets all class sessions.
     */
    public class GetSessionsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                // In full implementation, load from database
                // For now, return empty list
                String response = "{\"success\": true, \"sessions\": [], \"count\": 0}";
                sendResponse(exchange, 200, response);
                
                logger.info("Retrieved all sessions");
                
            } catch (Exception e) {
                String response = "{\"success\": false, \"error\": \"Internal server error\"}";
                sendResponse(exchange, 500, response);
                logger.severe("Error retrieving sessions: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handler for POST /sessions endpoint.
     * Starts a new class session and generates QR code.
     */
    public class StartSessionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                String requestBody = readRequestBody(exchange);
                SessionRequest request = parseSessionRequest(requestBody);
                
                // Validate request
                if (request.getCourseId() == null) {
                    sendResponse(exchange, 400, "Missing required field: course_id");
                    return;
                }
                
                // Load course
                var courseOpt = courseRepository.findById(request.getCourseId());
                if (courseOpt.isEmpty()) {
                    sendResponse(exchange, 404, "Course not found");
                    return;
                }
                
                Course course = courseOpt.get();
                
                // Create session
                String sessionId = request.getCourseId() + "-" + 
                    LocalDateTime.now().toString().replace(":", "-");
                LocalDateTime startTime = LocalDateTime.now();
                LocalDateTime endTime = startTime.plusHours(1);
                
                ClassSession session = new ClassSession(sessionId, course, startTime, endTime);
                
                // Save session to database
                saveSessionToDatabase(session);
                
                // Generate QR token
                int expirationSeconds = request.getExpirationSeconds() != null ? 
                    request.getExpirationSeconds() : 60;
                QRToken token = qrService.generateToken(session, expirationSeconds);
                
                // Save QR token to database
                saveQRTokenToDatabase(token, session);
                
                // Check if user wants image format (query parameter: ?format=image)
                String query = exchange.getRequestURI().getQuery();
                boolean returnImage = query != null && query.contains("format=image");
                
                if (returnImage) {
                    // Return QR code image directly (for Postman image preview)
                    try {
                        byte[] qrImage = qrService.generateQRCodeImage(token.getToken(), 300, 300);
                        if (qrImage != null) {
                            exchange.getResponseHeaders().set("Content-Type", "image/png");
                            exchange.sendResponseHeaders(200, qrImage.length);
                            try (OutputStream os = exchange.getResponseBody()) {
                                os.write(qrImage);
                            }
                            logger.info("QR code image returned directly for session: " + sessionId);
                            return;
                        }
                    } catch (Exception e) {
                        logger.warning("Failed to generate QR code image: " + e.getMessage());
                        // Fall through to JSON response
                    }
                }
                
                // Build JSON response with QR code image (Base64 encoded)
                String qrJson = qrService.getTokenAsJSON(token.getToken());
                String qrCodeBase64 = null;
                try {
                    qrCodeBase64 = qrService.generateQRCodeImageBase64(token.getToken(), 300, 300);
                } catch (Exception e) {
                    logger.warning("Failed to generate QR code image: " + e.getMessage());
                    // Continue without QR code image if generation fails
                }
                
                String response;
                if (qrCodeBase64 != null) {
                    response = String.format(
                        "{\"success\": true, \"session_id\": \"%s\", \"token\": \"%s\", " +
                        "\"expires_at\": \"%s\", \"qr_data\": %s, \"qr_code_image\": \"data:image/png;base64,%s\"}",
                        sessionId, token.getToken(), token.getExpiresAt().toString(), qrJson, qrCodeBase64
                    );
                } else {
                    response = String.format(
                        "{\"success\": true, \"session_id\": \"%s\", \"token\": \"%s\", " +
                        "\"expires_at\": \"%s\", \"qr_data\": %s}",
                        sessionId, token.getToken(), token.getExpiresAt().toString(), qrJson
                    );
                }
                
                sendResponse(exchange, 201, response);
                
                logger.info("Session started: " + sessionId);
                
            } catch (IllegalArgumentException | IllegalStateException e) {
                String response = "{\"success\": false, \"error\": \"" + e.getMessage() + "\"}";
                sendResponse(exchange, 400, response);
                logger.warning("Session start failed: " + e.getMessage());
            } catch (Exception e) {
                String response = "{\"success\": false, \"error\": \"Internal server error\"}";
                sendResponse(exchange, 500, response);
                logger.severe("Error starting session: " + e.getMessage());
            }
        }
    }
    
    /**
     * Sends an HTTP response.
     * 
     * @param exchange The HTTP exchange
     * @param statusCode The HTTP status code
     * @param responseBody The response body
     * @throws IOException if sending fails
     */
    private void sendResponse(HttpExchange exchange, int statusCode, String responseBody) 
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, responseBody.getBytes(StandardCharsets.UTF_8).length);
        
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBody.getBytes(StandardCharsets.UTF_8));
        }
    }
    
    /**
     * Reads the request body from HTTP exchange.
     * 
     * @param exchange The HTTP exchange
     * @return The request body as string
     * @throws IOException if reading fails
     */
    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
    
    /**
     * Parses session request from JSON string.
     * 
     * @param json The JSON string
     * @return SessionRequest object
     */
    private SessionRequest parseSessionRequest(String json) {
        SessionRequest request = new SessionRequest();
        
        if (json.contains("\"course_id\"")) {
            String courseId = extractJsonValue(json, "course_id");
            request.setCourseId(courseId);
        }
        if (json.contains("\"expiration_seconds\"")) {
            String expirationStr = extractJsonValue(json, "expiration_seconds");
            try {
                request.setExpirationSeconds(Integer.parseInt(expirationStr));
            } catch (NumberFormatException e) {
                // Use default
            }
        }
        
        return request;
    }
    
    /**
     * Extracts a value from JSON string.
     * 
     * @param json The JSON string
     * @param key The key to extract
     * @return The value
     */
    private String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;
        
        int colonIndex = json.indexOf(":", keyIndex);
        int startIndex = json.indexOf("\"", colonIndex) + 1;
        int endIndex = json.indexOf("\"", startIndex);
        
        if (endIndex == -1) {
            // Try without quotes (for numbers)
            startIndex = colonIndex + 1;
            endIndex = json.indexOf(",", startIndex);
            if (endIndex == -1) endIndex = json.indexOf("}", startIndex);
            return json.substring(startIndex, endIndex).trim();
        }
        
        return json.substring(startIndex, endIndex);
    }
    
    /**
     * Saves a ClassSession to the database.
     * 
     * @param session The session to save
     */
    private void saveSessionToDatabase(ClassSession session) {
        String sql = "INSERT INTO class_sessions (session_id, course_id, start_time, end_time, status) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE start_time = ?, end_time = ?, status = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, session.getSessionId());
            stmt.setString(2, session.getCourse() != null ? session.getCourse().getCourseId() : null);
            stmt.setTimestamp(3, Timestamp.valueOf(session.getStartTime()));
            stmt.setTimestamp(4, Timestamp.valueOf(session.getEndTime()));
            stmt.setString(5, session.getStatus().name());
            
            // For ON DUPLICATE KEY UPDATE
            stmt.setTimestamp(6, Timestamp.valueOf(session.getStartTime()));
            stmt.setTimestamp(7, Timestamp.valueOf(session.getEndTime()));
            stmt.setString(8, session.getStatus().name());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.severe("Error saving session to database: " + e.getMessage());
            throw new RuntimeException("Failed to save session", e);
        }
    }
    
    /**
     * Saves a QR token to the database.
     * 
     * @param token The QR token to save
     * @param session The class session
     */
    private void saveQRTokenToDatabase(QRToken token, ClassSession session) {
        String sql = "INSERT INTO qr_tokens (token, session_id, course_id, created_at, expires_at, used) " +
                     "VALUES (?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE expires_at = ?, used = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String courseId = session.getCourse() != null ? session.getCourse().getCourseId() : null;
            LocalDateTime createdAt = LocalDateTime.now();
            
            stmt.setString(1, token.getToken());
            stmt.setString(2, token.getSessionId());
            stmt.setString(3, courseId);
            stmt.setTimestamp(4, Timestamp.valueOf(createdAt));
            stmt.setTimestamp(5, Timestamp.valueOf(token.getExpiresAt()));
            stmt.setBoolean(6, token.isUsed());
            
            // For ON DUPLICATE KEY UPDATE
            stmt.setTimestamp(7, Timestamp.valueOf(token.getExpiresAt()));
            stmt.setBoolean(8, token.isUsed());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.severe("Error saving QR token to database: " + e.getMessage());
            throw new RuntimeException("Failed to save QR token", e);
        }
    }
    
    /**
     * Inner class for session request.
     */
    private static class SessionRequest {
        private String courseId;
        private Integer expirationSeconds;
        
        public String getCourseId() { return courseId; }
        public void setCourseId(String courseId) { this.courseId = courseId; }
        public Integer getExpirationSeconds() { return expirationSeconds; }
        public void setExpirationSeconds(Integer expirationSeconds) { 
            this.expirationSeconds = expirationSeconds; 
        }
    }
}

