package com.coffeee.servlet;

import com.coffeee.dao.OrderDAO;
import com.coffeee.dao.ProductDAO;
import com.coffeee.dao.ReservationDAO;
import com.coffeee.dao.ReviewDAO;
import com.coffeee.util.ServletUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/admin", "/admin.jsp"})
public class AdminDashboardServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("productCount", productDAO.countAll());
            request.setAttribute("pendingReservationCount", reservationDAO.countPending());
            request.setAttribute("orderCount", orderDAO.countAll());
            request.setAttribute("pendingOrderCount", orderDAO.countAll("Pending"));
            request.setAttribute("totalRevenue", orderDAO.getTotalRevenue());
            request.setAttribute("topProducts", orderDAO.findTopSellingProducts(5));
            request.setAttribute("products", productDAO.findAll("", ""));
            request.setAttribute("categories", productDAO.findDistinctCategories());
            request.setAttribute("reviews", reviewDAO.findAll());
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load admin dashboard.", e);
        }
    }
}
