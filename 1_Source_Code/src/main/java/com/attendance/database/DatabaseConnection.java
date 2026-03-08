package com.attendance.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection manager for MySQL database.
 * This class handles database connectivity using JDBC.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class DatabaseConnection {
    
    /** Database URL */
    private static final String DB_URL = "jdbc:mysql://localhost:3306/attendance_db";
    
    /** Database username */
    private static final String DB_USERNAME = "root";
    
    /** Database password */
    private static final String DB_PASSWORD = "waleed";
    
    /** Database driver class name */
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    /**
     * Gets a database connection.
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
        
        return DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
    }
    
    /**
     * Closes a database connection.
     * 
     * @param connection The connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Tests the database connection.
     * 
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }
}

