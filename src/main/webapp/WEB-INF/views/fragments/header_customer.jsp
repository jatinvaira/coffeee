<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<header class="header">
  <div id="menu-btn" class="fas fa-bars"></div>
  <a href="${pageContext.request.contextPath}/customer" class="logo">coffeee <i class="fas fa-mug-hot"></i></a>
  <nav class="navbar">
    <a href="${pageContext.request.contextPath}/customer">Home</a>
    <a href="${pageContext.request.contextPath}/customer#menu">Menu</a>
    <a href="${pageContext.request.contextPath}/orders">Orders</a>
    <a href="${pageContext.request.contextPath}/reservations">Reserve Table</a>
    <a href="${pageContext.request.contextPath}/reviews">Add Review</a>
    <a href="${pageContext.request.contextPath}/profile">Profile</a>
  </nav>
  <div class="header-actions">
    <a href="${pageContext.request.contextPath}/cart" class="btn btn-primary btn-sm">
      <i class="fas fa-shopping-cart"></i> Cart
      <span id="cart-count" class="cart-badge"><c:out value="${empty cartCount ? 0 : cartCount}" /></span>
    </a>
    <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline btn-sm">Logout</a>
  </div>
</header>
<div id="toast-notification" class="toast" role="status" aria-live="polite"></div>
