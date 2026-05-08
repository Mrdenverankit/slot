package com.slotsync.dao;

import com.slotsync.db.DBConnection;
import com.slotsync.model.Service;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {

    public List<Service> findAll() throws SQLException {
        List<Service> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM services ORDER BY category, name")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Service> findActiveByCategory(String category) throws SQLException {
        List<Service> list = new ArrayList<>();
        String sql = "SELECT * FROM services WHERE category=? AND status='ACTIVE' ORDER BY name";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<String> findAllCategories() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT DISTINCT category FROM services ORDER BY category")) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    public Service findById(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM services WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public boolean insert(Service sv) throws SQLException {
        String sql = "INSERT INTO services(name, category, duration_minutes, price, status) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sv.getName());
            ps.setString(2, sv.getCategory());
            ps.setInt(3, sv.getDurationMinutes());
            ps.setBigDecimal(4, sv.getPrice());
            ps.setString(5, sv.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Service sv) throws SQLException {
        String sql = "UPDATE services SET name=?, category=?, duration_minutes=?, price=?, status=? WHERE id=?";
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sv.getName());
            ps.setString(2, sv.getCategory());
            ps.setInt(3, sv.getDurationMinutes());
            ps.setBigDecimal(4, sv.getPrice());
            ps.setString(5, sv.getStatus());
            ps.setInt(6, sv.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM services WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countActive() throws SQLException {
        try (Connection c = DBConnection.get();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM services WHERE status='ACTIVE'")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Service mapRow(ResultSet rs) throws SQLException {
        return new Service(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getInt("duration_minutes"),
                rs.getBigDecimal("price"),
                rs.getString("status"));
    }
}
