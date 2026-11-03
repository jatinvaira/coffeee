package com.coffeee.dao;

import com.coffeee.config.DatabaseConfig;
import com.coffeee.model.Coupon;
import com.coffeee.model.Order;
import com.coffeee.model.Product;
import com.coffeee.model.Reservation;
import com.coffeee.model.Review;
import com.coffeee.model.TopProductStat;
import com.coffeee.model.User;
import com.coffeee.util.PasswordUtil;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DaoIntegrationTest {

    private UserDAO userDAO;
    private ProductDAO productDAO;
    private CartDAO cartDAO;
    private OrderDAO orderDAO;
    private CouponDAO couponDAO;
    private PasswordResetDAO resetDAO;
    private ReservationDAO reservationDAO;
    private ReviewDAO reviewDAO;

    @BeforeEach
    void setUp() throws Exception {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:coffeee_flyway_test;MODE=MySQL;DB_CLOSE_DELAY=-1;NON_KEYWORDS=USER,DATE");
        ds.setUser("sa");
        ds.setPassword("");

        try (Connection con = ds.getConnection(); Statement st = con.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        }

        DatabaseConfig.setDataSource(ds);
        DatabaseConfig.runMigrations();

        userDAO = new UserDAO();
        productDAO = new ProductDAO();
        cartDAO = new CartDAO();
        orderDAO = new OrderDAO();
        couponDAO = new CouponDAO();
        resetDAO = new PasswordResetDAO();
        reservationDAO = new ReservationDAO();
        reviewDAO = new ReviewDAO();
    }

    @AfterEach
    void tearDown() {
        DatabaseConfig.setDataSource(null);
    }

    @Test
    void seededUsersAuthenticateAndProfilePasswordResetWork() throws Exception {
        User admin = userDAO.authenticate("admin@coffeee.com", "Admin@123").orElseThrow();
        assertTrue(admin.isAdmin());

        assertTrue(userDAO.registerCustomer("Asha", "Asha@Coffeee.com", "9876543210", "Secret@1"));
        User asha = userDAO.authenticate("asha@coffeee.com", "Secret@1").orElseThrow();
        assertFalse(asha.isAdmin());

        assertTrue(userDAO.updateProfile(asha.getId(), "Asha Rao", "9988776655"));
        assertEquals("Asha Rao", userDAO.findById(asha.getId()).orElseThrow().getName());

        assertFalse(userDAO.verifyCurrentPasswordAndUpdate(asha.getId(), "WrongCurr", "NewPass@1"));
        assertTrue(userDAO.verifyCurrentPasswordAndUpdate(asha.getId(), "Secret@1", "NewPass@1"));
        assertTrue(userDAO.authenticate("asha@coffeee.com", "NewPass@1").isPresent());

        // Password reset flow
        String token = resetDAO.createResetTokenForEmail("asha@coffeee.com").orElseThrow();
        assertTrue(resetDAO.isTokenValid(token));
        assertTrue(resetDAO.consumeTokenAndResetPassword(token, "ResetPass@2"));
        assertFalse(resetDAO.isTokenValid(token));
        assertTrue(userDAO.authenticate("asha@coffeee.com", "ResetPass@2").isPresent());

        // Legacy plaintext row auto-upgrades to BCrypt upon login
        try (Connection con = DatabaseConfig.getConnection(); Statement st = con.createStatement()) {
            st.execute("INSERT INTO register (Name, Email, Phone, Password, `User`) " +
                    "VALUES ('Legacy', 'legacy@coffeee.com', '9999999999', 'oldpass', 'Customer')");
        }
        assertTrue(userDAO.authenticate("legacy@coffeee.com", "oldpass").isPresent());
        try (Connection con = DatabaseConfig.getConnection();
             Statement st = con.createStatement();
             var rs = st.executeQuery("SELECT Password FROM register WHERE Email = 'legacy@coffeee.com'")) {
            assertTrue(rs.next());
            assertTrue(PasswordUtil.isBcryptHash(rs.getString(1)));
        }
    }

    @Test
    void managesProductsStockCartCouponsAndOrders() throws Exception {
        User customer = userDAO.authenticate("customer@coffeee.com", "Coffee@123").orElseThrow();
        assertTrue(productDAO.countAll() >= 9);

        int customId = productDAO.create(new Product(0, "Matcha Latte", "Ceremonial matcha", new BigDecimal("220.00"), "Specialty", "image/menu-2.png", true));
        assertTrue(productDAO.toggleAvailability(customId, false));
        assertFalse(productDAO.findById(customId).orElseThrow().isAvailable());

        cartDAO.addOrIncrement(customer.getId(), customId, 1);
        // Unavailable product blocks checkout
        assertEquals(-1, orderDAO.placeOrderFromCart(customer.getId(), "12 MG Road", "9123456789", "UPI", null));

        assertTrue(productDAO.toggleAvailability(customId, true));
        cartDAO.updateQuantity(customer.getId(), customId, 2); // 2 * 220 = 440.00

        Optional<Coupon> coupon = couponDAO.findActiveByCode("WELCOME20");
        assertTrue(coupon.isPresent());

        int orderId = orderDAO.placeOrderFromCart(customer.getId(), "12 MG Road", "9123456789", "UPI", "WELCOME20");
        assertTrue(orderId > 0);
        assertEquals(0, cartDAO.getTotalItemCount(customer.getId()));

        Order order = orderDAO.findByIdAndUser(orderId, customer.getId()).orElseThrow();
        // 440 - 20% (88) = 352; + 5% tax (17.60) + free delivery = 369.60
        assertEquals(new BigDecimal("369.60"), order.getTotalAmount());
        assertEquals("Paid", order.getPaymentStatus());
        assertNotNull(order.getPaymentReference());

        List<TopProductStat> top = orderDAO.findTopSellingProducts(5);
        assertFalse(top.isEmpty());
        assertEquals("Matcha Latte", top.get(0).productName());
        assertTrue(orderDAO.getTotalRevenue().compareTo(new BigDecimal("369.60")) >= 0);

        assertTrue(orderDAO.cancelByUser(orderId, customer.getId()));
        assertEquals("Cancelled", orderDAO.findByIdAndUser(orderId, customer.getId()).orElseThrow().getStatus());
    }

    @Test
    void managesReservationsAndReviewModeration() throws Exception {
        User customer = userDAO.authenticate("customer@coffeee.com", "Coffee@123").orElseThrow();

        Reservation res = new Reservation();
        res.setUserId(customer.getId());
        res.setName("Demo Customer");
        res.setEmail("customer@coffeee.com");
        res.setPhone("9123456789");
        res.setDate(Date.valueOf(LocalDate.now().plusDays(1)));
        res.setArrivalTime(Time.valueOf("18:00:00"));
        res.setDepartureTime(Time.valueOf("19:30:00"));
        res.setGuests(4);
        res.setMessage("Window table");

        int resId = reservationDAO.create(res);
        assertEquals(1, reservationDAO.countPending());
        assertEquals(1, reservationDAO.findAll("Pending", 1, 10).size());
        assertTrue(reservationDAO.cancelByUser(resId, customer.getId()));
        assertEquals(0, reservationDAO.countPending());

        Review review = new Review();
        review.setUserId(customer.getId());
        review.setName("Demo Customer");
        review.setEmail("customer@coffeee.com");
        review.setReviewText("Smooth espresso!");
        review.setStar(5);
        assertTrue(reviewDAO.upsertReview(review));

        int totalBeforeDelete = reviewDAO.findAll().size();
        int createdId = reviewDAO.findAll().stream()
                .filter(r -> "customer@coffeee.com".equals(r.getEmail()))
                .findFirst().orElseThrow().getId();
        assertTrue(reviewDAO.delete(createdId));
        assertEquals(totalBeforeDelete - 1, reviewDAO.findAll().size());
    }
}
