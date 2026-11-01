package com.coffeee.servlet;

import com.coffeee.dao.ProductDAO;
import com.coffeee.dao.ReviewDAO;
import com.coffeee.util.ServletUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"/customer", "/customer.jsp"})
public class CustomerServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HomeServlet.loadMenuAndReviews(request, productDAO, reviewDAO);
        ServletUtil.consumeFlashMessages(request);
        request.getRequestDispatcher("/WEB-INF/views/customer.jsp").forward(request, response);
    }
}
