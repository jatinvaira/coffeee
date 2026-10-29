package com.coffeee.dao;

import com.coffeee.config.DatabaseConfig;
import com.coffeee.model.User;
import com.coffeee.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    public Optional<User> authenticate(String email, String plainPassword) throws SQLException {
        String sql = "SELECT Id, Name, Email, Phone, Password, `User` FROM register WHERE Email = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                String storedHash = rs.getString("Password");
                if (!PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                    return Optional.empty();
                }

                int userId = rs.getInt("Id");
                if (!PasswordUtil.isBcryptHash(storedHash)) {
                    upgradePasswordHash(con, userId, plainPassword);
                }

                return Optional.of(mapRow(rs));
            }
        }
    }

    public Optional<User> findById(int userId) throws SQLException {
        String sql = "SELECT Id, Name, Email, Phone, `User` FROM register WHERE Id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM register WHERE Email = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registerCustomer(String name, String email, String phone, String plainPassword) throws SQLException {
        String sql = "INSERT INTO register (Name, Email, Phone, Password, `User`) VALUES (?, ?, ?, ?, 'Customer')";
        String hash = PasswordUtil.hashPassword(plainPassword);
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, phone.trim());
            ps.setString(4, hash);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProfile(int userId, String name, String phone) throws SQLException {
        String sql = "UPDATE register SET Name = ?, Phone = ? WHERE Id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, phone.trim());
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean verifyCurrentPasswordAndUpdate(int userId, String currentPlain, String newPlain) throws SQLException {
        String selectSql = "SELECT Password FROM register WHERE Id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                if (!PasswordUtil.verifyPassword(currentPlain, rs.getString("Password"))) {
                    return false;
                }
            }
            upgradePasswordHash(con, userId, newPlain);
            return true;
        }
    }

    public List<User> findAll(String search) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT Id, Name, Email, Phone, `User` FROM register WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(Name) LIKE ? OR LOWER(Email) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY Id ASC");

        List<User> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean updateRole(int userId, String role) throws SQLException {
        String sql = "UPDATE register SET `User` = ? WHERE Id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, role);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private void upgradePasswordHash(Connection con, int userId, String plainPassword) throws SQLException {
        String updateSql = "UPDATE register SET Password = ? WHERE Id = ?";
        try (PreparedStatement ps = con.prepareStatement(updateSql)) {
            ps.setString(1, PasswordUtil.hashPassword(plainPassword));
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("Id"),
                rs.getString("Name"),
                rs.getString("Email"),
                rs.getString("Phone"),
                rs.getString("User")
        );
    }
}
