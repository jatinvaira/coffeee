package com.coffeee.servlet;

import com.coffeee.dao.ReviewDAO;
import com.coffeee.model.Review;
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

@WebServlet(urlPatterns = {"/reviews", "/product_review.jsp"})
public class ReviewServlet extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletUtil.consumeFlashMessages(request);
        request.getRequestDispatcher("/WEB-INF/views/review.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        String name = ValidationUtil.trim(request.getParameter("name"));
        String email = ValidationUtil.trim(request.getParameter("email"));
        String reviewText = ValidationUtil.trim(request.getParameter("review"));
        Optional<Integer> starOpt = ValidationUtil.parseIntInRange(request.getParameter("star"), 1, 5);

        if (ValidationUtil.isBlank(name) || !ValidationUtil.isValidEmail(email)
                || ValidationUtil.isBlank(reviewText) || starOpt.isEmpty()) {
            request.setAttribute("errorMessage", "Please provide your name, valid email, rating (1-5), and review text.");
            request.getRequestDispatcher("/WEB-INF/views/review.jsp").forward(request, response);
            return;
        }

        Review r = new Review();
        r.setUserId(user.getId());
        r.setName(name);
        r.setEmail(email);
        r.setReviewText(reviewText);
        r.setStar(starOpt.get());

        try {
            reviewDAO.upsertReview(r);
            ServletUtil.setFlashSuccess(request, "Thank you for your review!");
            response.sendRedirect(request.getContextPath() + "/customer#review");
        } catch (SQLException e) {
            throw new ServletException("Unable to save review.", e);
        }
    }
}
