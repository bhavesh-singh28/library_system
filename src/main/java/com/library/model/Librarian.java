package com.library.model;

/**
 * Class representing a Librarian user.
 * Demonstrates Inheritance.
 */
public class Librarian extends User {

    public Librarian(int id, String username, String passwordHash, String salt, String email, String phone) {
        super(id, username, passwordHash, salt, email, phone, "LIBRARIAN");
    }

    @Override
    public void displayDashboard() {
        System.out.println("\n=================================");
        System.out.println("   LIBRARIAN DASHBOARD           ");
        System.out.println("=================================");
        System.out.println("Welcome, " + getUsername() + " (Librarian)");
        System.out.println("You have standard checkout/return, catalog search, and member query access.");
    }
}
