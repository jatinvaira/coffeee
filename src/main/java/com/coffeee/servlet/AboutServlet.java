package com.coffeee.servlet;

import com.coffeee.model.User;
import com.coffeee.util.ServletUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"/about", "/about.jsp"})
public class AboutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletUtil.getCurrentUser(request);
        if (currentUser != null && currentUser.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/admin");
            return;
        }
        ServletUtil.consumeFlashMessages(request);
        request.getRequestDispatcher("/WEB-INF/views/about.jsp").forward(request, response);
    }
}
