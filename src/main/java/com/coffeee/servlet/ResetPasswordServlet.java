package com.coffeee.servlet;

import com.coffeee.dao.PasswordResetDAO;
import com.coffeee.util.ServletUtil;
import com.coffeee.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/reset-password"})
public class ResetPasswordServlet extends HttpServlet {

    private final PasswordResetDAO resetDAO = new PasswordResetDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = ValidationUtil.trim(request.getParameter("token"));
        try {
            if (!resetDAO.isTokenValid(token)) {
                ServletUtil.setFlashError(request, "This password reset link is invalid or has expired.");
                response.sendRedirect(request.getContextPath() + "/forgot-password");
                return;
            }
            request.setAttribute("token", token);
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to validate reset token.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = ValidationUtil.trim(request.getParameter("token"));
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (ValidationUtil.isBlank(newPassword) || newPassword.length() < 6 || !newPassword.equals(confirmPassword)) {
            request.setAttribute("token", token);
            request.setAttribute("errorMessage", "Password must be at least 6 characters and match confirmation.");
            request.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(request, response);
            return;
        }

        try {
            if (resetDAO.consumeTokenAndResetPassword(token, newPassword)) {
                ServletUtil.setFlashSuccess(request, "Password reset complete. You can now sign in.");
                response.sendRedirect(request.getContextPath() + "/login");
            } else {
                ServletUtil.setFlashError(request, "This password reset link is invalid or has expired.");
                response.sendRedirect(request.getContextPath() + "/forgot-password");
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to reset password.", e);
        }
    }
}
