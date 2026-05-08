package com.slotsync.dao;

import com.slotsync.db.DBConnection;
import com.slotsync.model.Slot;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SlotDAO {

    public List<Slot> findAll() throws SQLException {
        List<Slot> list = new ArrayList<>();
        String sql = "SELECT * FROM slots ORDER BY slot_date, start_time";
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Future dates (today or later) that have at least one open slot for this service. */
    public List<Date> findAvailableDatesForService(int serviceId) throws SQLException {
        List<Date> list = new ArrayList<>();
        String sql = "SELECT DISTINCT slot_date FROM slots " +
                     "WHERE service_id=? AND slot_date >= CURDATE() AND booked_count < capacity " +
                     "ORDER BY slot_date";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getDate(1));
            }
        }
        return list;
    }

    public void ensureBookingWindowForService(int serviceId) throws SQLException {
        Time[][] times = {
                {Time.valueOf("09:00:00"), Time.valueOf("09:30:00")},
                {Time.valueOf("11:00:00"), Time.valueOf("11:30:00")},
                {Time.valueOf("14:00:00"), Time.valueOf("14:30:00")},
                {Time.valueOf("16:00:00"), Time.valueOf("16:30:00")}
        };
        try (Connection c = DBConnection.get()) {
            for (int d = 0; d <= 10; d++) {
                Date date = Date.valueOf(java.time.LocalDate.now().plusDays(d));
                if (hasSlotsForDate(c, serviceId, date)) {
                    continue;
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO slots(service_id, slot_date, start_time, end_time, capacity) VALUES(?,?,?,?,?)")) {
                    int timeIndex = 0;
                    for (Time[] tt : times) {
                        ps.setInt(1, serviceId);
                        ps.setDate(2, date);
                        ps.setTime(3, tt[0]);
                        ps.setTime(4, tt[1]);
                        ps.setInt(5, 2 + ((d + timeIndex) % 2));
                        ps.addBatch();
                        timeIndex++;
                    }
                    ps.executeBatch();
                }
            }
        }
    }

    public List<Slot> findByServiceAndDate(int serviceId, Date date) throws SQLException {
        List<Slot> list = new ArrayList<>();
        String sql = "SELECT * FROM slots WHERE service_id=? AND slot_date=? ORDER BY start_time";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Slot findById(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM slots WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    private boolean hasSlotsForDate(Connection c, int serviceId, Date date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM slots WHERE service_id=? AND slot_date=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            ps.setDate(2, date);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean insert(Slot s) throws SQLException {
        String sql = "INSERT INTO slots(service_id, slot_date, start_time, end_time, capacity) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, s.getServiceId());
            ps.setDate(2, s.getDate());
            ps.setTime(3, s.getStartTime());
            ps.setTime(4, s.getEndTime());
            ps.setInt(5, s.getCapacity());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Slot s) throws SQLException {
        String sql = "UPDATE slots SET service_id=?, slot_date=?, start_time=?, end_time=?, capacity=? WHERE id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, s.getServiceId());
            ps.setDate(2, s.getDate());
            ps.setTime(3, s.getStartTime());
            ps.setTime(4, s.getEndTime());
            ps.setInt(5, s.getCapacity());
            ps.setInt(6, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM slots WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Atomically increment booked_count if availability remains. */
    public boolean tryReserve(int slotId) throws SQLException {
        String sql = "UPDATE slots SET booked_count = booked_count + 1 " +
                     "WHERE id=? AND booked_count < capacity";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean release(int slotId) throws SQLException {
        String sql = "UPDATE slots SET booked_count = GREATEST(booked_count - 1, 0) WHERE id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countActiveSlots() throws SQLException {
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT COUNT(*) FROM slots WHERE slot_date >= CURDATE() AND booked_count < capacity")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Slot mapRow(ResultSet rs) throws SQLException {
        return new Slot(
                rs.getInt("id"),
                rs.getInt("service_id"),
                rs.getDate("slot_date"),
                rs.getTime("start_time"),
                rs.getTime("end_time"),
                rs.getInt("capacity"),
                rs.getInt("booked_count"));
    }
}
