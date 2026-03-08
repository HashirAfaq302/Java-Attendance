package com.attendance.api;

import com.attendance.database.DatabaseConnection;
import com.attendance.model.AttendanceRecord;
import com.attendance.model.ClassSession;
import com.attendance.model.Course;
import com.attendance.model.Student;
import com.attendance.repository.JDBCAttendanceRepository;
import com.attendance.repository.JDBCCourseRepository;
import com.attendance.repository.JDBCStudentRepository;
import com.attendance.service.AttendanceService;
import com.attendance.service.QRService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * RESTful API handler for attendance operations.
 * Provides endpoints for marking and retrieving attendance records.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class AttendanceAPI {
    
    private static final Logger logger = Logger.getLogger(AttendanceAPI.class.getName());
    private final AttendanceService attendanceService;
    private final QRService qrService;
    private final JDBCAttendanceRepository attendanceRepository;
    private final JDBCStudentRepository studentRepository;
    private final JDBCCourseRepository courseRepository;
    
    /**
     * Constructor for AttendanceAPI.
     * 
     * @param attendanceService AttendanceService instance
     * @param qrService QRService instance
     * @param attendanceRepository JDBCAttendanceRepository instance
     * @param studentRepository JDBCStudentRepository instance
     * @param courseRepository JDBCCourseRepository instance
     */
    public AttendanceAPI(AttendanceService attendanceService, QRService qrService,
                        JDBCAttendanceRepository attendanceRepository,
                        JDBCStudentRepository studentRepository,
                        JDBCCourseRepository courseRepository) {
        this.attendanceService = attendanceService;
        this.qrService = qrService;
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }
    
    /**
     * Handler for POST /attendance endpoint.
     * Marks attendance for a student.
     */
    public class MarkAttendanceHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                String requestBody = readRequestBody(exchange);
                AttendanceRequest request = parseAttendanceRequest(requestBody);
                
                // Validate request
                if (request.getStudentId() == null || request.getSessionId() == null 
                        || request.getToken() == null) {
                    sendResponse(exchange, 400, "Missing required fields: student_id, session_id, token");
                    return;
                }
                
                // Load student from database
                var studentOpt = studentRepository.findById(request.getStudentId());
                if (studentOpt.isEmpty()) {
                    sendResponse(exchange, 404, "Student not found");
                    return;
                }
                Student student = studentOpt.get();
                
                // Load session from database
                ClassSession session = loadSessionFromDatabase(request.getSessionId());
                if (session == null) {
                    sendResponse(exchange, 404, "Session not found");
                    return;
                }
                
                // Validate token from database
                if (!validateTokenFromDatabase(request.getToken(), request.getSessionId())) {
                    sendResponse(exchange, 400, "Invalid or expired token");
                    return;
                }
                
                // Mark attendance
                AttendanceRecord record = attendanceService.markAttendance(
                    student, session, request.getToken());
                
                // Update token as used in database
                updateTokenAsUsed(request.getToken());
                
                // Save to database
                attendanceRepository.save(record);
                
                String response = "{\"success\": true, \"record_id\": \"" + 
                    record.getRecordId() + "\", \"message\": \"Attendance marked successfully\"}";
                sendResponse(exchange, 201, response);
                
                logger.info("Attendance marked: " + record.getRecordId());
                
            } catch (IllegalArgumentException e) {
                String response = "{\"success\": false, \"error\": \"" + e.getMessage() + "\"}";
                sendResponse(exchange, 400, response);
                logger.warning("Attendance marking failed: " + e.getMessage());
            } catch (Exception e) {
                String response = "{\"success\": false, \"error\": \"Internal server error\"}";
                sendResponse(exchange, 500, response);
                logger.severe("Error marking attendance: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handler for GET /attendance/{sessionId} endpoint.
     * Gets all attendance records for a session.
     */
    public class GetAttendanceBySessionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                String path = exchange.getRequestURI().getPath();
                String sessionId = extractSessionId(path);
                
                if (sessionId == null) {
                    sendResponse(exchange, 400, "Session ID required");
                    return;
                }
                
                List<AttendanceRecord> records = attendanceRepository.findBySessionId(sessionId);
                
                String response = buildAttendanceRecordsJSON(records);
                sendResponse(exchange, 200, response);
                
                logger.info("Retrieved attendance for session: " + sessionId);
                
            } catch (Exception e) {
                String response = "{\"success\": false, \"error\": \"Internal server error\"}";
                sendResponse(exchange, 500, response);
                logger.severe("Error retrieving attendance: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handler for GET /attendance/student/{studentId} endpoint.
     * Gets all attendance records for a student.
     */
    public class GetAttendanceByStudentHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                String path = exchange.getRequestURI().getPath();
                String studentId = extractStudentId(path);
                
                if (studentId == null) {
                    sendResponse(exchange, 400, "Student ID required");
                    return;
                }
                
                List<AttendanceRecord> records = attendanceRepository.findByStudentId(studentId);
                
                String response = buildAttendanceRecordsJSON(records);
                sendResponse(exchange, 200, response);
                
                logger.info("Retrieved attendance for student: " + studentId);
                
            } catch (Exception e) {
                String response = "{\"success\": false, \"error\": \"Internal server error\"}";
                sendResponse(exchange, 500, response);
                logger.severe("Error retrieving attendance: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handler for PUT /attendance/{recordId} endpoint.
     * Updates an attendance record.
     */
    public class UpdateAttendanceHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"PUT".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                String path = exchange.getRequestURI().getPath();
                String recordId = extractRecordId(path);
                
                if (recordId == null) {
                    sendResponse(exchange, 400, "Record ID required");
                    return;
                }
                
                var recordOpt = attendanceRepository.findById(recordId);
                if (recordOpt.isEmpty()) {
                    sendResponse(exchange, 404, "Attendance record not found");
                    return;
                }
                
                String requestBody = readRequestBody(exchange);
                AttendanceUpdateRequest request = parseUpdateRequest(requestBody);
                
                AttendanceRecord record = recordOpt.get();
                if (request.getStatus() != null) {
                    record.setStatus(AttendanceRecord.AttendanceStatus.valueOf(request.getStatus()));
                }
                
                attendanceRepository.save(record);
                
                String response = "{\"success\": true, \"message\": \"Attendance record updated\"}";
                sendResponse(exchange, 200, response);
                
                logger.info("Attendance record updated: " + recordId);
                
            } catch (Exception e) {
                String response = "{\"success\": false, \"error\": \"Internal server error\"}";
                sendResponse(exchange, 500, response);
                logger.severe("Error updating attendance: " + e.getMessage());
            }
        }
    }
    
    /**
     * Handler for DELETE /attendance/{recordId} endpoint.
     * Deletes an attendance record.
     */
    public class DeleteAttendanceHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"DELETE".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                String path = exchange.getRequestURI().getPath();
                String recordId = extractRecordId(path);
                
                if (recordId == null) {
                    sendResponse(exchange, 400, "Record ID required");
                    return;
                }
                
                boolean deleted = attendanceRepository.deleteById(recordId);
                
                if (deleted) {
                    String response = "{\"success\": true, \"message\": \"Attendance record deleted\"}";
                    sendResponse(exchange, 200, response);
                    logger.info("Attendance record deleted: " + recordId);
                } else {
                    sendResponse(exchange, 404, "Attendance record not found");
                }
                
            } catch (Exception e) {
                String response = "{\"success\": false, \"error\": \"Internal server error\"}";
                sendResponse(exchange, 500, response);
                logger.severe("Error deleting attendance: " + e.getMessage());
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
     * Parses attendance request from JSON string.
     * 
     * @param json The JSON string
     * @return AttendanceRequest object
     */
    private AttendanceRequest parseAttendanceRequest(String json) {
        // Simple JSON parsing (in production, use a JSON library like Jackson)
        AttendanceRequest request = new AttendanceRequest();
        
        if (json.contains("\"student_id\"")) {
            String studentId = extractJsonValue(json, "student_id");
            request.setStudentId(studentId);
        }
        if (json.contains("\"session_id\"")) {
            String sessionId = extractJsonValue(json, "session_id");
            request.setSessionId(sessionId);
        }
        if (json.contains("\"token\"")) {
            String token = extractJsonValue(json, "token");
            request.setToken(token);
        }
        
        return request;
    }
    
    /**
     * Parses update request from JSON string.
     * 
     * @param json The JSON string
     * @return AttendanceUpdateRequest object
     */
    private AttendanceUpdateRequest parseUpdateRequest(String json) {
        AttendanceUpdateRequest request = new AttendanceUpdateRequest();
        
        if (json.contains("\"status\"")) {
            String status = extractJsonValue(json, "status");
            request.setStatus(status);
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
            // Try without quotes
            startIndex = colonIndex + 1;
            endIndex = json.indexOf(",", startIndex);
            if (endIndex == -1) endIndex = json.indexOf("}", startIndex);
            return json.substring(startIndex, endIndex).trim();
        }
        
        return json.substring(startIndex, endIndex);
    }
    
    /**
     * Extracts session ID from URL path.
     * 
     * @param path The URL path
     * @return The session ID
     */
    private String extractSessionId(String path) {
        // Path format: /attendance/{sessionId}
        String[] parts = path.split("/");
        if (parts.length >= 3) {
            return parts[2];
        }
        return null;
    }
    
    /**
     * Extracts student ID from URL path.
     * 
     * @param path The URL path
     * @return The student ID
     */
    private String extractStudentId(String path) {
        // Path format: /attendance/student/{studentId}
        String[] parts = path.split("/");
        if (parts.length >= 4 && "student".equals(parts[2])) {
            return parts[3];
        }
        return null;
    }
    
    /**
     * Extracts record ID from URL path.
     * 
     * @param path The URL path
     * @return The record ID
     */
    private String extractRecordId(String path) {
        // Path format: /attendance/{recordId}
        String[] parts = path.split("/");
        if (parts.length >= 3) {
            return parts[2];
        }
        return null;
    }
    
    /**
     * Builds JSON string from attendance records list.
     * 
     * @param records List of attendance records
     * @return JSON string
     */
    private String buildAttendanceRecordsJSON(List<AttendanceRecord> records) {
        StringBuilder json = new StringBuilder("{\"success\": true, \"records\": [");
        
        for (int i = 0; i < records.size(); i++) {
            AttendanceRecord record = records.get(i);
            if (i > 0) json.append(",");
            
            json.append("{")
                .append("\"record_id\": \"").append(record.getRecordId()).append("\",")
                .append("\"student_id\": \"").append(record.getStudent().getId()).append("\",")
                .append("\"session_id\": \"").append(record.getSession().getSessionId()).append("\",")
                .append("\"status\": \"").append(record.getStatus()).append("\",")
                .append("\"marked_at\": \"").append(record.getMarkedAt()).append("\"")
                .append("}");
        }
        
        json.append("], \"count\": ").append(records.size()).append("}");
        return json.toString();
    }
    
    /**
     * Loads a ClassSession from the database.
     * 
     * @param sessionId The session ID
     * @return ClassSession object or null if not found
     */
    private ClassSession loadSessionFromDatabase(String sessionId) {
        String sql = "SELECT cs.*, c.course_id, c.course_name, c.course_code, c.teacher_id " +
                     "FROM class_sessions cs " +
                     "LEFT JOIN courses c ON cs.course_id = c.course_id " +
                     "WHERE cs.session_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, sessionId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String courseId = rs.getString("course_id");
                    Course course = null;
                    
                    if (courseId != null) {
                        var courseOpt = courseRepository.findById(courseId);
                        if (courseOpt.isPresent()) {
                            course = courseOpt.get();
                        }
                    }
                    
                    LocalDateTime startTime = rs.getTimestamp("start_time").toLocalDateTime();
                    LocalDateTime endTime = rs.getTimestamp("end_time").toLocalDateTime();
                    String statusStr = rs.getString("status");
                    
                    ClassSession session = new ClassSession(sessionId, course, startTime, endTime);
                    if (statusStr != null) {
                        session.setStatus(ClassSession.SessionStatus.valueOf(statusStr));
                    }
                    
                    return session;
                }
            }
            
        } catch (SQLException e) {
            logger.severe("Error loading session from database: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Validates a QR token from the database.
     * 
     * @param token The token to validate
     * @param sessionId The session ID to match
     * @return true if token is valid, false otherwise
     */
    private boolean validateTokenFromDatabase(String token, String sessionId) {
        String sql = "SELECT * FROM qr_tokens WHERE token = ? AND session_id = ? AND used = FALSE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, token);
            stmt.setString(2, sessionId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Check if token is expired
                    java.sql.Timestamp expiresAt = rs.getTimestamp("expires_at");
                    java.time.LocalDateTime expiresAtLocal = expiresAt.toLocalDateTime();
                    
                    if (java.time.LocalDateTime.now().isAfter(expiresAtLocal)) {
                        return false; // Token expired
                    }
                    
                    return true; // Token is valid
                }
            }
            
        } catch (SQLException e) {
            logger.severe("Error validating token from database: " + e.getMessage());
            return false;
        }
        
        return false; // Token not found
    }
    
    /**
     * Updates a QR token as used in the database.
     * 
     * @param token The token to mark as used
     */
    private void updateTokenAsUsed(String token) {
        String sql = "UPDATE qr_tokens SET used = TRUE WHERE token = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, token);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.severe("Error updating token as used: " + e.getMessage());
            // Don't throw - token is already marked as used in memory
        }
    }
    
    /**
     * Inner class for attendance request.
     */
    private static class AttendanceRequest {
        private String studentId;
        private String sessionId;
        private String token;
        
        public String getStudentId() { return studentId; }
        public void setStudentId(String studentId) { this.studentId = studentId; }
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }
    
    /**
     * Inner class for attendance update request.
     */
    private static class AttendanceUpdateRequest {
        private String status;
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}

