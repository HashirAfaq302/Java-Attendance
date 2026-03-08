package com.attendance.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Student in the attendance management system.
 * Inherits from Person class, demonstrating inheritance.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class Student extends Person {
    
    /** Student's enrollment number */
    private String enrollmentNumber;
    
    /** List of courses the student is enrolled in (Association relationship) */
    private List<Course> enrolledCourses;
    
    /**
     * Constructor for Student class.
     * 
     * @param id Unique identifier for the student
     * @param name Full name of the student
     * @param email Email address of the student
     * @param enrollmentNumber Student's enrollment number
     */
    public Student(String id, String name, String email, String enrollmentNumber) {
        super(id, name, email);
        this.enrollmentNumber = enrollmentNumber;
        this.enrolledCourses = new ArrayList<>();
    }
    
    /**
     * Gets the enrollment number of the student.
     * 
     * @return The student's enrollment number
     */
    public String getEnrollmentNumber() {
        return enrollmentNumber;
    }
    
    /**
     * Sets the enrollment number of the student.
     * 
     * @param enrollmentNumber The student's enrollment number to set
     */
    public void setEnrollmentNumber(String enrollmentNumber) {
        this.enrollmentNumber = enrollmentNumber;
    }
    
    /**
     * Gets the list of courses the student is enrolled in.
     * 
     * @return List of Course objects
     */
    public List<Course> getEnrolledCourses() {
        return new ArrayList<>(enrolledCourses); // Return copy for encapsulation
    }
    
    /**
     * Enrolls the student in a course.
     * Demonstrates association relationship.
     * 
     * @param course The course to enroll in
     */
    public void enrollInCourse(Course course) {
        if (course != null && !enrolledCourses.contains(course)) {
            enrolledCourses.add(course);
        }
    }
    
    /**
     * Unenrolls the student from a course.
     * 
     * @param course The course to unenroll from
     */
    public void unenrollFromCourse(Course course) {
        enrolledCourses.remove(course);
    }
    
    /**
     * Checks if the student is enrolled in a specific course.
     * 
     * @param courseId The ID of the course to check
     * @return true if enrolled, false otherwise
     */
    public boolean isEnrolledInCourse(String courseId) {
        return enrolledCourses.stream()
                .anyMatch(course -> course.getCourseId().equals(courseId));
    }
    
    /**
     * Gets the role of the person (Student).
     * Implements abstract method from Person class.
     * 
     * @return "Student"
     */
    @Override
    public String getRole() {
        return "Student";
    }
    
    /**
     * Returns a string representation of the student.
     * 
     * @return String representation of the student
     */
    @Override
    public String toString() {
        return "Student{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", enrollmentNumber='" + enrollmentNumber + '\'' +
                ", enrolledCourses=" + enrolledCourses.size() +
                '}';
    }
}

