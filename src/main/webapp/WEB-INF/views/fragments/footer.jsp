<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<footer class="footer">
  <div class="container">
    <a href="${pageContext.request.contextPath}/home" class="bottom-logo">coffeee <i class="fas fa-mug-hot"></i></a>
    <p style="font-size: 1.45rem; color: rgba(248, 243, 236, 0.7); margin-top: 0.8rem; max-width: 52rem;">
      Specialty Chikmagalur &amp; Coorg Arabica brewed fresh daily &mdash; built as a full-stack Java 17 MVC showcase.
    </p>

    <div class="box-container">
      <div class="box">
        <h3>Quick Links</h3>
        <c:choose>
          <c:when test="${not empty sessionScope.currentUser and sessionScope.currentUser.admin}">
            <a href="${pageContext.request.contextPath}/admin"><i class="fas fa-arrow-right"></i>Dashboard</a>
            <a href="${pageContext.request.contextPath}/admin/products"><i class="fas fa-arrow-right"></i>Manage Products</a>
            <a href="${pageContext.request.contextPath}/admin/orders"><i class="fas fa-arrow-right"></i>Manage Orders</a>
            <a href="${pageContext.request.contextPath}/admin/reservations"><i class="fas fa-arrow-right"></i>Manage Reservations</a>
            <a href="${pageContext.request.contextPath}/admin/users"><i class="fas fa-arrow-right"></i>Manage Users</a>
            <a href="${pageContext.request.contextPath}/admin/reviews"><i class="fas fa-arrow-right"></i>Moderate Reviews</a>
          </c:when>
          <c:when test="${not empty sessionScope.currentUser}">
            <a href="${pageContext.request.contextPath}/customer"><i class="fas fa-arrow-right"></i>Home</a>
            <a href="${pageContext.request.contextPath}/customer#menu"><i class="fas fa-arrow-right"></i>Menu</a>
            <a href="${pageContext.request.contextPath}/cart"><i class="fas fa-arrow-right"></i>Cart</a>
            <a href="${pageContext.request.contextPath}/orders"><i class="fas fa-arrow-right"></i>My Orders</a>
            <a href="${pageContext.request.contextPath}/reservations"><i class="fas fa-arrow-right"></i>Reserve Table</a>
            <a href="${pageContext.request.contextPath}/profile"><i class="fas fa-arrow-right"></i>My Profile</a>
          </c:when>
          <c:otherwise>
            <a href="${pageContext.request.contextPath}/home"><i class="fas fa-arrow-right"></i>Home</a>
            <a href="${pageContext.request.contextPath}/home#menu"><i class="fas fa-arrow-right"></i>Menu</a>
            <a href="${pageContext.request.contextPath}/home#project"><i class="fas fa-arrow-right"></i>About the Project</a>
            <a href="${pageContext.request.contextPath}/about"><i class="fas fa-arrow-right"></i>About Us &amp; Branches</a>
            <a href="${pageContext.request.contextPath}/login"><i class="fas fa-arrow-right"></i>Demo Login</a>
          </c:otherwise>
        </c:choose>
      </div>

      <div class="box">
        <h3>Café Info</h3>
        <a href="tel:+918041234567"><i class="fas fa-phone"></i> +91-80-4123-4567</a>
        <a href="mailto:hello@coffeee.vaira.cc"><i class="fas fa-envelope"></i> hello@coffeee.vaira.cc</a>
        <a href="${pageContext.request.contextPath}/about#map"><i class="fas fa-map-marker-alt"></i> Koramangala &bull; Indiranagar &bull; MG Road</a>
      </div>

      <div class="box">
        <h3>Developer</h3>
        <a href="https://folio.vaira.cc" target="_blank" rel="noopener noreferrer"><i class="fas fa-globe"></i> folio.vaira.cc</a>
        <a href="${pageContext.request.contextPath}/home#project"><i class="fas fa-code"></i> Java 17 MVC + Docker</a>
        <a href="${pageContext.request.contextPath}/health"><i class="fas fa-heartbeat"></i> System Health</a>
      </div>
    </div>
  </div>
</footer>
<script src="https://unpkg.com/swiper@7/swiper-bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/script.js?v=20261213"></script>
<script src="${pageContext.request.contextPath}/js/cart.js?v=20261213"></script>
