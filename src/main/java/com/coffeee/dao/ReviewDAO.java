package com.coffeee.dao;

import com.coffeee.config.DatabaseConfig;
import com.coffeee.model.Review;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public List<Review> findAll() throws SQLException {
        String sql = "SELECT id, user_id, name, email, review, star FROM review ORDER BY id DESC";
        List<Review> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Review r = new Review();
                r.setId(rs.getInt("id"));
                int uid = rs.getInt("user_id");
                r.setUserId(rs.wasNull() ? null : uid);
                r.setName(rs.getString("name"));
                r.setEmail(rs.getString("email"));
                r.setReviewText(rs.getString("review"));
                r.setStar(rs.getInt("star"));
                list.add(r);
            }
        }
        return list;
    }

    /**
     * Inserts a review or updates an existing one with the same email so users can revise their feedback.
     */
    public boolean upsertReview(Review r) throws SQLException {
        String updateSql = "UPDATE review SET user_id = ?, name = ?, review = ?, star = ? WHERE email = ?";
        String insertSql = "INSERT INTO review (user_id, name, email, review, star) VALUES (?, ?, ?, ?, ?)";
        String normalizedEmail = r.getEmail().trim().toLowerCase();

        try (Connection con = DatabaseConfig.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                if (r.getUserId() != null) {
                    ps.setInt(1, r.getUserId());
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                ps.setString(2, r.getName().trim());
                ps.setString(3, r.getReviewText().trim());
                ps.setInt(4, r.getStar());
                ps.setString(5, normalizedEmail);
                if (ps.executeUpdate() > 0) {
                    return true;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                if (r.getUserId() != null) {
                    ps.setInt(1, r.getUserId());
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                ps.setString(2, r.getName().trim());
                ps.setString(3, normalizedEmail);
                ps.setString(4, r.getReviewText().trim());
                ps.setInt(5, r.getStar());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean delete(int reviewId) throws SQLException {
        String sql = "DELETE FROM review WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            return ps.executeUpdate() > 0;
        }
    }
}
