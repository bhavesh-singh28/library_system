package com.library.service;

import com.library.dao.UserDAO;
import com.library.exception.InvalidUserException;
import com.library.model.Admin;
import com.library.model.Librarian;
import com.library.model.User;
import com.library.util.InputValidator;
import com.library.util.PasswordHasher;

/**
 * Service implementation containing logic for authenticating and registering users.
 */
public class UserServiceImpl implements UserService {

    private final UserDAO userDAO;

    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public User login(String username, String password) throws InvalidUserException {
        if (!InputValidator.isNotEmpty(username) || !InputValidator.isNotEmpty(password)) {
            throw new InvalidUserException("Username and Password credentials cannot be empty.");
        }
        User user = userDAO.findByUsername(username);
        if (user == null) {
            throw new InvalidUserException("Authentication failed: User '" + username + "' not found.");
        }
        if (!PasswordHasher.verifyPassword(password, user.getPasswordHash(), user.getSalt())) {
            throw new InvalidUserException("Authentication failed: Incorrect password.");
        }
        return user;
    }

    @Override
    public void registerUser(String username, String password, String email, String phone, String role) {
        if (!InputValidator.isNotEmpty(username)) {
            throw new IllegalArgumentException("Username registration field cannot be empty.");
        }
        if (!InputValidator.isNotEmpty(password)) {
            throw new IllegalArgumentException("Password registration field cannot be empty.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new IllegalArgumentException("Registration failed: Invalid email address format.");
        }
        if (!InputValidator.isValidPhone(phone)) {
            throw new IllegalArgumentException("Registration failed: Phone number must contain 10-15 digits.");
        }
        if (!"ADMIN".equalsIgnoreCase(role) && !"LIBRARIAN".equalsIgnoreCase(role)) {
            throw new IllegalArgumentException("Registration failed: Role must be either ADMIN or LIBRARIAN.");
        }
        if (userDAO.findByUsername(username) != null) {
            throw new IllegalArgumentException("Registration failed: Username '" + username + "' is already taken.");
        }

        // Secure password hashing with salt
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(password, salt);

        User newUser;
        if ("ADMIN".equalsIgnoreCase(role)) {
            newUser = new Admin(0, username, hash, salt, email, phone);
        } else {
            newUser = new Librarian(0, username, hash, salt, email, phone);
        }
        userDAO.add(newUser);
    }
}
