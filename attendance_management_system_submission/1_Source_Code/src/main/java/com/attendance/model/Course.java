package com.attendance.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Course in the attendance management system.
 * This class demonstrates aggregation relationships with Teacher and Students.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class Course {
    
    /** Unique course identifier */
    private String courseId;
    
    /** Course name */
    private String courseName;
    
    /** Course code (e.g., CS101) */
    private String courseCode;
    
    /** Teacher who teaches this course (Aggregation relationship) */
    private Teacher teacher;
    
    /** List of students enrolled in this course (Aggregation relationship) */
    private List<Student> enrolledStudents;
    
    /**
     * Constructor for Course class.
     * 
     * @param courseId Unique course identifier
     * @param courseName Name of the course
     * @param courseCode Course code
     */
    public Course(String courseId, String courseName, String courseCode) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.enrolledStudents = new ArrayList<>();
    }
    
    /**
     * Gets the course identifier.
     * 
     * @return The course ID
     */
    public String getCourseId() {
        return courseId;
    }
    
    /**
     * Sets the course identifier.
     * 
     * @param courseId The course ID to set
     */
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
    
    /**
     * Gets the course name.
     * 
     * @return The course name
     */
    public String getCourseName() {
        return courseName;
    }
    
    /**
     * Sets the course name.
     * 
     * @param courseName The course name to set
     */
    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }
    
    /**
     * Gets the course code.
     * 
     * @return The course code
     */
    public String getCourseCode() {
        return courseCode;
    }
    
    /**
     * Sets the course code.
     * 
     * @param courseCode The course code to set
     */
    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }
    
    /**
     * Gets the teacher assigned to this course.
     * 
     * @return The Teacher object
     */
    public Teacher getTeacher() {
        return teacher;
    }
    
    /**
     * Sets the teacher for this course.
     * 
     * @param teacher The Teacher object to assign
     */
    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
        if (teacher != null && !teacher.getCourses().contains(this)) {
            teacher.addCourse(this);
        }
    }
    
    /**
     * Gets the list of enrolled students.
     * 
     * @return List of Student objects
     */
    public List<Student> getEnrolledStudents() {
        return new ArrayList<>(enrolledStudents); // Return copy for encapsulation
    }
    
    /**
     * Adds a student to the course enrollment.
     * 
     * @param student The student to enroll
     */
    public void addStudent(Student student) {
        if (student != null && !enrolledStudents.contains(student)) {
            enrolledStudents.add(student);
            if (!student.getEnrolledCourses().contains(this)) {
                student.enrollInCourse(this);
            }
        }
    }
    
    /**
     * Removes a student from the course enrollment.
     * 
     * @param student The student to remove
     */
    public void removeStudent(Student student) {
        enrolledStudents.remove(student);
        if (student != null) {
            student.unenrollFromCourse(this);
        }
    }
    
    /**
     * Checks if a student is enrolled in this course.
     * 
     * @param studentId The ID of the student to check
     * @return true if enrolled, false otherwise
     */
    public boolean hasStudent(String studentId) {
        return enrolledStudents.stream()
                .anyMatch(student -> student.getId().equals(studentId));
    }
    
    /**
     * Returns a string representation of the course.
     * 
     * @return String representation of the course
     */
    @Override
    public String toString() {
        return "Course{" +
                "courseId='" + courseId + '\'' +
                ", courseName='" + courseName + '\'' +
                ", courseCode='" + courseCode + '\'' +
                ", teacher=" + (teacher != null ? teacher.getName() : "None") +
                ", enrolledStudents=" + enrolledStudents.size() +
                '}';
    }
}

