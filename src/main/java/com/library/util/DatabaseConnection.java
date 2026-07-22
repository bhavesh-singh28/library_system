package com.library.util;

import com.library.exception.DatabaseException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton database connection manager supporting properties-based settings and environment variable overrides.
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private String url;
    private String user;
    private String password;

    private DatabaseConnection() {
        // Load default properties from classpath
        Properties properties = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                properties.load(is);
                this.url = properties.getProperty("db.url");
                this.user = properties.getProperty("db.user");
                this.password = properties.getProperty("db.password");
            }
        } catch (IOException e) {
            // Properties file not found or couldn't be loaded, will fallback
        }

        // Apply environment variable overrides if present
        String envUrl = System.getenv("DB_URL");
        String envUser = System.getenv("DB_USER");
        String envPass = System.getenv("DB_PASSWORD");

        if (envUrl != null && !envUrl.trim().isEmpty()) {
            this.url = envUrl;
        }
        if (envUser != null && !envUser.trim().isEmpty()) {
            this.user = envUser;
        }
        if (envPass != null) {
            this.password = envPass;
        }

        // Load the MySQL JDBC Driver explicitly
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("MySQL JDBC Driver not found on classpath", e);
        }
    }

    /**
     * Retrieves the singleton instance of DatabaseConnection.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Establishes and returns a new Connection to the database.
     *
     * @return java.sql.Connection
     */
    public Connection getConnection() {
        if (url == null || user == null) {
            throw new DatabaseException("Database configuration is incomplete. URL or Username is null.");
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to database at: " + url, e);
        }
    }
}
