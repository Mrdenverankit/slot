package com.slotsync.dao;

import com.slotsync.db.DBConnection;
import com.slotsync.model.Booking;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookingDAO {

    private final SlotDAO slotDAO = new SlotDAO();

    /**
     * Create a booking. Reserves the slot atomically; if the slot is full
     * the booking is not created and false is returned.
     */
    public boolean create(Booking b) throws SQLException {
        if (!slotDAO.tryReserve(b.getSlotId())) return false;

        String sql = "INSERT INTO bookings(user_id, service_id, slot_id, notes, status) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getUserId());
            ps.setInt(2, b.getServiceId());
            ps.setInt(3, b.getSlotId());
            ps.setString(4, b.getNotes());
            ps.setString(5, b.getStatus() == null ? "CONFIRMED" : b.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cancel(int bookingId) throws SQLException {
        Booking b = findById(bookingId);
        if (b == null || "CANCELLED".equals(b.getStatus())) return false;
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("UPDATE bookings SET status='CANCELLED' WHERE id=?")) {
            ps.setInt(1, bookingId);
            int rows = ps.executeUpdate();
            if (rows > 0) slotDAO.release(b.getSlotId());
            return rows > 0;
        }
    }

    public boolean reschedule(int bookingId, int newSlotId) throws SQLException {
        Booking b = findById(bookingId);
        if (b == null) return false;
        if (!slotDAO.tryReserve(newSlotId)) return false;

        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("UPDATE bookings SET slot_id=?, status='CONFIRMED' WHERE id=?")) {
            ps.setInt(1, newSlotId);
            ps.setInt(2, bookingId);
            int rows = ps.executeUpdate();
            if (rows > 0) slotDAO.release(b.getSlotId());
            return rows > 0;
        }
    }

    public Booking findById(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM bookings WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Booking> findByUser(int userId) throws SQLException {
        return query(
            "SELECT b.*, s.name AS service_name, sl.slot_date, " +
            "  CONCAT(sl.start_time,' - ',sl.end_time) AS slot_time, u.name AS user_name " +
            "FROM bookings b " +
            "JOIN services s ON b.service_id = s.id " +
            "JOIN slots sl ON b.slot_id = sl.id " +
            "JOIN users u ON b.user_id = u.id " +
            "WHERE b.user_id = ? ORDER BY b.created_at DESC", userId);
    }

    public List<Booking> findAll() throws SQLException {
        return query(
            "SELECT b.*, s.name AS service_name, sl.slot_date, " +
            "  CONCAT(sl.start_time,' - ',sl.end_time) AS slot_time, u.name AS user_name " +
            "FROM bookings b " +
            "JOIN services s ON b.service_id = s.id " +
            "JOIN slots sl ON b.slot_id = sl.id " +
            "JOIN users u ON b.user_id = u.id " +
            "ORDER BY b.created_at DESC", null);
    }

    public int countAll() throws SQLException {
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM bookings WHERE status<>'CANCELLED'")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countToday() throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings b JOIN slots sl ON b.slot_id=sl.id " +
                     "WHERE sl.slot_date = CURDATE() AND b.status<>'CANCELLED'";
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countPending() throws SQLException {
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM bookings WHERE status='PENDING'")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public BigDecimal totalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(s.price),0) FROM bookings b " +
                     "JOIN services s ON b.service_id = s.id " +
                     "WHERE b.status IN ('CONFIRMED','COMPLETED')";
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public Map<String, Integer> popularServices(int limit) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT s.name, COUNT(*) AS cnt FROM bookings b " +
                     "JOIN services s ON b.service_id=s.id " +
                     "WHERE b.status<>'CANCELLED' GROUP BY s.name ORDER BY cnt DESC LIMIT ?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }

    public Map<String, Integer> bookingsByDay(int days) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT sl.slot_date, COUNT(*) FROM bookings b " +
                     "JOIN slots sl ON b.slot_id=sl.id " +
                     "WHERE sl.slot_date >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                     "AND b.status<>'CANCELLED' " +
                     "GROUP BY sl.slot_date ORDER BY sl.slot_date";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }

    private List<Booking> query(String sql, Integer userId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId != null) ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setUserId(rs.getInt("user_id"));
        b.setServiceId(rs.getInt("service_id"));
        b.setSlotId(rs.getInt("slot_id"));
        b.setNotes(rs.getString("notes"));
        b.setStatus(rs.getString("status"));
        b.setCreatedAt(rs.getTimestamp("created_at"));
        try { b.setServiceName(rs.getString("service_name")); } catch (SQLException ignored) {}
        try { b.setSlotDate(rs.getString("slot_date")); } catch (SQLException ignored) {}
        try { b.setSlotTime(rs.getString("slot_time")); } catch (SQLException ignored) {}
        try { b.setUserName(rs.getString("user_name")); } catch (SQLException ignored) {}
        return b;
    }
}
