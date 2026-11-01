package com.coffeee.servlet;

import com.coffeee.dao.PasswordResetDAO;
import com.coffeee.util.ServletUtil;
import com.coffeee.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet(urlPatterns = {"/forgot-password"})
public class ForgotPasswordServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(ForgotPasswordServlet.class);
    private final PasswordResetDAO resetDAO = new PasswordResetDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletUtil.consumeFlashMessages(request);
        request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = ValidationUtil.trim(request.getParameter("Email"));
        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Please enter a valid email address.");
            request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
            return;
        }

        try {
            Optional<String> tokenOpt = resetDAO.createResetTokenForEmail(email);
            if (tokenOpt.isPresent()) {
                String resetPath = request.getContextPath() + "/reset-password?token=" + tokenOpt.get();
                log.info("Password reset requested for {}: {}", email, resetPath);
                // Expose demo reset link in local/dev environments when no SMTP gateway is configured
                if (!"production".equalsIgnoreCase(System.getenv("APP_ENV"))) {
                    request.setAttribute("demoResetLink", resetPath);
                }
            }
            request.setAttribute("infoMessage",
                    "If an account exists for that email, a password reset link has been generated (valid for 30 minutes).");
            request.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to process password reset request.", e);
        }
    }
}
