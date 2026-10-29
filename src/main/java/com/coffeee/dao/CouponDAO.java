package com.coffeee.dao;

import com.coffeee.config.DatabaseConfig;
import com.coffeee.model.Coupon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class CouponDAO {

    public Optional<Coupon> findActiveByCode(String code) throws SQLException {
        if (code == null || code.trim().isEmpty()) {
            return Optional.empty();
        }
        String sql = "SELECT code, discount_percent, min_order, active FROM coupons WHERE code = ? AND active = TRUE";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Coupon(
                            rs.getString("code"),
                            rs.getInt("discount_percent"),
                            rs.getBigDecimal("min_order"),
                            rs.getBoolean("active")
                    ));
                }
            }
        }
        return Optional.empty();
    }
}
