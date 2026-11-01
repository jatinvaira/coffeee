package com.coffeee.servlet;

import com.coffeee.dao.ProductDAO;
import com.coffeee.dao.ReviewDAO;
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

@WebServlet(urlPatterns = {"", "/home", "/index.jsp"})
public class HomeServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletUtil.getCurrentUser(request);
        if (currentUser != null) {
            String target = currentUser.isAdmin() ? "/admin" : "/customer";
            response.sendRedirect(request.getContextPath() + target);
            return;
        }

        loadMenuAndReviews(request, productDAO, reviewDAO);
        ServletUtil.consumeFlashMessages(request);
        request.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(request, response);
    }

    static void loadMenuAndReviews(HttpServletRequest request, ProductDAO productDAO, ReviewDAO reviewDAO)
            throws ServletException {
        String search = ValidationUtil.trim(request.getParameter("q"));
        String category = ValidationUtil.trim(request.getParameter("category"));
        try {
            request.setAttribute("products", productDAO.findAll(search, category));
            request.setAttribute("categories", productDAO.findDistinctCategories());
            request.setAttribute("reviews", reviewDAO.findAll());
            request.setAttribute("searchQuery", search);
            request.setAttribute("selectedCategory", category.isEmpty() ? "All" : category);
        } catch (SQLException e) {
            throw new ServletException("Unable to load menu and reviews.", e);
        }
    }
}
