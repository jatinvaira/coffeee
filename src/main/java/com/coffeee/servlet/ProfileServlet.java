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

@WebServlet(urlPatterns = {"/profile"})
public class ProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletUtil.consumeFlashMessages(request);
        request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletUtil.getCurrentUser(request);
        String action = ValidationUtil.trim(request.getParameter("action"));

        try {
            if ("updateProfile".equals(action)) {
                String name = ValidationUtil.trim(request.getParameter("name"));
                String phone = ValidationUtil.trim(request.getParameter("phone"));
                if (name.length() < 2 || !ValidationUtil.isValidPhone(phone)) {
                    ServletUtil.setFlashError(request, "Provide a valid name (min 2 chars) and 10-digit phone.");
                    response.sendRedirect(request.getContextPath() + "/profile");
                    return;
                }
                if (userDAO.updateProfile(currentUser.getId(), name, phone)) {
                    currentUser.setName(name);
                    currentUser.setPhone(phone);
                    ServletUtil.setFlashSuccess(request, "Profile updated successfully.");
                }
            } else if ("changePassword".equals(action)) {
                String currentPass = request.getParameter("currentPassword");
                String newPass = request.getParameter("newPassword");
                String confirmPass = request.getParameter("confirmPassword");

                if (ValidationUtil.isBlank(newPass) || newPass.length() < 6 || !newPass.equals(confirmPass)) {
                    ServletUtil.setFlashError(request, "New password must be at least 6 characters and match confirmation.");
                    response.sendRedirect(request.getContextPath() + "/profile");
                    return;
                }

                if (userDAO.verifyCurrentPasswordAndUpdate(currentUser.getId(), currentPass, newPass)) {
                    ServletUtil.setFlashSuccess(request, "Password changed successfully.");
                } else {
                    ServletUtil.setFlashError(request, "Current password is incorrect.");
                }
            }
            response.sendRedirect(request.getContextPath() + "/profile");
        } catch (SQLException e) {
            throw new ServletException("Unable to update profile.", e);
        }
    }
}
