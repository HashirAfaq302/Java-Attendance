package com.attendance.repository;

import com.attendance.database.DatabaseConnection;
import com.attendance.model.Course;
import com.attendance.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of repository for Student entities.
 * Provides full CRUD operations using MySQL database.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class JDBCStudentRepository implements Repository<Student, String> {
    
    /**
     * Saves a student entity to the database.
     * 
     * @param student The student to save
     * @return The saved student
     */
    @Override
    public Student save(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        
        String sql = "INSERT INTO students (student_id, name, email, enrollment_number) " +
                     "VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE name = ?, email = ?, enrollment_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, student.getId());
            stmt.setString(2, student.getName());
            stmt.setString(3, student.getEmail());
            stmt.setString(4, student.getEnrollmentNumber());
            stmt.setString(5, student.getName());
            stmt.setString(6, student.getEmail());
            stmt.setString(7, student.getEnrollmentNumber());
            
            stmt.executeUpdate();
            return student;
            
        } catch (SQLException e) {
            throw new RuntimeException("Error saving student: " + e.getMessage(), e);
        }
    }
    
    /**
     * Finds a student by ID.
     * 
     * @param id The student ID
     * @return Optional containing the student if found
     */
    @Override
    public Optional<Student> findById(String id) {
        String sql = "SELECT * FROM students WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Student student = mapResultSetToStudent(rs, conn);
                    return Optional.of(student);
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding student: " + e.getMessage(), e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Finds all students.
     * 
     * @return List of all students
     */
    @Override
    public List<Student> findAll() {
        String sql = "SELECT * FROM students ORDER BY student_id";
        List<Student> students = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs, conn));
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all students: " + e.getMessage(), e);
        }
        
        return students;
    }
    
    /**
     * Deletes a student by ID.
     * 
     * @param id The student ID
     * @return true if deleted, false otherwise
     */
    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting student: " + e.getMessage(), e);
        }
    }
    
    /**
     * Checks if a student exists by ID.
     * 
     * @param id The student ID
     * @return true if exists, false otherwise
     */
    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM students WHERE student_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error checking student existence: " + e.getMessage(), e);
        }
        
        return false;
    }
    
    /**
     * Maps a ResultSet row to a Student object.
     * 
     * @param rs The ResultSet
     * @param conn The database connection
     * @return Student object
     * @throws SQLException if mapping fails
     */
    private Student mapResultSetToStudent(ResultSet rs, Connection conn) throws SQLException {
        String id = rs.getString("student_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String enrollmentNumber = rs.getString("enrollment_number");
        
        Student student = new Student(id, name, email, enrollmentNumber);
        
        // Load course enrollments
        loadEnrollments(student, conn);
        
        return student;
    }
    
    /**
     * Loads course enrollments for a student.
     * 
     * @param student The student
     * @param conn The database connection
     * @throws SQLException if loading fails
     */
    private void loadEnrollments(Student student, Connection conn) throws SQLException {
        String sql = "SELECT c.* FROM courses c " +
                     "INNER JOIN course_enrollments ce ON c.course_id = ce.course_id " +
                     "WHERE ce.student_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, student.getId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String courseId = rs.getString("course_id");
                    String courseName = rs.getString("course_name");
                    String courseCode = rs.getString("course_code");
                    
                    Course course = new Course(courseId, courseName, courseCode);
                    student.enrollInCourse(course);
                }
            }
        }
    }
}

