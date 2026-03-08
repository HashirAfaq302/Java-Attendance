package com.attendance.repository;

import com.attendance.model.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of repository for Student entities.
 * Uses HashMap for storage, demonstrating use of collections.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class InMemoryStudentRepository implements Repository<Student, String> {
    
    /** Map to store students by ID */
    private Map<String, Student> students;
    
    /**
     * Constructor for InMemoryStudentRepository.
     */
    public InMemoryStudentRepository() {
        this.students = new HashMap<>();
    }
    
    /**
     * Saves a student entity.
     * 
     * @param student The student to save
     * @return The saved student
     */
    @Override
    public Student save(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        students.put(student.getId(), student);
        return student;
    }
    
    /**
     * Finds a student by ID.
     * 
     * @param id The student ID
     * @return Optional containing the student if found
     */
    @Override
    public Optional<Student> findById(String id) {
        return Optional.ofNullable(students.get(id));
    }
    
    /**
     * Finds all students.
     * 
     * @return List of all students
     */
    @Override
    public List<Student> findAll() {
        return new ArrayList<>(students.values());
    }
    
    /**
     * Deletes a student by ID.
     * 
     * @param id The student ID
     * @return true if deleted, false otherwise
     */
    @Override
    public boolean deleteById(String id) {
        return students.remove(id) != null;
    }
    
    /**
     * Checks if a student exists by ID.
     * 
     * @param id The student ID
     * @return true if exists, false otherwise
     */
    @Override
    public boolean existsById(String id) {
        return students.containsKey(id);
    }
}

