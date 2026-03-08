package com.attendance.repository;

import com.attendance.database.DatabaseConnection;
import com.attendance.model.Course;
import com.attendance.model.Teacher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of repository for Course entities.
 * Provides full CRUD operations using MySQL database.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class JDBCCourseRepository implements Repository<Course, String> {
    
    /**
     * Saves a course entity to the database.
     * 
     * @param course The course to save
     * @return The saved course
     */
    @Override
    public Course save(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        
        String sql = "INSERT INTO courses (course_id, course_name, course_code, teacher_id) " +
                     "VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE course_name = ?, course_code = ?, teacher_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String teacherId = course.getTeacher() != null ? course.getTeacher().getId() : null;
            
            stmt.setString(1, course.getCourseId());
            stmt.setString(2, course.getCourseName());
            stmt.setString(3, course.getCourseCode());
            stmt.setString(4, teacherId);
            stmt.setString(5, course.getCourseName());
            stmt.setString(6, course.getCourseCode());
            stmt.setString(7, teacherId);
            
            stmt.executeUpdate();
            
            // Save enrollments
            saveEnrollments(course);
            
            return course;
            
        } catch (SQLException e) {
            throw new RuntimeException("Error saving course: " + e.getMessage(), e);
        }
    }
    
    /**
     * Finds a course by ID.
     * 
     * @param id The course ID
     * @return Optional containing the course if found
     */
    @Override
    public Optional<Course> findById(String id) {
        String sql = "SELECT * FROM courses WHERE course_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Course course = mapResultSetToCourse(rs);
                    loadEnrollments(course, conn);
                    return Optional.of(course);
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding course: " + e.getMessage(), e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Finds all courses.
     * 
     * @return List of all courses
     */
    @Override
    public List<Course> findAll() {
        String sql = "SELECT * FROM courses ORDER BY course_id";
        List<Course> courses = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Course course = mapResultSetToCourse(rs);
                loadEnrollments(course, conn);
                courses.add(course);
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all courses: " + e.getMessage(), e);
        }
        
        return courses;
    }
    
    /**
     * Deletes a course by ID.
     * 
     * @param id The course ID
     * @return true if deleted, false otherwise
     */
    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting course: " + e.getMessage(), e);
        }
    }
    
    /**
     * Checks if a course exists by ID.
     * 
     * @param id The course ID
     * @return true if exists, false otherwise
     */
    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM courses WHERE course_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error checking course existence: " + e.getMessage(), e);
        }
        
        return false;
    }
    
    /**
     * Maps a ResultSet row to a Course object.
     * 
     * @param rs The ResultSet
     * @return Course object
     * @throws SQLException if mapping fails
     */
    private Course mapResultSetToCourse(ResultSet rs) throws SQLException {
        String courseId = rs.getString("course_id");
        String courseName = rs.getString("course_name");
        String courseCode = rs.getString("course_code");
        
        Course course = new Course(courseId, courseName, courseCode);
        
        // Load teacher if exists
        String teacherId = rs.getString("teacher_id");
        if (teacherId != null) {
            Teacher teacher = loadTeacher(teacherId, rs.getStatement().getConnection());
            course.setTeacher(teacher);
        }
        
        return course;
    }
    
    /**
     * Loads a teacher from the database.
     * 
     * @param teacherId The teacher ID
     * @param conn The database connection
     * @return Teacher object
     * @throws SQLException if loading fails
     */
    private Teacher loadTeacher(String teacherId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM teachers WHERE teacher_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, teacherId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString("teacher_id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    String department = rs.getString("department");
                    
                    return new Teacher(id, name, email, department);
                }
            }
        }
        
        // Teacher not found - throw exception instead of creating dummy
        throw new SQLException("Teacher not found: " + teacherId);
    }
    
    /**
     * Loads student enrollments for a course.
     * 
     * @param course The course
     * @param conn The database connection
     * @throws SQLException if loading fails
     */
    private void loadEnrollments(Course course, Connection conn) throws SQLException {
        String sql = "SELECT s.* FROM students s " +
                     "INNER JOIN course_enrollments ce ON s.student_id = ce.student_id " +
                     "WHERE ce.course_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, course.getCourseId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String studentId = rs.getString("student_id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    String enrollmentNumber = rs.getString("enrollment_number");
                    
                    com.attendance.model.Student student = 
                        new com.attendance.model.Student(studentId, name, email, enrollmentNumber);
                    course.addStudent(student);
                }
            }
        }
    }
    
    /**
     * Saves student enrollments for a course.
     * 
     * @param course The course
     * @throws SQLException if saving fails
     */
    private void saveEnrollments(Course course) throws SQLException {
        String deleteSql = "DELETE FROM course_enrollments WHERE course_id = ?";
        String insertSql = "INSERT INTO course_enrollments (student_id, course_id) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Delete existing enrollments
            try (PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
                stmt.setString(1, course.getCourseId());
                stmt.executeUpdate();
            }
            
            // Insert new enrollments
            try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                for (com.attendance.model.Student student : course.getEnrolledStudents()) {
                    stmt.setString(1, student.getId());
                    stmt.setString(2, course.getCourseId());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }
        }
    }
}

