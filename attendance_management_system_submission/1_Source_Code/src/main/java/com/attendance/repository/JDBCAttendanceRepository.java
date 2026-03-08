package com.attendance.repository;

import com.attendance.database.DatabaseConnection;
import com.attendance.model.AttendanceRecord;
import com.attendance.model.ClassSession;
import com.attendance.model.Course;
import com.attendance.model.Student;
import com.attendance.model.Teacher;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of repository for AttendanceRecord entities.
 * Provides full CRUD operations using MySQL database.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class JDBCAttendanceRepository implements Repository<AttendanceRecord, String> {
    
    /**
     * Saves an attendance record to the database.
     * 
     * @param record The attendance record to save
     * @return The saved record
     */
    @Override
    public AttendanceRecord save(AttendanceRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Attendance record cannot be null");
        }
        
        String sql = "INSERT INTO attendance_records " +
                     "(record_id, student_id, session_id, token, marked_at, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status = ?, marked_at = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, record.getRecordId());
            stmt.setString(2, record.getStudent().getId());
            stmt.setString(3, record.getSession().getSessionId());
            stmt.setString(4, record.getToken());
            stmt.setTimestamp(5, Timestamp.valueOf(record.getMarkedAt()));
            stmt.setString(6, record.getStatus().name());
            stmt.setString(7, record.getStatus().name());
            stmt.setTimestamp(8, Timestamp.valueOf(record.getMarkedAt()));
            
            stmt.executeUpdate();
            return record;
            
        } catch (SQLException e) {
            throw new RuntimeException("Error saving attendance record: " + e.getMessage(), e);
        }
    }
    
    /**
     * Finds an attendance record by ID.
     * 
     * @param id The record ID
     * @return Optional containing the record if found
     */
    @Override
    public Optional<AttendanceRecord> findById(String id) {
        String sql = "SELECT * FROM attendance_records WHERE record_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToRecord(rs, conn));
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding attendance record: " + e.getMessage(), e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Finds all attendance records.
     * 
     * @return List of all attendance records
     */
    @Override
    public List<AttendanceRecord> findAll() {
        String sql = "SELECT * FROM attendance_records ORDER BY marked_at DESC";
        List<AttendanceRecord> records = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                records.add(mapResultSetToRecord(rs, conn));
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding all attendance records: " + e.getMessage(), e);
        }
        
        return records;
    }
    
    /**
     * Deletes an attendance record by ID.
     * 
     * @param id The record ID
     * @return true if deleted, false otherwise
     */
    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM attendance_records WHERE record_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting attendance record: " + e.getMessage(), e);
        }
    }
    
    /**
     * Checks if an attendance record exists by ID.
     * 
     * @param id The record ID
     * @return true if exists, false otherwise
     */
    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM attendance_records WHERE record_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error checking attendance record existence: " + e.getMessage(), e);
        }
        
        return false;
    }
    
    /**
     * Finds all attendance records for a specific session.
     * 
     * @param sessionId The session ID
     * @return List of attendance records
     */
    public List<AttendanceRecord> findBySessionId(String sessionId) {
        String sql = "SELECT * FROM attendance_records WHERE session_id = ? ORDER BY marked_at";
        List<AttendanceRecord> records = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, sessionId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToRecord(rs, conn));
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding attendance by session: " + e.getMessage(), e);
        }
        
        return records;
    }
    
    /**
     * Finds all attendance records for a specific student.
     * 
     * @param studentId The student ID
     * @return List of attendance records
     */
    public List<AttendanceRecord> findByStudentId(String studentId) {
        String sql = "SELECT * FROM attendance_records WHERE student_id = ? ORDER BY marked_at DESC";
        List<AttendanceRecord> records = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToRecord(rs, conn));
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error finding attendance by student: " + e.getMessage(), e);
        }
        
        return records;
    }
    
    /**
     * Maps a ResultSet row to an AttendanceRecord object.
     * 
     * @param rs The ResultSet
     * @param conn The database connection
     * @return AttendanceRecord object
     * @throws SQLException if mapping fails
     */
    private AttendanceRecord mapResultSetToRecord(ResultSet rs, Connection conn) throws SQLException {
        String recordId = rs.getString("record_id");
        String studentId = rs.getString("student_id");
        String sessionId = rs.getString("session_id");
        String token = rs.getString("token");
        LocalDateTime markedAt = rs.getTimestamp("marked_at").toLocalDateTime();
        String statusStr = rs.getString("status");
        
        // Load student with enrollments
        Student student = loadStudent(studentId, conn);
        
        // Load session with full course data
        ClassSession session = loadSession(sessionId, conn);
        
        AttendanceRecord record = new AttendanceRecord(recordId, student, session, token);
        record.setMarkedAt(markedAt);
        record.setStatus(AttendanceRecord.AttendanceStatus.valueOf(statusStr));
        
        return record;
    }
    
    /**
     * Loads a student from the database with enrollments.
     * 
     * @param studentId The student ID
     * @param conn The database connection
     * @return Student object with enrollments loaded
     * @throws SQLException if loading fails
     */
    private Student loadStudent(String studentId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString("student_id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    String enrollmentNumber = rs.getString("enrollment_number");
                    
                    Student student = new Student(id, name, email, enrollmentNumber);
                    
                    // Load course enrollments
                    loadStudentEnrollments(student, conn);
                    
                    return student;
                }
            }
        }
        
        throw new SQLException("Student not found: " + studentId);
    }
    
    /**
     * Loads course enrollments for a student.
     * 
     * @param student The student
     * @param conn The database connection
     * @throws SQLException if loading fails
     */
    private void loadStudentEnrollments(Student student, Connection conn) throws SQLException {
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
                    
                    // Load teacher for course
                    String teacherId = rs.getString("teacher_id");
                    if (teacherId != null) {
                        Teacher teacher = loadTeacher(teacherId, conn);
                        course.setTeacher(teacher);
                    }
                    
                    student.enrollInCourse(course);
                }
            }
        }
    }
    
    /**
     * Loads a session from the database with full course data.
     * 
     * @param sessionId The session ID
     * @param conn The database connection
     * @return ClassSession object
     * @throws SQLException if loading fails
     */
    private ClassSession loadSession(String sessionId, Connection conn) throws SQLException {
        String sql = "SELECT cs.*, c.course_id, c.course_name, c.course_code, c.teacher_id " +
                     "FROM class_sessions cs " +
                     "LEFT JOIN courses c ON cs.course_id = c.course_id " +
                     "WHERE cs.session_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sessionId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String courseId = rs.getString("course_id");
                    Course course = null;
                    
                    if (courseId != null) {
                        course = loadCourse(courseId, conn);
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
        }
        
        throw new SQLException("Session not found: " + sessionId);
    }
    
    /**
     * Loads a course from the database with teacher and enrollments.
     * 
     * @param courseId The course ID
     * @param conn The database connection
     * @return Course object
     * @throws SQLException if loading fails
     */
    private Course loadCourse(String courseId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM courses WHERE course_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString("course_id");
                    String courseName = rs.getString("course_name");
                    String courseCode = rs.getString("course_code");
                    
                    Course course = new Course(id, courseName, courseCode);
                    
                    // Load teacher
                    String teacherId = rs.getString("teacher_id");
                    if (teacherId != null) {
                        Teacher teacher = loadTeacher(teacherId, conn);
                        course.setTeacher(teacher);
                    }
                    
                    // Load student enrollments
                    loadCourseEnrollments(course, conn);
                    
                    return course;
                }
            }
        }
        
        throw new SQLException("Course not found: " + courseId);
    }
    
    /**
     * Loads student enrollments for a course.
     * 
     * @param course The course
     * @param conn The database connection
     * @throws SQLException if loading fails
     */
    private void loadCourseEnrollments(Course course, Connection conn) throws SQLException {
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
                    
                    Student student = new Student(studentId, name, email, enrollmentNumber);
                    course.addStudent(student);
                }
            }
        }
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
}

