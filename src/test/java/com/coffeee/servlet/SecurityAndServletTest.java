package com.coffeee.servlet;

import com.coffeee.dao.CartDAO;
import com.coffeee.dao.ProductDAO;
import com.coffeee.dao.UserDAO;
import com.coffeee.filter.AuthFilter;
import com.coffeee.filter.CsrfFilter;
import com.coffeee.model.Product;
import com.coffeee.model.User;
import com.coffeee.util.LoginAttemptService;
import org.junit.jupiter.api.Test;

import javax.servlet.FilterChain;
import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityAndServletTest {

    @Test
    void csrfFilterRejectsMissingTokenAndAllowsMatchingToken() throws Exception {
        CsrfFilter filter = new CsrfFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getSession(true)).thenReturn(session);
        when(session.getAttribute(CsrfFilter.SESSION_TOKEN_ATTR)).thenReturn("secret-token-123");
        when(req.getMethod()).thenReturn("POST");
        when(req.getHeader("X-CSRF-Token")).thenReturn(null);
        when(req.getParameter("_csrf")).thenReturn("wrong-token");

        filter.doFilter(req, resp, chain);
        verify(resp).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
        verify(chain, never()).doFilter(req, resp);

        reset(resp, chain);
        when(req.getParameter("_csrf")).thenReturn("secret-token-123");
        filter.doFilter(req, resp, chain);
        verify(chain).doFilter(req, resp);
    }

    @Test
    void authFilterEnforcesCustomerAndAdminRoles() throws Exception {
        CartDAO cartDAO = mock(CartDAO.class);
        AuthFilter filter = new AuthFilter(cartDAO);
        FilterChain chain = mock(FilterChain.class);

        // Unauthenticated customer path -> redirect /login
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestURI()).thenReturn("/cart");
        when(req.getSession(false)).thenReturn(null);

        filter.doFilter(req, resp, chain);
        verify(resp).sendRedirect("/login");
        verify(chain, never()).doFilter(req, resp);

        // Customer trying /admin/products -> redirect /customer
        HttpSession custSession = mock(HttpSession.class);
        User customer = new User(2, "Cust", "c@coffeee.com", "9123456789", "Customer");
        when(custSession.getAttribute("currentUser")).thenReturn(customer);
        HttpServletRequest adminReq = mock(HttpServletRequest.class);
        HttpServletResponse adminResp = mock(HttpServletResponse.class);
        when(adminReq.getContextPath()).thenReturn("");
        when(adminReq.getRequestURI()).thenReturn("/admin/products");
        when(adminReq.getSession(false)).thenReturn(custSession);

        filter.doFilter(adminReq, adminResp, chain);
        verify(adminResp).sendRedirect("/customer");
        verify(chain, never()).doFilter(adminReq, adminResp);

        // Admin accessing /admin/products -> allowed
        HttpSession adminSession = mock(HttpSession.class);
        User admin = new User(1, "Admin", "a@coffeee.com", "9876543210", "Admin");
        when(adminSession.getAttribute("currentUser")).thenReturn(admin);
        when(adminReq.getSession(false)).thenReturn(adminSession);
        reset(adminResp, chain);

        filter.doFilter(adminReq, adminResp, chain);
        verify(chain).doFilter(adminReq, adminResp);
    }

    @Test
    void loginServletRateLimitsAfterFiveFailures() throws Exception {
        UserDAO userDAO = mock(UserDAO.class);
        LoginAttemptService attempts = new LoginAttemptService();
        LoginServlet servlet = new LoginServlet(userDAO, attempts);

        when(userDAO.authenticate("test@coffeee.com", "bad")).thenReturn(Optional.empty());

        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS; i++) {
            HttpServletRequest req = mock(HttpServletRequest.class);
            HttpServletResponse resp = mock(HttpServletResponse.class);
            RequestDispatcher rd = mock(RequestDispatcher.class);
            when(req.getParameter("Email")).thenReturn("test@coffeee.com");
            when(req.getParameter("Password")).thenReturn("bad");
            when(req.getRemoteAddr()).thenReturn("10.0.0.1");
            when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(rd);
            servlet.doPost(req, resp);
        }

        HttpServletRequest blockedReq = mock(HttpServletRequest.class);
        HttpServletResponse blockedResp = mock(HttpServletResponse.class);
        RequestDispatcher rd = mock(RequestDispatcher.class);
        when(blockedReq.getParameter("Email")).thenReturn("test@coffeee.com");
        when(blockedReq.getParameter("Password")).thenReturn("any");
        when(blockedReq.getRemoteAddr()).thenReturn("10.0.0.1");
        when(blockedReq.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(rd);

        servlet.doPost(blockedReq, blockedResp);
        verify(blockedReq).setAttribute(eq("errorMessage"), contains("Too many failed login attempts"));
        verify(userDAO, times(LoginAttemptService.MAX_ATTEMPTS)).authenticate(anyString(), anyString());
    }

    @Test
    void cartServletBlocksOutOfStockAndAddsAvailableItemsViaAjax() throws Exception {
        CartDAO cartDAO = mock(CartDAO.class);
        ProductDAO productDAO = mock(ProductDAO.class);
        CartServlet servlet = new CartServlet(cartDAO, productDAO);

        User customer = new User(2, "Cust", "c@coffeee.com", "9123456789", "Customer");
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("currentUser")).thenReturn(customer);

        // Out of stock item
        HttpServletRequest reqOut = mock(HttpServletRequest.class);
        HttpServletResponse respOut = mock(HttpServletResponse.class);
        StringWriter swOut = new StringWriter();
        when(reqOut.getSession(false)).thenReturn(session);
        when(reqOut.getParameter("action")).thenReturn("add");
        when(reqOut.getParameter("productId")).thenReturn("1");
        when(reqOut.getParameter("quantity")).thenReturn("1");
        when(reqOut.getHeader("X-Requested-With")).thenReturn("XMLHttpRequest");
        when(respOut.getWriter()).thenReturn(new PrintWriter(swOut));
        when(productDAO.findById(1)).thenReturn(Optional.of(
                new Product(1, "Espresso", "Shot", new BigDecimal("80.00"), "Hot Coffee", "image/menu-1.png", false)
        ));

        servlet.doPost(reqOut, respOut);
        verify(respOut).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        assertTrue(swOut.toString().contains("out of stock"));

        // Available item
        HttpServletRequest reqOk = mock(HttpServletRequest.class);
        HttpServletResponse respOk = mock(HttpServletResponse.class);
        StringWriter swOk = new StringWriter();
        when(reqOk.getSession(false)).thenReturn(session);
        when(reqOk.getParameter("action")).thenReturn("add");
        when(reqOk.getParameter("productId")).thenReturn("2");
        when(reqOk.getParameter("quantity")).thenReturn("1");
        when(reqOk.getHeader("X-Requested-With")).thenReturn("XMLHttpRequest");
        when(respOk.getWriter()).thenReturn(new PrintWriter(swOk));
        when(productDAO.findById(2)).thenReturn(Optional.of(
                new Product(2, "Latte", "Creamy", new BigDecimal("120.00"), "Hot Coffee", "image/menu-2.png", true)
        ));
        when(cartDAO.getTotalItemCount(2)).thenReturn(4);

        servlet.doPost(reqOk, respOk);
        verify(cartDAO).addOrIncrement(2, 2, 1);
        assertTrue(swOk.toString().contains("\"cartCount\":4"));
    }
}
