package com.coffeee.servlet;

import com.coffeee.dao.CartDAO;
import com.coffeee.dao.ProductDAO;
import com.coffeee.model.CartItem;
import com.coffeee.model.Product;
import com.coffeee.model.User;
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

@WebServlet(urlPatterns = {"/cart", "/cart.jsp"})
public class CartServlet extends HttpServlet {

    private final CartDAO cartDAO;
    private final ProductDAO productDAO;

    public CartServlet() {
        this(new CartDAO(), new ProductDAO());
    }

    public CartServlet(CartDAO cartDAO, ProductDAO productDAO) {
        this.cartDAO = cartDAO;
        this.productDAO = productDAO;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        try {
            List<CartItem> items = cartDAO.findByUserId(user.getId());
            BigDecimal subtotal = items.stream()
                    .map(CartItem::getLineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            request.setAttribute("cartItems", items);
            request.setAttribute("cartSubtotal", subtotal);
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load shopping cart.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        String action = ValidationUtil.trim(request.getParameter("action"));
        boolean isAjax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));

        try {
            switch (action) {
                case "add" -> handleAdd(request, response, user, isAjax);
                case "update" -> handleUpdate(request, response, user);
                case "remove" -> handleRemove(request, response, user);
                case "clear" -> {
                    cartDAO.clearCart(user.getId());
                    ServletUtil.setFlashSuccess(request, "Cart cleared.");
                    response.sendRedirect(request.getContextPath() + "/cart");
                }
                default -> response.sendRedirect(request.getContextPath() + "/cart");
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to update cart.", e);
        }
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response, User user, boolean isAjax)
            throws SQLException, IOException {
        Optional<Integer> productIdOpt = ValidationUtil.parseIntInRange(request.getParameter("productId"), 1, Integer.MAX_VALUE);
        int qty = ValidationUtil.parseIntInRange(request.getParameter("quantity"), 1, 20).orElse(1);

        Optional<Product> productOpt = productIdOpt.isPresent() ? productDAO.findById(productIdOpt.get()) : Optional.empty();
        if (productOpt.isEmpty() || !productOpt.get().isAvailable()) {
            String msg = productOpt.isEmpty() ? "Product not found." : "This item is currently out of stock.";
            if (isAjax) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json");
                response.getWriter().write("{\"ok\":false,\"message\":\"" + msg + "\"}");
                return;
            }
            ServletUtil.setFlashError(request, msg);
            response.sendRedirect(request.getContextPath() + "/customer#menu");
            return;
        }

        cartDAO.addOrIncrement(user.getId(), productIdOpt.get(), qty);
        int count = cartDAO.getTotalItemCount(user.getId());

        if (isAjax) {
            response.setContentType("application/json");
            response.getWriter().write("{\"ok\":true,\"cartCount\":" + count + ",\"message\":\"Added to cart!\"}");
            return;
        }

        ServletUtil.setFlashSuccess(request, "Item added to your cart.");
        response.sendRedirect(request.getContextPath() + "/customer#menu");
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response, User user)
            throws SQLException, IOException {
        Optional<Integer> productIdOpt = ValidationUtil.parseIntInRange(request.getParameter("productId"), 1, Integer.MAX_VALUE);
        Optional<Integer> qtyOpt = ValidationUtil.parseIntInRange(request.getParameter("quantity"), 0, 50);
        if (productIdOpt.isPresent() && qtyOpt.isPresent()) {
            cartDAO.updateQuantity(user.getId(), productIdOpt.get(), qtyOpt.get());
            ServletUtil.setFlashSuccess(request, "Cart updated.");
        }
        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private void handleRemove(HttpServletRequest request, HttpServletResponse response, User user)
            throws SQLException, IOException {
        Optional<Integer> productIdOpt = ValidationUtil.parseIntInRange(request.getParameter("productId"), 1, Integer.MAX_VALUE);
        if (productIdOpt.isPresent()) {
            cartDAO.removeItem(user.getId(), productIdOpt.get());
            ServletUtil.setFlashSuccess(request, "Item removed from cart.");
        }
        response.sendRedirect(request.getContextPath() + "/cart");
    }
}
