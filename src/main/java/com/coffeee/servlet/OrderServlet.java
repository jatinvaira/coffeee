package com.coffeee.servlet;

import com.coffeee.dao.OrderDAO;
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

@WebServlet(urlPatterns = {"/orders", "/orders.jsp"})
public class OrderServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        try {
            request.setAttribute("orders", orderDAO.findByUserId(user.getId()));
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/orders.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load orders.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        String action = ValidationUtil.trim(request.getParameter("action"));
        Optional<Integer> orderIdOpt = ValidationUtil.parseIntInRange(request.getParameter("orderId"), 1, Integer.MAX_VALUE);

        if ("cancel".equals(action) && orderIdOpt.isPresent()) {
            try {
                if (orderDAO.cancelByUser(orderIdOpt.get(), user.getId())) {
                    ServletUtil.setFlashSuccess(request, "Order #" + orderIdOpt.get() + " has been cancelled.");
                } else {
                    ServletUtil.setFlashError(request, "Only pending orders can be cancelled.");
                }
            } catch (SQLException e) {
                throw new ServletException("Unable to cancel order.", e);
            }
        }
        response.sendRedirect(request.getContextPath() + "/orders");
    }
}
