package com.fooddonation.dao;

import java.util.List;

/**
 * Generic DAO interface using generics.
 */
public interface GenericDAO<T> {

    /**
     * Insert a new entity.
     * @return the generated ID
     */
    int insert(T entity) throws Exception;

    /**
     * Update an existing entity.
     */
    void update(T entity) throws Exception;

    /**
     * Delete an entity by ID.
     */
    void delete(int id) throws Exception;

    /**
     * Find an entity by ID.
     */
    T findById(int id) throws Exception;

    /**
     * Find all entities.
     * @return List of entities
     */
    List<T> findAll() throws Exception;
}
