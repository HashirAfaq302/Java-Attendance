package com.attendance.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for Course model.
 * Tests course relationships with teacher and students.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
class CourseTest {
    
    private Course course;
    private Teacher teacher;
    private Student student;
    
    /**
     * Sets up test fixtures before each test method.
     */
    @BeforeEach
    void setUp() {
        course = new Course("CS101", "Introduction to Programming", "CS101");
        teacher = new Teacher("T001", "Dr. John Smith", "john@university.edu", "Computer Science");
        student = new Student("S001", "Alice Johnson", "alice@student.edu", "ENR001");
    }
    
    /**
     * Tests course creation and getters.
     */
    @Test
    void testCourseCreation() {
        assertEquals("CS101", course.getCourseId());
        assertEquals("Introduction to Programming", course.getCourseName());
        assertEquals("CS101", course.getCourseCode());
    }
    
    /**
     * Tests assigning teacher to course.
     */
    @Test
    void testSetTeacher() {
        course.setTeacher(teacher);
        
        assertEquals(teacher, course.getTeacher());
        assertTrue(teacher.getCourses().contains(course));
    }
    
    /**
     * Tests adding student to course.
     */
    @Test
    void testAddStudent() {
        course.addStudent(student);
        
        assertTrue(course.getEnrolledStudents().contains(student));
        assertTrue(course.hasStudent("S001"));
        assertTrue(student.getEnrolledCourses().contains(course));
    }
    
    /**
     * Tests removing student from course.
     */
    @Test
    void testRemoveStudent() {
        course.addStudent(student);
        assertTrue(course.hasStudent("S001"));
        
        course.removeStudent(student);
        assertFalse(course.hasStudent("S001"));
        assertFalse(student.getEnrolledCourses().contains(course));
    }
}

