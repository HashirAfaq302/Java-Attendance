package com.attendance.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Teacher in the attendance management system.
 * Inherits from Person class, demonstrating inheritance.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class Teacher extends Person {
    
    /** Department where the teacher works */
    private String department;
    
    /** List of courses taught by this teacher (Association relationship) */
    private List<Course> courses;
    
    /**
     * Constructor for Teacher class.
     * 
     * @param id Unique identifier for the teacher
     * @param name Full name of the teacher
     * @param email Email address of the teacher
     * @param department Department where the teacher works
     */
    public Teacher(String id, String name, String email, String department) {
        super(id, name, email);
        this.department = department;
        this.courses = new ArrayList<>();
    }
    
    /**
     * Gets the department of the teacher.
     * 
     * @return The teacher's department
     */
    public String getDepartment() {
        return department;
    }
    
    /**
     * Sets the department of the teacher.
     * 
     * @param department The teacher's department to set
     */
    public void setDepartment(String department) {
        this.department = department;
    }
    
    /**
     * Gets the list of courses taught by this teacher.
     * 
     * @return List of Course objects
     */
    public List<Course> getCourses() {
        return new ArrayList<>(courses); // Return copy for encapsulation
    }
    
    /**
     * Adds a course to the teacher's course list.
     * Demonstrates association relationship.
     * 
     * @param course The course to add
     */
    public void addCourse(Course course) {
        if (course != null && !courses.contains(course)) {
            courses.add(course);
        }
    }
    
    /**
     * Removes a course from the teacher's course list.
     * 
     * @param course The course to remove
     */
    public void removeCourse(Course course) {
        courses.remove(course);
    }
    
    /**
     * Gets the role of the person (Teacher).
     * Implements abstract method from Person class.
     * 
     * @return "Teacher"
     */
    @Override
    public String getRole() {
        return "Teacher";
    }
    
    /**
     * Returns a string representation of the teacher.
     * 
     * @return String representation of the teacher
     */
    @Override
    public String toString() {
        return "Teacher{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", department='" + department + '\'' +
                ", courses=" + courses.size() +
                '}';
    }
}

