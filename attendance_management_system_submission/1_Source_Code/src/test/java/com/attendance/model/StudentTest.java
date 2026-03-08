package com.attendance.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for Student model.
 * Tests student enrollment and course relationships.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
class StudentTest {
    
    private Student student;
    private Course course;
    
    /**
     * Sets up test fixtures before each test method.
     */
    @BeforeEach
    void setUp() {
        student = new Student("S001", "Alice Johnson", "alice@student.edu", "ENR001");
        course = new Course("CS101", "Introduction to Programming", "CS101");
    }
    
    /**
     * Tests student creation and getters.
     */
    @Test
    void testStudentCreation() {
        assertEquals("S001", student.getId());
        assertEquals("Alice Johnson", student.getName());
        assertEquals("alice@student.edu", student.getEmail());
        assertEquals("ENR001", student.getEnrollmentNumber());
        assertEquals("Student", student.getRole());
    }
    
    /**
     * Tests student enrollment in course.
     */
    @Test
    void testEnrollInCourse() {
        student.enrollInCourse(course);
        
        assertTrue(student.getEnrolledCourses().contains(course));
        assertTrue(student.isEnrolledInCourse("CS101"));
    }
    
    /**
     * Tests student unenrollment from course.
     */
    @Test
    void testUnenrollFromCourse() {
        student.enrollInCourse(course);
        assertTrue(student.isEnrolledInCourse("CS101"));
        
        student.unenrollFromCourse(course);
        assertFalse(student.isEnrolledInCourse("CS101"));
    }
    
    /**
     * Tests duplicate enrollment prevention.
     */
    @Test
    void testDuplicateEnrollment() {
        student.enrollInCourse(course);
        student.enrollInCourse(course); // Try to enroll again
        
        assertEquals(1, student.getEnrolledCourses().size());
    }
}

