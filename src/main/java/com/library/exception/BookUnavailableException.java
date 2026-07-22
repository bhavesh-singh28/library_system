package com.library.exception;

/**
 * Thrown when a book cannot be issued because no copies are available.
 */
public class BookUnavailableException extends Exception {
    public BookUnavailableException(String message) {
        super(message);
    }
}
