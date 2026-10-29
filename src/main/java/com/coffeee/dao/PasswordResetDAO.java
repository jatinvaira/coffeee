package com.coffeee.dao;

import com.coffeee.config.DatabaseConfig;
import com.coffeee.util.PasswordUtil;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;

public class PasswordResetDAO {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long TOKEN_TTL_MINUTES = 30;

    public Optional<String> createResetTokenForEmail(String email) throws SQLException {
        String findSql = "SELECT Id FROM register WHERE Email = ?";
        String insertSql = "INSERT INTO password_reset_tokens (user_id, token, expires_at, used) VALUES (?, ?, ?, FALSE)";

        try (Connection con = DatabaseConfig.getConnection()) {
            int userId;
            try (PreparedStatement ps = con.prepareStatement(findSql)) {
                ps.setString(1, email.trim().toLowerCase());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    userId = rs.getInt("Id");
                }
            }

            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            Timestamp expiresAt = Timestamp.from(Instant.now().plus(TOKEN_TTL_MINUTES, ChronoUnit.MINUTES));

            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, userId);
                ps.setString(2, token);
                ps.setTimestamp(3, expiresAt);
                ps.executeUpdate();
            }
            return Optional.of(token);
        }
    }

    public boolean isTokenValid(String token) throws SQLException {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT expires_at, used FROM password_reset_tokens WHERE token = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, token.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                boolean used = rs.getBoolean("used");
                Timestamp expiresAt = rs.getTimestamp("expires_at");
                return !used && expiresAt != null && expiresAt.toInstant().isAfter(Instant.now());
            }
        }
    }

    public boolean consumeTokenAndResetPassword(String token, String newPlainPassword) throws SQLException {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }
        String selectSql = "SELECT id, user_id, expires_at, used FROM password_reset_tokens WHERE token = ?";
        String updateUserSql = "UPDATE register SET Password = ? WHERE Id = ?";
        String markUsedSql = "UPDATE password_reset_tokens SET used = TRUE WHERE id = ?";

        try (Connection con = DatabaseConfig.getConnection()) {
            con.setAutoCommit(false);
            try {
                int tokenId;
                int userId;
                try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                    ps.setString(1, token.trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        boolean used = rs.getBoolean("used");
                        Timestamp expiresAt = rs.getTimestamp("expires_at");
                        if (used || expiresAt == null || !expiresAt.toInstant().isAfter(Instant.now())) {
                            con.rollback();
                            return false;
                        }
                        tokenId = rs.getInt("id");
                        userId = rs.getInt("user_id");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(updateUserSql)) {
                    ps.setString(1, PasswordUtil.hashPassword(newPlainPassword));
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(markUsedSql)) {
                    ps.setInt(1, tokenId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
