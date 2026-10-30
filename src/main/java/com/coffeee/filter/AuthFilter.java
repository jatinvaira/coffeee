package com.coffeee.filter;

import com.coffeee.dao.CartDAO;
import com.coffeee.model.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

/**
 * Enforces authentication and role-based authorization, and exposes cartCount for logged-in customers.
 */
public class AuthFilter implements Filter {

    private static final Set<String> CUSTOMER_PATHS = Set.of(
            "/customer", "/customer.jsp",
            "/profile",
            "/cart", "/cart.jsp",
            "/checkout", "/checkout.jsp",
            "/orders", "/orders.jsp", "/order-receipt",
            "/reservations", "/reserve_table.jsp",
            "/reviews", "/product_review.jsp"
    );

    private static final Set<String> ADMIN_PATHS = Set.of(
            "/admin", "/admin.jsp",
            "/admin/products", "/admin/reservations", "/admin/orders",
            "/admin/users", "/admin/reviews",
            "/GetProductDetails.jsp", "/GetId.jsp", "/NewData.jsp"
    );

    private final CartDAO cartDAO;

    public AuthFilter() {
        this(new CartDAO());
    }

    public AuthFilter(CartDAO cartDAO) {
        this.cartDAO = cartDAO;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        String contextPath = request.getContextPath();
        String path = request.getRequestURI().substring(contextPath.length());

        HttpSession session = request.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;

        if (ADMIN_PATHS.contains(path) || path.startsWith("/admin/")) {
            if (currentUser == null) {
                response.sendRedirect(contextPath + "/login");
                return;
            }
            if (!currentUser.isAdmin()) {
                if (session != null) {
                    session.setAttribute("flashError", "Admin access is required for that page.");
                }
                response.sendRedirect(contextPath + "/customer");
                return;
            }
        } else if (CUSTOMER_PATHS.contains(path)) {
            if (currentUser == null) {
                if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"ok\":false,\"message\":\"Please log in first.\"}");
                    return;
                }
                response.sendRedirect(contextPath + "/login");
                return;
            }
            if (currentUser.isAdmin()) {
                response.sendRedirect(contextPath + "/admin");
                return;
            }
        }

        if (currentUser != null && !currentUser.isAdmin()
                && !path.startsWith("/css/") && !path.startsWith("/js/")
                && !path.startsWith("/image/") && !path.startsWith("/uploads/")) {
            try {
                request.setAttribute("cartCount", cartDAO.getTotalItemCount(currentUser.getId()));
            } catch (SQLException ignored) {
                request.setAttribute("cartCount", 0);
            }
        }

        chain.doFilter(request, response);
    }
}
