package com.coffeee.servlet;

import com.coffeee.dao.ReservationDAO;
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

@WebServlet(urlPatterns = {"/admin/reservations"})
public class AdminReservationServlet extends HttpServlet {

    private static final int PAGE_SIZE = 10;
    private static final Set<String> ALLOWED_STATUSES = Set.of("Pending", "Confirmed", "Cancelled");
    private final ReservationDAO reservationDAO = new ReservationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String statusFilter = ValidationUtil.trim(request.getParameter("status"));
        if (statusFilter.isEmpty()) {
            statusFilter = "All";
        }
        int page = ValidationUtil.parseIntInRange(request.getParameter("page"), 1, 1000).orElse(1);

        try {
            int totalItems = reservationDAO.countAll(statusFilter);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            page = Math.min(page, totalPages);

            request.setAttribute("reservations", reservationDAO.findAll(statusFilter, page, PAGE_SIZE));
            request.setAttribute("statusFilter", statusFilter);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/admin-reservations.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load reservations.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Optional<Integer> idOpt = ValidationUtil.parseIntInRange(request.getParameter("id"), 1, Integer.MAX_VALUE);
        String status = ValidationUtil.trim(request.getParameter("status"));

        if (idOpt.isPresent() && ALLOWED_STATUSES.contains(status)) {
            try {
                if (reservationDAO.updateStatus(idOpt.get(), status)) {
                    ServletUtil.setFlashSuccess(request, "Reservation #" + idOpt.get() + " marked as " + status + ".");
                }
            } catch (SQLException e) {
                throw new ServletException("Unable to update reservation status.", e);
            }
        } else {
            ServletUtil.setFlashError(request, "Invalid reservation status update.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/reservations");
    }
}
