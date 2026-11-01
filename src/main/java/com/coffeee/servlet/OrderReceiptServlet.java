package com.coffeee.servlet;

import com.coffeee.dao.OrderDAO;
import com.coffeee.model.Order;
import com.coffeee.model.User;
import com.coffeee.util.ServletUtil;
import com.coffeee.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet(urlPatterns = {"/order-receipt"})
public class OrderReceiptServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        Optional<Integer> idOpt = ValidationUtil.parseIntInRange(request.getParameter("id"), 1, Integer.MAX_VALUE);
        if (idOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/orders");
            return;
        }
        try {
            Optional<Order> orderOpt = orderDAO.findByIdAndUser(idOpt.get(), user.getId());
            if (orderOpt.isEmpty()) {
                ServletUtil.setFlashError(request, "Order receipt not found.");
                response.sendRedirect(request.getContextPath() + "/orders");
                return;
            }
            request.setAttribute("order", orderOpt.get());
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/order-receipt.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load order receipt.", e);
        }
    }
}
