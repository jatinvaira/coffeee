<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<section class="footer">
  <br />
  <a href="${pageContext.request.contextPath}/home" class="bottom-logo">coffeee <i class="fas fa-mug-hot"></i></a>
  <br /><br />
  <div class="box-container">
    <div class="box">
      <h3>quick links</h3>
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
          <a href="${pageContext.request.contextPath}/home#about"><i class="fas fa-arrow-right"></i>About Us</a>
          <a href="${pageContext.request.contextPath}/home#review"><i class="fas fa-arrow-right"></i>Feedback</a>
          <a href="${pageContext.request.contextPath}/about"><i class="fas fa-arrow-right"></i>Contact Us</a>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="box">
      <h3>contact info</h3>
      <a href="tel:+911234567890"><i class="fas fa-phone"></i> +91-123-456-7890</a>
      <a href="mailto:coffeee@gmail.com"><i class="fas fa-envelope"></i> coffeee@gmail.com</a>
      <a href="${pageContext.request.contextPath}/about#map"><i class="fas fa-map-marker-alt"></i> Bangalore, Karnataka</a>
    </div>

    <div class="box">
      <h3>follow us</h3>
      <a href="#"><i class="fab fa-facebook-f"></i> facebook</a>
      <a href="#"><i class="fab fa-twitter"></i> twitter</a>
      <a href="#"><i class="fab fa-instagram"></i> instagram</a>
    </div>
  </div>
</section>
<script src="https://unpkg.com/swiper@7/swiper-bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/script.js"></script>
<script src="${pageContext.request.contextPath}/js/cart.js"></script>
