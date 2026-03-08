package com.attendance.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface for CRUD operations.
 * This interface demonstrates the Open-Closed Principle (OCP) from SOLID.
 * 
 * @param <T> The type of entity managed by this repository
 * @param <ID> The type of the entity's identifier
 * @author Attendance Management System
 * @version 1.0
 */
public interface Repository<T, ID> {
    
    /**
     * Saves an entity.
     * 
     * @param entity The entity to save
     * @return The saved entity
     */
    T save(T entity);
    
    /**
     * Finds an entity by its ID.
     * 
     * @param id The ID of the entity
     * @return Optional containing the entity if found, empty otherwise
     */
    Optional<T> findById(ID id);
    
    /**
     * Finds all entities.
     * 
     * @return List of all entities
     */
    List<T> findAll();
    
    /**
     * Deletes an entity by its ID.
     * 
     * @param id The ID of the entity to delete
     * @return true if deleted, false otherwise
     */
    boolean deleteById(ID id);
    
    /**
     * Checks if an entity exists by its ID.
     * 
     * @param id The ID of the entity
     * @return true if exists, false otherwise
     */
    boolean existsById(ID id);
}

