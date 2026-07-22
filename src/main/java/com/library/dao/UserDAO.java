package com.library.dao;

import com.library.model.User;

/**
 * Interface defining operations for User data access.
 * Demonstrates Abstraction.
 */
public interface UserDAO {
    
    /**
     * Finds a user by their username.
     *
     * @param username The username to look up.
     * @return The User object or null if not found.
     */
    User findByUsername(String username);

    /**
     * Adds a new user to the system.
     *
     * @param user The User details.
     */
    void add(User user);
}
