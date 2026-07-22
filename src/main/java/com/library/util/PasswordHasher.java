package com.library.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for hashing and verifying user passwords using SHA-256 with a salt.
 */
public class PasswordHasher {

    /**
     * Generates a cryptographically strong 16-byte random salt.
     *
     * @return Base64-encoded salt string.
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hashes a password combined with a salt using SHA-256.
     *
     * @param password The plain text password.
     * @param salt     The Base64-encoded salt.
     * @return Base64-encoded password hash.
     */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // Add salt to the digest
            digest.update(Base64.getDecoder().decode(salt));
            // Add password bytes
            byte[] hashedBytes = digest.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashedBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    /**
     * Verifies if a given password matches the stored hash when combined with the salt.
     *
     * @param password     The plain text password to check.
     * @param storedHash   The Base64-encoded hash from the database.
     * @param storedSalt   The Base64-encoded salt from the database.
     * @return true if the password is valid, false otherwise.
     */
    public static boolean verifyPassword(String password, String storedHash, String storedSalt) {
        String calculatedHash = hashPassword(password, storedSalt);
        return calculatedHash.equals(storedHash);
    }
}
