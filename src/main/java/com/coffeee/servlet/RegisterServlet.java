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

@WebServlet(urlPatterns = {"/register", "/Register.jsp"})
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletUtil.getCurrentUser(request);
        if (currentUser != null) {
            response.sendRedirect(request.getContextPath() + (currentUser.isAdmin() ? "/admin" : "/customer"));
            return;
        }
        ServletUtil.consumeFlashMessages(request);
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = ValidationUtil.trim(request.getParameter("Name"));
        String email = ValidationUtil.trim(request.getParameter("Email"));
        String phone = ValidationUtil.trim(request.getParameter("Phone"));
        String password = request.getParameter("Password");
        String confirmPassword = request.getParameter("CPass");
        boolean agreed = request.getParameter("Check") != null;

        String error = validateRegistration(name, email, phone, password, confirmPassword, agreed);
        if (error != null) {
            preserveInputs(request, name, email, phone, error);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }

        try {
            if (userDAO.emailExists(email)) {
                preserveInputs(request, name, email, phone, "An account with this email already exists.");
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                return;
            }

            userDAO.registerCustomer(name, email, phone, password);
            ServletUtil.setFlashSuccess(request, "Account created! Please sign in.");
            response.sendRedirect(request.getContextPath() + "/login");
        } catch (SQLException e) {
            throw new ServletException("Database error during registration.", e);
        }
    }

    private String validateRegistration(String name, String email, String phone,
                                        String password, String confirmPassword, boolean agreed) {
        if (ValidationUtil.isBlank(name) || name.length() < 2) {
            return "Name must be at least 2 characters.";
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            return "Phone number must be 10 digits.";
        }
        if (ValidationUtil.isBlank(password) || password.length() < 6) {
            return "Password must be at least 6 characters.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        if (!agreed) {
            return "Please agree to the terms and conditions.";
        }
        return null;
    }

    private void preserveInputs(HttpServletRequest request, String name, String email, String phone, String error) {
        request.setAttribute("errorMessage", error);
        request.setAttribute("nameValue", name);
        request.setAttribute("emailValue", email);
        request.setAttribute("phoneValue", phone);
    }
}
