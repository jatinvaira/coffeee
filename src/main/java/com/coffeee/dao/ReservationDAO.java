package com.coffeee.dao;

import com.coffeee.config.DatabaseConfig;
import com.coffeee.model.Reservation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    public int create(Reservation r) throws SQLException {
        String sql = """
                INSERT INTO reservation (user_id, Name, Email, Phone, `Date`, ATime, DTime, Guests, Message, Status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Pending')
                """;
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (r.getUserId() != null) {
                ps.setInt(1, r.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, r.getName());
            ps.setString(3, r.getEmail());
            ps.setString(4, r.getPhone());
            ps.setDate(5, r.getDate());
            ps.setTime(6, r.getArrivalTime());
            ps.setTime(7, r.getDepartureTime());
            ps.setInt(8, r.getGuests());
            ps.setString(9, r.getMessage() == null ? "" : r.getMessage());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    r.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public List<Reservation> findByUserId(int userId) throws SQLException {
        String sql = """
                SELECT Id, user_id, Name, Email, Phone, `Date`, ATime, DTime, Guests, Message, Status
                FROM reservation
                WHERE user_id = ?
                ORDER BY `Date` DESC, ATime DESC, Id DESC
                """;
        List<Reservation> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Reservation> findAll() throws SQLException {
        return findAll(null, 1, 100);
    }

    public List<Reservation> findAll(String statusFilter, int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT Id, user_id, Name, Email, Phone, `Date`, ATime, DTime, Guests, Message, Status FROM reservation"
        );
        boolean hasFilter = statusFilter != null && !statusFilter.isBlank() && !"All".equalsIgnoreCase(statusFilter);
        if (hasFilter) {
            sql.append(" WHERE Status = ?");
        }
        sql.append(" ORDER BY Id DESC LIMIT ? OFFSET ?");

        List<Reservation> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasFilter) {
                ps.setString(idx++, statusFilter.trim());
            }
            ps.setInt(idx++, Math.max(1, pageSize));
            ps.setInt(idx, Math.max(0, (page - 1) * pageSize));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countAll(String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM reservation");
        boolean hasFilter = statusFilter != null && !statusFilter.isBlank() && !"All".equalsIgnoreCase(statusFilter);
        if (hasFilter) {
            sql.append(" WHERE Status = ?");
        }
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (hasFilter) {
                ps.setString(1, statusFilter.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean updateStatus(int reservationId, String status) throws SQLException {
        String sql = "UPDATE reservation SET Status = ? WHERE Id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, reservationId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cancelByUser(int reservationId, int userId) throws SQLException {
        String sql = "UPDATE reservation SET Status = 'Cancelled' WHERE Id = ? AND user_id = ? AND Status = 'Pending'";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countPending() throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservation WHERE Status = 'Pending'";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("Id"));
        int uid = rs.getInt("user_id");
        r.setUserId(rs.wasNull() ? null : uid);
        r.setName(rs.getString("Name"));
        r.setEmail(rs.getString("Email"));
        r.setPhone(rs.getString("Phone"));
        r.setDate(rs.getDate("Date"));
        r.setArrivalTime(rs.getTime("ATime"));
        r.setDepartureTime(rs.getTime("DTime"));
        r.setGuests(rs.getInt("Guests"));
        r.setMessage(rs.getString("Message"));
        r.setStatus(rs.getString("Status"));
        return r;
    }
}
