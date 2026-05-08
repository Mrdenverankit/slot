package com.slotsync.dao;

import com.slotsync.db.DBConnection;
import com.slotsync.model.SupportQuery;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupportQueryDAO {

    private static final String JOIN_SQL =
            "SELECT q.*, u.name AS user_name, u.email AS user_email " +
            "FROM support_queries q LEFT JOIN users u ON u.id = q.user_id ";

    public boolean create(SupportQuery q) throws SQLException {
        String sql = "INSERT INTO support_queries(user_id, subject, message, status) VALUES(?,?,?,'OPEN')";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, q.getUserId());
            ps.setString(2, q.getSubject());
            ps.setString(3, q.getMessage());
            return ps.executeUpdate() > 0;
        }
    }

    public List<SupportQuery> findByUser(int userId) throws SQLException {
        List<SupportQuery> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(
                     JOIN_SQL + "WHERE q.user_id = ? ORDER BY q.created_at DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<SupportQuery> findAll() throws SQLException {
        List<SupportQuery> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(JOIN_SQL + "ORDER BY q.created_at DESC")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean reply(int id, String reply) throws SQLException {
        String sql = "UPDATE support_queries SET reply=?, status='RESOLVED', replied_at=NOW() WHERE id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, reply);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM support_queries WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countOpen() throws SQLException {
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM support_queries WHERE status='OPEN'")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private SupportQuery mapRow(ResultSet rs) throws SQLException {
        SupportQuery q = new SupportQuery();
        q.setId(rs.getInt("id"));
        q.setUserId(rs.getInt("user_id"));
        q.setUserName(rs.getString("user_name"));
        q.setUserEmail(rs.getString("user_email"));
        q.setSubject(rs.getString("subject"));
        q.setMessage(rs.getString("message"));
        q.setStatus(rs.getString("status"));
        q.setReply(rs.getString("reply"));
        q.setCreatedAt(rs.getTimestamp("created_at"));
        q.setRepliedAt(rs.getTimestamp("replied_at"));
        return q;
    }
}
