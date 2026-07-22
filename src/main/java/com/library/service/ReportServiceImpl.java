package com.library.service;

import com.library.dao.IssuedBookDAO;
import com.library.exception.DatabaseException;
import com.library.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Service implementation containing database aggregation logic for dashboard reporting.
 */
public class ReportServiceImpl implements ReportService {

    private final IssuedBookDAO issuedBookDAO;

    public ReportServiceImpl(IssuedBookDAO issuedBookDAO) {
        this.issuedBookDAO = issuedBookDAO;
    }

    @Override
    public Map<String, Integer> getLibraryStatistics() {
        Map<String, Integer> stats = new HashMap<>();

        String bookStatsSql = "SELECT COUNT(*) as unique_titles, COALESCE(SUM(total_copies), 0) as total_copies, COALESCE(SUM(available_copies), 0) as available_copies FROM books";
        String memberStatsSql = "SELECT COUNT(*) as total_members FROM members";

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            
            // 1. Fetch Book Metrics
            try (PreparedStatement pstmt = conn.prepareStatement(bookStatsSql);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("Total Unique Titles", rs.getInt("unique_titles"));
                    stats.put("Total Inventory Copies", rs.getInt("total_copies"));
                    stats.put("Available Copies", rs.getInt("available_copies"));
                }
            }

            // 2. Fetch Member Metrics
            try (PreparedStatement pstmt = conn.prepareStatement(memberStatsSql);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("Registered Members", rs.getInt("total_members"));
                }
            }

            // 3. Fetch Checkout Metrics via IssuedBookDAO
            stats.put("Currently Issued Books", issuedBookDAO.getIssuedBooksCount());
            stats.put("Overdue Checkouts", issuedBookDAO.getOverdueCount());

        } catch (SQLException e) {
            throw new DatabaseException("Failed to compile library statistics reports", e);
        }

        return stats;
    }
}
