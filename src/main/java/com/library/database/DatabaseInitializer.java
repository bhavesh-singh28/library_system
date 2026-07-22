package com.library.database;

import com.library.exception.DatabaseException;
import com.library.util.DatabaseConnection;
import com.library.util.PasswordHasher;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Automates creation of database schema tables and seeds default user credentials on application startup.
 */
public class DatabaseInitializer {

    /**
     * Initializes the database by executing structural scripts and seeding basic records.
     */
    public static void initializeDatabase() {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            executeSqlScript(conn, "schema.sql");
            seedDefaultUsers(conn);
        } catch (Exception e) {
            throw new DatabaseException("Failed to run database initialization checks", e);
        }
    }

    /**
     * Reads a script from standard resources path, partitions it into statements, and executes them.
     */
    private static void executeSqlScript(Connection conn, String scriptPath) throws Exception {
        try (InputStream is = DatabaseInitializer.class.getClassLoader().getResourceAsStream(scriptPath)) {
            if (is == null) {
                throw new DatabaseException("Required schema resource script not found: " + scriptPath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String sql = reader.lines().collect(Collectors.joining("\n"));
                
                // Strip SQL comments
                sql = sql.replaceAll("(?m)^--.*$", "");
                
                // Split statements on semicolon
                String[] statements = sql.split(";");
                try (Statement stmt = conn.createStatement()) {
                    for (String sqlStmt : statements) {
                        String trimmed = sqlStmt.trim();
                        if (!trimmed.isEmpty()) {
                            stmt.execute(trimmed);
                        }
                    }
                }
            }
        }
    }

    /**
     * Programmatically seeds standard role accounts if no accounts are present.
     */
    private static void seedDefaultUsers(Connection conn) throws Exception {
        boolean hasUsers = false;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next()) {
                hasUsers = rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            // Table might not exist or connection failed, skip seeding
            return;
        }

        if (!hasUsers) {
            // Default Administrator Seed
            String adminSalt = PasswordHasher.generateSalt();
            String adminHash = PasswordHasher.hashPassword("admin123", adminSalt);
            insertUser(conn, "admin", adminHash, adminSalt, "admin@library.com", "1234567890", "ADMIN");

            // Default Librarian Seed
            String libSalt = PasswordHasher.generateSalt();
            String libHash = PasswordHasher.hashPassword("lib123", libSalt);
            insertUser(conn, "librarian", libHash, libSalt, "librarian@library.com", "0987654321", "LIBRARIAN");

            System.out.println("[Database Initializer] Seeded default users:");
            System.out.println("  Admin: Username 'admin' | Password 'admin123'");
            System.out.println("  Librarian: Username 'librarian' | Password 'lib123'");
        }
    }

    private static void insertUser(Connection conn, String username, String hash, String salt, String email, String phone, String role) throws Exception {
        String sql = "INSERT INTO users (username, password_hash, salt, email, phone, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, hash);
            pstmt.setString(3, salt);
            pstmt.setString(4, email);
            pstmt.setString(5, phone);
            pstmt.setString(6, role);
            pstmt.executeUpdate();
        }
    }
}
