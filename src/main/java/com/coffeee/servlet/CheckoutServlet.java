package com.coffeee.servlet;

import com.coffeee.dao.CartDAO;
import com.coffeee.dao.CouponDAO;
import com.coffeee.dao.OrderDAO;
import com.coffeee.model.CartItem;
import com.coffeee.model.Coupon;
import com.coffeee.model.User;
import com.coffeee.util.OrderPricingUtil;
import com.coffeee.util.ServletUtil;
import com.coffeee.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@WebServlet(urlPatterns = {"/checkout", "/checkout.jsp"})
public class CheckoutServlet extends HttpServlet {

    private static final Set<String> ALLOWED_PAYMENT_METHODS = Set.of(
            "Cash on Delivery", "UPI", "Card"
    );

    private final CartDAO cartDAO;
    private final OrderDAO orderDAO;
    private final CouponDAO couponDAO;

    public CheckoutServlet() {
        this(new CartDAO(), new OrderDAO(), new CouponDAO());
    }

    public CheckoutServlet(CartDAO cartDAO, OrderDAO orderDAO, CouponDAO couponDAO) {
        this.cartDAO = cartDAO;
        this.orderDAO = orderDAO;
        this.couponDAO = couponDAO;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        String couponCode = ValidationUtil.trim(request.getParameter("coupon"));
        try {
            List<CartItem> items = cartDAO.findByUserId(user.getId());
            if (items.isEmpty()) {
                ServletUtil.setFlashError(request, "Your cart is empty. Add items before checking out.");
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }
            populateCheckoutView(request, user, items, couponCode, null, user.getPhone());
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load checkout page.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        String action = ValidationUtil.trim(request.getParameter("action"));
        String couponCode = ValidationUtil.trim(request.getParameter("couponCode"));
        String address = ValidationUtil.trim(request.getParameter("deliveryAddress"));
        String phone = ValidationUtil.trim(request.getParameter("phone"));
        String paymentMethod = ValidationUtil.trim(request.getParameter("paymentMethod"));

        if ("applyCoupon".equals(action)) {
            try {
                List<CartItem> items = cartDAO.findByUserId(user.getId());
                populateCheckoutView(request, user, items, couponCode, address, phone);
                request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
                return;
            } catch (SQLException e) {
                throw new ServletException("Unable to apply coupon.", e);
            }
        }

        if (address.length() < 5) {
            reloadWithError(request, response, user, couponCode, address, phone, "Please enter a full delivery address.");
            return;
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            reloadWithError(request, response, user, couponCode, address, phone, "Please enter a valid 10-digit phone number.");
            return;
        }
        if (!ALLOWED_PAYMENT_METHODS.contains(paymentMethod)) {
            paymentMethod = "Cash on Delivery";
        }
        if ("UPI".equals(paymentMethod) && ValidationUtil.isBlank(request.getParameter("upiId"))) {
            reloadWithError(request, response, user, couponCode, address, phone, "Please enter a UPI ID for sandbox payment.");
            return;
        }
        if ("Card".equals(paymentMethod) && ValidationUtil.trim(request.getParameter("cardLast4")).length() != 4) {
            reloadWithError(request, response, user, couponCode, address, phone, "Please enter the last 4 digits of your test card.");
            return;
        }

        try {
            int orderId = orderDAO.placeOrderFromCart(user.getId(), address, phone, paymentMethod, couponCode);
            if (orderId <= 0) {
                ServletUtil.setFlashError(request, "Your cart is empty or contains an unavailable item.");
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }
            ServletUtil.setFlashSuccess(request, "Order #" + orderId + " placed successfully!");
            response.sendRedirect(request.getContextPath() + "/order-receipt?id=" + orderId);
        } catch (SQLException e) {
            throw new ServletException("Unable to place order.", e);
        }
    }

    private void populateCheckoutView(HttpServletRequest request, User user, List<CartItem> items,
                                      String couponCode, String address, String phone) throws SQLException {
        BigDecimal rawSubtotal = items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Coupon coupon = null;
        if (!couponCode.isEmpty()) {
            Optional<Coupon> couponOpt = couponDAO.findActiveByCode(couponCode);
            if (couponOpt.isEmpty()) {
                request.setAttribute("couponFeedback", "Coupon code '" + couponCode + "' is invalid or inactive.");
            } else if (rawSubtotal.compareTo(couponOpt.get().getMinOrder()) < 0) {
                request.setAttribute("couponFeedback",
                        "Minimum order of ₹" + couponOpt.get().getMinOrder() + " required for " + couponOpt.get().getCode() + ".");
            } else {
                coupon = couponOpt.get();
                request.setAttribute("couponSuccess",
                        "Applied " + coupon.getCode() + " (" + coupon.getDiscountPercent() + "% off)!");
            }
        }

        OrderPricingUtil.PricingBreakdown pricing = OrderPricingUtil.calculate(rawSubtotal, coupon);
        request.setAttribute("cartItems", items);
        request.setAttribute("pricing", pricing);
        request.setAttribute("couponCode", couponCode);
        request.setAttribute("addressValue", address);
        request.setAttribute("phoneValue", phone == null ? user.getPhone() : phone);
    }

    private void reloadWithError(HttpServletRequest request, HttpServletResponse response, User user,
                                 String couponCode, String address, String phone, String error)
            throws ServletException, IOException {
        try {
            List<CartItem> items = cartDAO.findByUserId(user.getId());
            populateCheckoutView(request, user, items, couponCode, address, phone);
            request.setAttribute("errorMessage", error);
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to reload checkout.", e);
        }
    }
}
