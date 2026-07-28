package com.library.exception;

/**
 * Thrown when user credentials or authorization is invalid.
 */
public class InvalidUserException extends Exception {
    public InvalidUserException(String message) {
        super(message);
    }

    public InvalidUserException(String message, Throwable cause) {
        super(message, cause);
    }
}
