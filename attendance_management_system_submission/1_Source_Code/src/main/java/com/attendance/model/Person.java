package com.attendance.model;

/**
 * Abstract base class representing a person in the attendance management system.
 * This class demonstrates inheritance and polymorphism principles.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public abstract class Person {
    
    /** Unique identifier for the person */
    protected String id;
    
    /** Full name of the person */
    protected String name;
    
    /** Email address of the person */
    protected String email;
    
    /**
     * Constructor for Person class.
     * 
     * @param id Unique identifier for the person
     * @param name Full name of the person
     * @param email Email address of the person
     */
    public Person(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }
    
    /**
     * Gets the unique identifier of the person.
     * 
     * @return The person's ID
     */
    public String getId() {
        return id;
    }
    
    /**
     * Sets the unique identifier of the person.
     * 
     * @param id The person's ID to set
     */
    public void setId(String id) {
        this.id = id;
    }
    
    /**
     * Gets the name of the person.
     * 
     * @return The person's name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the name of the person.
     * 
     * @param name The person's name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets the email address of the person.
     * 
     * @return The person's email
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Sets the email address of the person.
     * 
     * @param email The person's email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Abstract method to get the role of the person.
     * This demonstrates polymorphism - each subclass must implement this.
     * 
     * @return The role of the person (e.g., "Teacher", "Student")
     */
    public abstract String getRole();
    
    /**
     * Returns a string representation of the person.
     * 
     * @return String representation containing id, name, and email
     */
    @Override
    public String toString() {
        return "Person{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + getRole() + '\'' +
                '}';
    }
}

