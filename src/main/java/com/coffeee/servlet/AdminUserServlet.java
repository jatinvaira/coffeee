package com.coffeee.servlet;

import com.coffeee.dao.UserDAO;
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
import java.util.Set;

@WebServlet(urlPatterns = {"/admin/users"})
public class AdminUserServlet extends HttpServlet {

    private static final Set<String> ALLOWED_ROLES = Set.of("Customer", "Admin");
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String search = ValidationUtil.trim(request.getParameter("q"));
        try {
            request.setAttribute("users", userDAO.findAll(search));
            request.setAttribute("searchQuery", search);
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/admin-users.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load users.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentAdmin = ServletUtil.getCurrentUser(request);
        Optional<Integer> targetIdOpt = ValidationUtil.parseIntInRange(request.getParameter("userId"), 1, Integer.MAX_VALUE);
        String role = ValidationUtil.trim(request.getParameter("role"));

        if (targetIdOpt.isEmpty() || !ALLOWED_ROLES.contains(role)) {
            ServletUtil.setFlashError(request, "Invalid user role update.");
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }
        if (targetIdOpt.get() == currentAdmin.getId()) {
            ServletUtil.setFlashError(request, "You cannot change your own role while signed in.");
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        try {
            if (userDAO.updateRole(targetIdOpt.get(), role)) {
                ServletUtil.setFlashSuccess(request, "User #" + targetIdOpt.get() + " role updated to " + role + ".");
            }
            response.sendRedirect(request.getContextPath() + "/admin/users");
        } catch (SQLException e) {
            throw new ServletException("Unable to update user role.", e);
        }
    }
}
