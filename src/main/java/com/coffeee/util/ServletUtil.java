package com.coffeee.util;

import com.coffeee.model.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class ServletUtil {

    private ServletUtil() {
    }

    public static User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null ? (User) session.getAttribute("currentUser") : null;
    }

    public static void setFlashSuccess(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute("flashSuccess", message);
    }

    public static void setFlashError(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute("flashError", message);
    }

    public static void consumeFlashMessages(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object success = session.getAttribute("flashSuccess");
        if (success != null) {
            request.setAttribute("flashSuccess", success);
            session.removeAttribute("flashSuccess");
        }
        Object error = session.getAttribute("flashError");
        if (error != null) {
            request.setAttribute("flashError", error);
            session.removeAttribute("flashError");
        }
    }
}
