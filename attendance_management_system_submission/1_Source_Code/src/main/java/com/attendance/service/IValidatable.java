package com.attendance.service;

/**
 * Interface for objects that can be validated.
 * This interface demonstrates the Interface Segregation Principle (ISP) from SOLID.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public interface IValidatable {
    
    /**
     * Validates the object and returns true if valid.
     * 
     * @return true if the object is valid, false otherwise
     */
    boolean isValid();
}

