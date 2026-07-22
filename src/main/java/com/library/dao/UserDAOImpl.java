package com.library.dao;

import com.library.exception.DatabaseException;
import com.library.model.Admin;
import com.library.model.Librarian;
import com.library.model.User;
import com.library.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * JDBC implementation of UserDAO.
 * Uses try-with-resources for resource management and wraps SQLExceptions.
 */
public class UserDAOImpl implements UserDAO {

    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String passwordHash = rs.getString("password_hash");
                    String salt = rs.getString("salt");
                    String email = rs.getString("email");
                    String phone = rs.getString("phone");
                    String role = rs.getString("role");

                    // Polymorphic instantiation based on user database role
                    if ("ADMIN".equalsIgnoreCase(role)) {
                        return new Admin(id, username, passwordHash, salt, email, phone);
                    } else {
                        return new Librarian(id, username, passwordHash, salt, email, phone);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error seeking user with username: " + username, e);
        }
        return null;
    }

    @Override
    public void add(User user) {
        String sql = "INSERT INTO users (username, password_hash, salt, email, phone, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getSalt());
            pstmt.setString(4, user.getEmail());
            pstmt.setString(5, user.getPhone());
            pstmt.setString(6, user.getRole());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error persisting new user: " + user.getUsername(), e);
        }
    }
}
