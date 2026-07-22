package com.library.dao;

import com.library.exception.DatabaseException;
import com.library.model.Member;
import com.library.util.DatabaseConnection;
import com.library.util.DateUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of MemberDAO.
 */
public class MemberDAOImpl implements MemberDAO {

    @Override
    public void add(Member member) {
        String sql = "INSERT INTO members (member_id, name, email, phone, registered_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, member.getMemberId());
            pstmt.setString(2, member.getName());
            pstmt.setString(3, member.getEmail());
            pstmt.setString(4, member.getPhone());
            pstmt.setDate(5, DateUtil.toSqlDate(member.getRegisteredDate()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error adding member: " + member.getName(), e);
        }
    }

    @Override
    public void update(Member member) {
        String sql = "UPDATE members SET member_id = ?, name = ?, email = ?, phone = ?, registered_date = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, member.getMemberId());
            pstmt.setString(2, member.getName());
            pstmt.setString(3, member.getEmail());
            pstmt.setString(4, member.getPhone());
            pstmt.setDate(5, DateUtil.toSqlDate(member.getRegisteredDate()));
            pstmt.setInt(6, member.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating member with ID: " + member.getId(), e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM members WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting member with ID: " + id, e);
        }
    }

    @Override
    public Member findById(int id) {
        String sql = "SELECT * FROM members WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToMember(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding member by ID: " + id, e);
        }
        return null;
    }

    @Override
    public Member findByMemberId(String memberId) {
        String sql = "SELECT * FROM members WHERE member_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToMember(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding member by Member ID: " + memberId, e);
        }
        return null;
    }

    @Override
    public List<Member> findAll() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                members.add(mapRowToMember(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error listing all members", e);
        }
        return members;
    }

    private Member mapRowToMember(ResultSet rs) throws SQLException {
        return new Member(
                rs.getInt("id"),
                rs.getString("member_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                DateUtil.toUtilDate(rs.getDate("registered_date"))
        );
    }
}
