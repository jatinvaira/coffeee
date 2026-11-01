package com.coffeee.servlet;

import com.coffeee.dao.ReviewDAO;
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

@WebServlet(urlPatterns = {"/admin/reviews"})
public class AdminReviewServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("reviews", reviewDAO.findAll());
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/admin-reviews.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load reviews.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Optional<Integer> idOpt = ValidationUtil.parseIntInRange(request.getParameter("reviewId"), 1, Integer.MAX_VALUE);
        if (idOpt.isPresent()) {
            try {
                if (reviewDAO.delete(idOpt.get())) {
                    ServletUtil.setFlashSuccess(request, "Review #" + idOpt.get() + " removed.");
                }
            } catch (SQLException e) {
                throw new ServletException("Unable to delete review.", e);
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/reviews");
    }
}
