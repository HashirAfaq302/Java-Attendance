package com.attendance.repository;

import com.attendance.model.Course;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of repository for Course entities.
 * Uses HashMap for storage, demonstrating use of collections.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class InMemoryCourseRepository implements Repository<Course, String> {
    
    /** Map to store courses by ID */
    private Map<String, Course> courses;
    
    /**
     * Constructor for InMemoryCourseRepository.
     */
    public InMemoryCourseRepository() {
        this.courses = new HashMap<>();
    }
    
    /**
     * Saves a course entity.
     * 
     * @param course The course to save
     * @return The saved course
     */
    @Override
    public Course save(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        courses.put(course.getCourseId(), course);
        return course;
    }
    
    /**
     * Finds a course by ID.
     * 
     * @param id The course ID
     * @return Optional containing the course if found
     */
    @Override
    public Optional<Course> findById(String id) {
        return Optional.ofNullable(courses.get(id));
    }
    
    /**
     * Finds all courses.
     * 
     * @return List of all courses
     */
    @Override
    public List<Course> findAll() {
        return new ArrayList<>(courses.values());
    }
    
    /**
     * Deletes a course by ID.
     * 
     * @param id The course ID
     * @return true if deleted, false otherwise
     */
    @Override
    public boolean deleteById(String id) {
        return courses.remove(id) != null;
    }
    
    /**
     * Checks if a course exists by ID.
     * 
     * @param id The course ID
     * @return true if exists, false otherwise
     */
    @Override
    public boolean existsById(String id) {
        return courses.containsKey(id);
    }
}

