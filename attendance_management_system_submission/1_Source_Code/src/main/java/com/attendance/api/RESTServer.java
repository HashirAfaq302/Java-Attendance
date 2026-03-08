package com.attendance.api;

import com.attendance.database.DatabaseConnection;
import com.attendance.repository.JDBCAttendanceRepository;
import com.attendance.repository.JDBCCourseRepository;
import com.attendance.repository.JDBCStudentRepository;
import com.attendance.service.AttendanceService;
import com.attendance.service.QRService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.logging.Logger;

/**
 * REST API server for the Attendance Management System.
 * Sets up HTTP endpoints for attendance and session operations.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class RESTServer {
    
    private static final Logger logger = Logger.getLogger(RESTServer.class.getName());
    private static final int PORT = 8080;
    private HttpServer server;
    
    /**
     * Starts the REST API server.
     * 
     * @throws IOException if server startup fails
     */
    public void start() throws IOException {
        // Initialize services
        QRService qrService = new QRService();
        AttendanceService attendanceService = new AttendanceService(qrService);
        JDBCCourseRepository courseRepository = new JDBCCourseRepository();
        JDBCAttendanceRepository attendanceRepository = new JDBCAttendanceRepository();
        JDBCStudentRepository studentRepository = new JDBCStudentRepository();
        
        // Create API handlers
        SessionAPI sessionAPI = new SessionAPI(qrService, courseRepository);
        AttendanceAPI attendanceAPI = new AttendanceAPI(
            attendanceService, qrService, attendanceRepository, 
            studentRepository, courseRepository);
        
        // Create HTTP server
        server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Register endpoints
        server.createContext("/sessions", sessionAPI.new GetSessionsHandler());
        server.createContext("/sessions/start", sessionAPI.new StartSessionHandler());
        server.createContext("/qr", sessionAPI.new GetQRCodeImageHandler());
        server.createContext("/attendance", attendanceAPI.new MarkAttendanceHandler());
        server.createContext("/attendance/session", attendanceAPI.new GetAttendanceBySessionHandler());
        server.createContext("/attendance/student", attendanceAPI.new GetAttendanceByStudentHandler());
        server.createContext("/attendance/update", attendanceAPI.new UpdateAttendanceHandler());
        server.createContext("/attendance/delete", attendanceAPI.new DeleteAttendanceHandler());
        
        // Set executor and start
        server.setExecutor(null);
        server.start();
        
        logger.info("REST API Server started on port " + PORT);
        logger.info("Available endpoints:");
        logger.info("  GET    /sessions - Get all sessions");
        logger.info("  POST   /sessions/start - Start a new session");
        logger.info("  GET    /qr/{token} - Get QR code image for token");
        logger.info("  POST   /attendance - Mark attendance");
        logger.info("  GET    /attendance/session/{sessionId} - Get attendance by session");
        logger.info("  GET    /attendance/student/{studentId} - Get attendance by student");
        logger.info("  PUT    /attendance/update/{recordId} - Update attendance record");
        logger.info("  DELETE /attendance/delete/{recordId} - Delete attendance record");
    }
    
    /**
     * Stops the REST API server.
     */
    public void stop() {
        if (server != null) {
            server.stop(0);
            logger.info("REST API Server stopped");
        }
    }
    
    /**
     * Main method to run the REST server.
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Test database connection
        if (!DatabaseConnection.testConnection()) {
            logger.severe("Database connection failed. Please check your database configuration.");
            return;
        }
        
        RESTServer restServer = new RESTServer();
        try {
            restServer.start();
            
            // Keep server running
            System.out.println("Press Enter to stop the server...");
            System.in.read();
            
            restServer.stop();
        } catch (IOException e) {
            logger.severe("Failed to start REST server: " + e.getMessage());
        }
    }
}

