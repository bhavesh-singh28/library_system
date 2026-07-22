package com.library.model;

/**
 * Class representing an Administrator user.
 * Demonstrates Inheritance.
 */
public class Admin extends User {

    public Admin(int id, String username, String passwordHash, String salt, String email, String phone) {
        super(id, username, passwordHash, salt, email, phone, "ADMIN");
    }

    @Override
    public void displayDashboard() {
        System.out.println("\n=================================");
        System.out.println("   ADMINISTRATOR DASHBOARD       ");
        System.out.println("=================================");
        System.out.println("Welcome, " + getUsername() + " (Admin)");
        System.out.println("You have full read/write privileges on catalogs, members, and reports.");
    }
}
