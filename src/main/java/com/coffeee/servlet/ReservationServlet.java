package com.coffeee.servlet;

import com.coffeee.dao.ReservationDAO;
import com.coffeee.model.Reservation;
import com.coffeee.model.User;
import com.coffeee.util.ServletUtil;
import com.coffeee.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

@WebServlet(urlPatterns = {"/reservations", "/reserve_table.jsp"})
public class ReservationServlet extends HttpServlet {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        try {
            request.setAttribute("myReservations", reservationDAO.findByUserId(user.getId()));
            request.setAttribute("todayDate", LocalDate.now().toString());
            ServletUtil.consumeFlashMessages(request);
            request.getRequestDispatcher("/WEB-INF/views/reservations.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load reservations.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getCurrentUser(request);
        String action = ValidationUtil.trim(request.getParameter("action"));

        if ("cancel".equals(action)) {
            handleCancel(request, response, user);
            return;
        }

        String name = ValidationUtil.trim(request.getParameter("Name"));
        String email = ValidationUtil.trim(request.getParameter("Email"));
        String phone = ValidationUtil.trim(request.getParameter("Phone"));
        String dateStr = ValidationUtil.trim(request.getParameter("Date"));
        String aTimeStr = ValidationUtil.trim(request.getParameter("ATime"));
        String dTimeStr = ValidationUtil.trim(request.getParameter("DTime"));
        String guestsStr = ValidationUtil.trim(request.getParameter("Guests"));
        String message = ValidationUtil.trim(request.getParameter("Info"));

        Optional<LocalDate> dateOpt = ValidationUtil.parseFutureOrTodayDate(dateStr);
        Optional<LocalTime> aTimeOpt = ValidationUtil.parseTime(aTimeStr);
        Optional<LocalTime> dTimeOpt = ValidationUtil.parseTime(dTimeStr);
        Optional<Integer> guestsOpt = ValidationUtil.parseIntInRange(guestsStr, 1, 20);

        String error = validateReservation(name, email, phone, dateOpt, aTimeOpt, dTimeOpt, guestsOpt);
        if (error != null) {
            try {
                request.setAttribute("errorMessage", error);
                request.setAttribute("myReservations", reservationDAO.findByUserId(user.getId()));
                request.setAttribute("todayDate", LocalDate.now().toString());
                request.getRequestDispatcher("/WEB-INF/views/reservations.jsp").forward(request, response);
            } catch (SQLException e) {
                throw new ServletException("Unable to reload reservations.", e);
            }
            return;
        }

        Reservation r = new Reservation();
        r.setUserId(user.getId());
        r.setName(name);
        r.setEmail(email);
        r.setPhone(phone);
        r.setDate(Date.valueOf(dateOpt.get()));
        r.setArrivalTime(Time.valueOf(aTimeOpt.get()));
        r.setDepartureTime(Time.valueOf(dTimeOpt.get()));
        r.setGuests(guestsOpt.get());
        r.setMessage(message);

        try {
            reservationDAO.create(r);
            ServletUtil.setFlashSuccess(request, "Table reservation submitted! Status: Pending confirmation.");
            response.sendRedirect(request.getContextPath() + "/reservations");
        } catch (SQLException e) {
            throw new ServletException("Unable to save reservation.", e);
        }
    }

    private void handleCancel(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        Optional<Integer> idOpt = ValidationUtil.parseIntInRange(request.getParameter("id"), 1, Integer.MAX_VALUE);
        if (idOpt.isPresent()) {
            try {
                if (reservationDAO.cancelByUser(idOpt.get(), user.getId())) {
                    ServletUtil.setFlashSuccess(request, "Reservation #" + idOpt.get() + " cancelled.");
                } else {
                    ServletUtil.setFlashError(request, "Only pending reservations can be cancelled.");
                }
            } catch (SQLException e) {
                throw new ServletException("Unable to cancel reservation.", e);
            }
        }
        response.sendRedirect(request.getContextPath() + "/reservations");
    }

    private String validateReservation(String name, String email, String phone,
                                       Optional<LocalDate> dateOpt, Optional<LocalTime> aTimeOpt,
                                       Optional<LocalTime> dTimeOpt, Optional<Integer> guestsOpt) {
        if (ValidationUtil.isBlank(name)) {
            return "Please enter a name for the reservation.";
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            return "Phone number must be 10 digits.";
        }
        if (dateOpt.isEmpty()) {
            return "Please select today or a future date.";
        }
        if (aTimeOpt.isEmpty() || dTimeOpt.isEmpty() || !aTimeOpt.get().isBefore(dTimeOpt.get())) {
            return "Departure time must be after arrival time.";
        }
        if (guestsOpt.isEmpty()) {
            return "Number of guests must be between 1 and 20.";
        }
        return null;
    }
}
