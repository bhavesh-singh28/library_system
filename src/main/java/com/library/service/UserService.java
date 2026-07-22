package com.library.service;

import com.library.exception.InvalidUserException;
import com.library.model.User;

/**
 * Interface defining services for User authentication and management.
 * Demonstrates Abstraction.
 */
public interface UserService {

    /**
     * Authenticates a user based on username and password.
     *
     * @param username The username input.
     * @param password The clear-text password input.
     * @return The authenticated User subclass (Admin or Librarian).
     * @throws InvalidUserException if credentials do not match or user is not found.
     */
    User login(String username, String password) throws InvalidUserException;

    /**
     * Registers a new user.
     *
     * @param username User identifier.
     * @param password Plain-text password to hash.
     * @param email    Contact email.
     * @param phone    Contact phone.
     * @param role     User role (ADMIN or LIBRARIAN).
     * @throws IllegalArgumentException if validation checks fail or username exists.
     */
    void registerUser(String username, String password, String email, String phone, String role);
}
