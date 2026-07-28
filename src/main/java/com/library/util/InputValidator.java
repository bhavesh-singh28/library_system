package com.library.util;

import java.util.regex.Pattern;

/**
 * Utility class for validating user inputs such as emails, phone numbers, and ISBN formats.
 */
public class InputValidator {

    // Regex for typical email matching
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$"
    );

    // Regex for phone numbers (allows starting with +, and 10 to 15 digits total)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?[0-9]{10,15}$"
    );

    // Regex for ISBN (ISBN-10 or ISBN-13 format, ignoring hyphens/spaces)
    private static final Pattern ISBN_PATTERN = Pattern.compile(
            "^(?:\\d{9}[0-9Xx]|\\d{13})$"
    );

    /**
     * Validates if the given email is in correct format.
     */
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates if the given phone number is in correct format.
     * Removes spaces and hyphens before running regex.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String cleanPhone = phone.replaceAll("[\\s-]", "");
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }

    /**
     * Validates if the given ISBN-10 or ISBN-13 is valid.
     * Removes spaces and hyphens before running regex.
     */
    public static boolean isValidIsbn(String isbn) {
        if (isbn == null) {
            return false;
        }
        String cleanIsbn = isbn.replaceAll("[\\s-]", "");
        return ISBN_PATTERN.matcher(cleanIsbn).matches();
    }

    /**
     * Validates if string is not null or empty.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates if integer value is positive.
     */
    public static boolean isPositive(int val) {
        return val > 0;
    }

    /**
     * Validates if integer value is non-negative.
     */
    public static boolean isNonNegative(int val) {
        return val >= 0;
    }

    /**
     * Validates if the given email belongs to a specific domain.
     */
    public static boolean isValidEmailFromDomain(String email, String domain) {
        if (!isValidEmail(email) || domain == null) {
            return false;
        }
        return email.trim().toLowerCase().endsWith("@" + domain.trim().toLowerCase());
    }
}
