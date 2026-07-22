package com.library.dao;

import com.library.exception.DatabaseException;
import com.library.model.Book;
import com.library.model.IssuedBook;
import com.library.model.Member;
import com.library.util.DatabaseConnection;
import com.library.util.DateUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of IssuedBookDAO using transactions.
 */
public class IssuedBookDAOImpl implements IssuedBookDAO {

    private static final String BASE_SELECT_SQL =
            "SELECT ib.id AS ib_id, ib.book_id, ib.member_id, ib.issue_date, ib.due_date, ib.return_date, ib.fine_amount, " +
            "b.isbn, b.title, b.author, b.publisher, b.published_year, b.total_copies, b.available_copies, " +
            "m.member_id AS m_member_id, m.name, m.email, m.phone, m.registered_date " +
            "FROM issued_books ib " +
            "JOIN books b ON ib.book_id = b.id " +
            "JOIN members m ON ib.member_id = m.id ";

    @Override
    public void issueBook(int bookId, int memberId, java.util.Date issueDate, java.util.Date dueDate) {
        String insertIssueSql = "INSERT INTO issued_books (book_id, member_id, issue_date, due_date, return_date, fine_amount) VALUES (?, ?, ?, ?, NULL, 0.00)";
        String updateBookSql = "UPDATE books SET available_copies = available_copies - 1 WHERE id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // 1. Insert checkout entry
            try (PreparedStatement pstmt1 = conn.prepareStatement(insertIssueSql)) {
                pstmt1.setInt(1, bookId);
                pstmt1.setInt(2, memberId);
                pstmt1.setDate(3, DateUtil.toSqlDate(issueDate));
                pstmt1.setDate(4, DateUtil.toSqlDate(dueDate));
                pstmt1.executeUpdate();
            }

            // 2. Reduce book copies
            try (PreparedStatement pstmt2 = conn.prepareStatement(updateBookSql)) {
                pstmt2.setInt(1, bookId);
                pstmt2.executeUpdate();
            }

            conn.commit(); // Commit transaction
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    throw new DatabaseException("Failed transaction rollback during book issue", ex);
                }
            }
            throw new DatabaseException("Database error during book issue execution", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    // Ignore close exception
                }
            }
        }
    }

    @Override
    public void returnBook(int issueId, java.util.Date returnDate, double fineAmount) {
        String selectBookIdSql = "SELECT book_id FROM issued_books WHERE id = ?";
        String updateIssueSql = "UPDATE issued_books SET return_date = ?, fine_amount = ? WHERE id = ?";
        String updateBookSql = "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // 1. Lookup book ID
            int bookId = -1;
            try (PreparedStatement pstmt0 = conn.prepareStatement(selectBookIdSql)) {
                pstmt0.setInt(1, issueId);
                try (ResultSet rs = pstmt0.executeQuery()) {
                    if (rs.next()) {
                        bookId = rs.getInt("book_id");
                    }
                }
            }

            if (bookId == -1) {
                throw new DatabaseException("Could not find checkout record to return with ID: " + issueId);
            }

            // 2. Update checkout record
            try (PreparedStatement pstmt1 = conn.prepareStatement(updateIssueSql)) {
                pstmt1.setDate(1, DateUtil.toSqlDate(returnDate));
                pstmt1.setDouble(2, fineAmount);
                pstmt1.setInt(3, issueId);
                pstmt1.executeUpdate();
            }

            // 3. Restore book copies count
            try (PreparedStatement pstmt2 = conn.prepareStatement(updateBookSql)) {
                pstmt2.setInt(1, bookId);
                pstmt2.executeUpdate();
            }

            conn.commit(); // Commit transaction
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new DatabaseException("Failed transaction rollback during book return", ex);
                }
            }
            throw new DatabaseException("Database error during book return execution", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    // Ignore close exception
                }
            }
        }
    }

    @Override
    public IssuedBook findActiveIssue(int bookId, int memberId) {
        String sql = BASE_SELECT_SQL + "WHERE ib.book_id = ? AND ib.member_id = ? AND ib.return_date IS NULL";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            pstmt.setInt(2, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToIssuedBook(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking active loan for Book ID: " + bookId + ", Member ID: " + memberId, e);
        }
        return null;
    }

    @Override
    public IssuedBook findById(int id) {
        String sql = BASE_SELECT_SQL + "WHERE ib.id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToIssuedBook(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding checkout transaction by ID: " + id, e);
        }
        return null;
    }

    @Override
    public List<IssuedBook> findOverdueIssues() {
        List<IssuedBook> list = new ArrayList<>();
        // Current date check in SQL
        String sql = BASE_SELECT_SQL + "WHERE ib.return_date IS NULL AND ib.due_date < CURRENT_DATE()";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToIssuedBook(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching overdue checkout lists", e);
        }
        return list;
    }

    @Override
    public List<IssuedBook> findActiveIssues() {
        List<IssuedBook> list = new ArrayList<>();
        String sql = BASE_SELECT_SQL + "WHERE ib.return_date IS NULL";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToIssuedBook(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error listing active loans", e);
        }
        return list;
    }

    @Override
    public List<IssuedBook> findAll() {
        List<IssuedBook> list = new ArrayList<>();
        String sql = BASE_SELECT_SQL;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToIssuedBook(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error listing all checkout transactions", e);
        }
        return list;
    }

    @Override
    public int getIssuedBooksCount() {
        String sql = "SELECT COUNT(*) FROM issued_books WHERE return_date IS NULL";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error counting issued books", e);
        }
        return 0;
    }

    @Override
    public int getOverdueCount() {
        String sql = "SELECT COUNT(*) FROM issued_books WHERE return_date IS NULL AND due_date < CURRENT_DATE()";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error counting overdue books", e);
        }
        return 0;
    }

    private IssuedBook mapRowToIssuedBook(ResultSet rs) throws SQLException {
        // Map composition objects
        Book book = new Book(
                rs.getInt("book_id"),
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("publisher"),
                rs.getInt("published_year"),
                rs.getInt("total_copies"),
                rs.getInt("available_copies")
        );

        Member member = new Member(
                rs.getInt("member_id"),
                rs.getString("m_member_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                DateUtil.toUtilDate(rs.getDate("registered_date"))
        );

        return new IssuedBook(
                rs.getInt("ib_id"),
                book,
                member,
                DateUtil.toUtilDate(rs.getDate("issue_date")),
                DateUtil.toUtilDate(rs.getDate("due_date")),
                DateUtil.toUtilDate(rs.getDate("return_date")),
                rs.getDouble("fine_amount")
        );
    }
}
