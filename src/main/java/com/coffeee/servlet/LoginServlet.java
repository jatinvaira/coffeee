package com.coffeee.servlet;

import com.coffeee.dao.UserDAO;
import com.coffeee.model.User;
import com.coffeee.util.LoginAttemptService;
import com.coffeee.util.ServletUtil;
import com.coffeee.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet(urlPatterns = {"/login", "/Login.jsp"})
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO;
    private final LoginAttemptService attemptService;

    public LoginServlet() {
        this(new UserDAO(), new LoginAttemptService());
    }

    public LoginServlet(UserDAO userDAO, LoginAttemptService attemptService) {
        this.userDAO = userDAO;
        this.attemptService = attemptService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletUtil.getCurrentUser(request);
        if (currentUser != null) {
            response.sendRedirect(request.getContextPath() + (currentUser.isAdmin() ? "/admin" : "/customer"));
            return;
        }
        ServletUtil.consumeFlashMessages(request);
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = ValidationUtil.trim(request.getParameter("Email"));
        String password = request.getParameter("Password");

        if (!ValidationUtil.isValidEmail(email) || ValidationUtil.isBlank(password)) {
            request.setAttribute("errorMessage", "Please enter a valid email and password.");
            request.setAttribute("emailValue", email);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        String attemptKey = email.toLowerCase() + "|" + request.getRemoteAddr();
        if (attemptService.isBlocked(attemptKey)) {
            long mins = Math.max(1, (attemptService.remainingLockSeconds(attemptKey) + 59) / 60);
            request.setAttribute("errorMessage",
                    "Too many failed login attempts. Please try again in " + mins + " minute(s).");
            request.setAttribute("emailValue", email);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        try {
            Optional<User> userOpt = userDAO.authenticate(email, password);
            if (userOpt.isEmpty()) {
                attemptService.recordFailure(attemptKey);
                request.setAttribute("errorMessage", "Invalid email or password.");
                request.setAttribute("emailValue", email);
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            attemptService.recordSuccess(attemptKey);
            User user = userOpt.get();
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("currentUser", user);
            newSession.setAttribute("User", user.getRole());
            newSession.setAttribute("Email", user.getEmail());

            String target = user.isAdmin() ? "/admin" : "/customer";
            response.sendRedirect(request.getContextPath() + target);
        } catch (SQLException e) {
            throw new ServletException("Database error during login.", e);
        }
    }
}
