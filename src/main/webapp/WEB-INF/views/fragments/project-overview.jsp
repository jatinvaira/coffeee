<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<section class="project-showcase" id="project">
  <div class="section-header">
    <span class="section-eyebrow">About This Project</span>
    <h2 class="section-title">Built with Java 17 MVC &amp; Docker</h2>
    <p class="section-subtitle">
      Coffeee is an end-to-end specialty coffee ordering, reservation, and store management platform
      powered by Java Servlets, JSP/JSTL, MySQL 8.0, HikariCP, and Flyway behind Nginx.
    </p>
  </div>

  <div class="project-grid">
    <div class="project-card">
      <i class="fas fa-shield-alt"></i>
      <h3>Security &amp; Auth</h3>
      <p>
        BCrypt password hashing, synchronizer-token CSRF protection across forms and AJAX requests,
        5-attempt login rate limiting, role-based route guards, and token-based password recovery.
      </p>
    </div>

    <div class="project-card">
      <i class="fas fa-shopping-bag"></i>
      <h3>Cart &amp; Checkout</h3>
      <p>
        Live menu search and category filtering, AJAX Add-to-Cart with stock checks, promo codes
        (<code>COFFEE10</code>, <code>WELCOME20</code>), 5% GST &amp; delivery pricing, and printable receipts.
      </p>
    </div>

    <div class="project-card">
      <i class="fas fa-calendar-check"></i>
      <h3>Bookings &amp; Reviews</h3>
      <p>
        Date and time-validated table reservations with instant status tracking, customer cancellations,
        and a 5-star customer review carousel escaped via JSTL.
      </p>
    </div>

    <div class="project-card">
      <i class="fas fa-chart-line"></i>
      <h3>Admin Portal &amp; CI</h3>
      <p>
        Revenue analytics, top-selling drinks, product CRUD with image uploads and stock toggles,
        paginated order/booking queues, user role controls, and JUnit 5 + Mockito + H2 tests.
      </p>
    </div>
  </div>

  <div class="project-cta">
    <c:choose>
      <c:when test="${empty sessionScope.currentUser}">
        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Try Live Demo (Customer / Admin)</a>
      </c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/orders" class="btn btn-primary">View My Orders</a>
      </c:otherwise>
    </c:choose>
    <a href="https://folio.vaira.cc" target="_blank" rel="noopener noreferrer" class="btn btn-outline">
      Developer Portfolio &mdash; folio.vaira.cc <i class="fas fa-external-link-alt"></i>
    </a>
  </div>
</section>
