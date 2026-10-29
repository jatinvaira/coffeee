package com.coffeee.dao;

import com.coffeee.config.DatabaseConfig;
import com.coffeee.model.CartItem;
import com.coffeee.model.Coupon;
import com.coffeee.model.Order;
import com.coffeee.model.OrderItem;
import com.coffeee.model.TopProductStat;
import com.coffeee.util.OrderPricingUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class OrderDAO {

    public int placeOrderFromCart(int userId, String deliveryAddress, String phone, String paymentMethod)
            throws SQLException {
        return placeOrderFromCart(userId, deliveryAddress, phone, paymentMethod, null);
    }

    /**
     * Atomically creates an order from the user's cart with server-side pricing, tax, delivery fee, and optional coupon.
     *
     * @return generated order_id, or -1 if cart is empty / contains unavailable items
     */
    public int placeOrderFromCart(int userId, String deliveryAddress, String phone,
                                  String paymentMethod, String couponCode) throws SQLException {
        String cartSql = """
                SELECT c.product_id, c.quantity, p.product_name, p.price, p.is_available
                FROM cart_items c
                INNER JOIN product p ON p.product_id = c.product_id
                WHERE c.user_id = ?
                """;
        String insertOrderSql = """
                INSERT INTO orders (user_id, subtotal, tax_amount, delivery_fee, discount_amount, coupon_code,
                                    total_amount, delivery_address, phone, payment_method, payment_status, payment_reference, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Pending')
                """;
        String insertItemSql = """
                INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity)
                VALUES (?, ?, ?, ?, ?)
                """;
        String clearCartSql = "DELETE FROM cart_items WHERE user_id = ?";

        Coupon coupon = null;
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            coupon = new CouponDAO().findActiveByCode(couponCode).orElse(null);
        }

        try (Connection con = DatabaseConfig.getConnection()) {
            con.setAutoCommit(false);
            try {
                List<CartItem> items = new ArrayList<>();
                BigDecimal rawSubtotal = BigDecimal.ZERO;

                try (PreparedStatement ps = con.prepareStatement(cartSql)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            if (!rs.getBoolean("is_available")) {
                                con.rollback();
                                return -1;
                            }
                            CartItem item = new CartItem();
                            item.setProductId(rs.getInt("product_id"));
                            item.setQuantity(rs.getInt("quantity"));
                            item.setProductName(rs.getString("product_name"));
                            item.setUnitPrice(rs.getBigDecimal("price"));
                            rawSubtotal = rawSubtotal.add(item.getLineTotal());
                            items.add(item);
                        }
                    }
                }

                if (items.isEmpty()) {
                    con.rollback();
                    return -1;
                }

                OrderPricingUtil.PricingBreakdown pricing = OrderPricingUtil.calculate(rawSubtotal, coupon);
                boolean paidOnline = "UPI".equalsIgnoreCase(paymentMethod) || "Card".equalsIgnoreCase(paymentMethod);
                String paymentStatus = paidOnline ? "Paid" : "Pending";
                String paymentRef = paidOnline
                        ? "PAY-" + paymentMethod.toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                        : null;

                int orderId;
                try (PreparedStatement ps = con.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setBigDecimal(2, pricing.subtotal());
                    ps.setBigDecimal(3, pricing.taxAmount());
                    ps.setBigDecimal(4, pricing.deliveryFee());
                    ps.setBigDecimal(5, pricing.discountAmount());
                    ps.setString(6, pricing.appliedCouponCode());
                    ps.setBigDecimal(7, pricing.totalAmount());
                    ps.setString(8, deliveryAddress);
                    ps.setString(9, phone);
                    ps.setString(10, paymentMethod);
                    ps.setString(11, paymentStatus);
                    ps.setString(12, paymentRef);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to obtain generated order ID.");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insertItemSql)) {
                    for (CartItem item : items) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, item.getProductId());
                        ps.setString(3, item.getProductName());
                        ps.setBigDecimal(4, item.getUnitPrice());
                        ps.setInt(5, item.getQuantity());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                try (PreparedStatement ps = con.prepareStatement(clearCartSql)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                con.commit();
                return orderId;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<Order> findByUserId(int userId) throws SQLException {
        String sql = baseOrderSelect() + " WHERE o.user_id = ? ORDER BY o.order_id DESC";
        return fetchOrdersWithItems(sql, List.of(userId));
    }

    public Optional<Order> findByIdAndUser(int orderId, int userId) throws SQLException {
        String sql = baseOrderSelect() + " WHERE o.order_id = ? AND o.user_id = ?";
        List<Order> list = fetchOrdersWithItems(sql, List.of(orderId, userId));
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Order> findAll() throws SQLException {
        return findAll(null, 1, 100);
    }

    public List<Order> findAll(String statusFilter, int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(baseOrderSelect());
        List<Object> params = new ArrayList<>();
        if (statusFilter != null && !statusFilter.isBlank() && !"All".equalsIgnoreCase(statusFilter)) {
            sql.append(" WHERE o.status = ?");
            params.add(statusFilter.trim());
        }
        sql.append(" ORDER BY o.order_id DESC LIMIT ? OFFSET ?");
        params.add(Math.max(1, pageSize));
        params.add(Math.max(0, (page - 1) * pageSize));
        return fetchOrdersWithItems(sql.toString(), params);
    }

    public int countAll(String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM orders");
        boolean hasFilter = statusFilter != null && !statusFilter.isBlank() && !"All".equalsIgnoreCase(statusFilter);
        if (hasFilter) {
            sql.append(" WHERE status = ?");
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

    public int countAll() throws SQLException {
        return countAll(null);
    }

    public BigDecimal getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0.00) FROM orders WHERE status <> 'Cancelled'";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public List<TopProductStat> findTopSellingProducts(int limit) throws SQLException {
        String sql = """
                SELECT oi.product_name,
                       SUM(oi.quantity) AS units_sold,
                       SUM(oi.unit_price * oi.quantity) AS revenue
                FROM order_items oi
                INNER JOIN orders o ON o.order_id = oi.order_id
                WHERE o.status <> 'Cancelled'
                GROUP BY oi.product_id, oi.product_name
                ORDER BY units_sold DESC, revenue DESC
                LIMIT ?
                """;
        List<TopProductStat> stats = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.add(new TopProductStat(
                            rs.getString("product_name"),
                            rs.getLong("units_sold"),
                            rs.getBigDecimal("revenue")
                    ));
                }
            }
        }
        return stats;
    }

    public boolean cancelByUser(int orderId, int userId) throws SQLException {
        String sql = "UPDATE orders SET status = 'Cancelled' WHERE order_id = ? AND user_id = ? AND status = 'Pending'";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    private String baseOrderSelect() {
        return """
                SELECT o.order_id, o.user_id, o.subtotal, o.tax_amount, o.delivery_fee,
                       o.discount_amount, o.coupon_code, o.total_amount, o.delivery_address,
                       o.phone, o.payment_method, o.payment_status, o.payment_reference,
                       o.status, o.created_at,
                       r.Name AS customer_name, r.Email AS customer_email
                FROM orders o
                INNER JOIN register r ON r.Id = o.user_id
                """;
    }

    private List<Order> fetchOrdersWithItems(String orderSql, List<Object> params) throws SQLException {
        Map<Integer, Order> orderMap = new LinkedHashMap<>();
        try (Connection con = DatabaseConfig.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(orderSql)) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Order order = new Order();
                        order.setOrderId(rs.getInt("order_id"));
                        order.setUserId(rs.getInt("user_id"));
                        order.setCustomerName(rs.getString("customer_name"));
                        order.setCustomerEmail(rs.getString("customer_email"));
                        order.setSubtotal(rs.getBigDecimal("subtotal"));
                        order.setTaxAmount(rs.getBigDecimal("tax_amount"));
                        order.setDeliveryFee(rs.getBigDecimal("delivery_fee"));
                        order.setDiscountAmount(rs.getBigDecimal("discount_amount"));
                        order.setCouponCode(rs.getString("coupon_code"));
                        order.setTotalAmount(rs.getBigDecimal("total_amount"));
                        order.setDeliveryAddress(rs.getString("delivery_address"));
                        order.setPhone(rs.getString("phone"));
                        order.setPaymentMethod(rs.getString("payment_method"));
                        order.setPaymentStatus(rs.getString("payment_status"));
                        order.setPaymentReference(rs.getString("payment_reference"));
                        order.setStatus(rs.getString("status"));
                        order.setCreatedAt(rs.getTimestamp("created_at"));
                        orderMap.put(order.getOrderId(), order);
                    }
                }
            }

            if (orderMap.isEmpty()) {
                return new ArrayList<>();
            }

            StringBuilder itemSql = new StringBuilder(
                    "SELECT id, order_id, product_id, product_name, unit_price, quantity FROM order_items WHERE order_id IN ("
            );
            int idx = 0;
            for (int ignored : orderMap.keySet()) {
                if (idx++ > 0) {
                    itemSql.append(",");
                }
                itemSql.append("?");
            }
            itemSql.append(") ORDER BY id ASC");

            try (PreparedStatement ps = con.prepareStatement(itemSql.toString())) {
                int paramIdx = 1;
                for (Integer orderId : orderMap.keySet()) {
                    ps.setInt(paramIdx++, orderId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        OrderItem item = new OrderItem();
                        item.setId(rs.getInt("id"));
                        item.setOrderId(rs.getInt("order_id"));
                        item.setProductId(rs.getInt("product_id"));
                        item.setProductName(rs.getString("product_name"));
                        item.setUnitPrice(rs.getBigDecimal("unit_price"));
                        item.setQuantity(rs.getInt("quantity"));
                        Order parent = orderMap.get(item.getOrderId());
                        if (parent != null) {
                            parent.getItems().add(item);
                        }
                    }
                }
            }
        }
        return new ArrayList<>(orderMap.values());
    }
}
