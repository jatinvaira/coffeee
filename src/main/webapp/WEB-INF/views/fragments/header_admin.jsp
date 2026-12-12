<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<header class="header">
  <div id="menu-btn" class="fas fa-bars"></div>
  <a href="${pageContext.request.contextPath}/admin" class="logo">coffeee <i class="fas fa-mug-hot"></i></a>
  <nav class="navbar">
    <a href="${pageContext.request.contextPath}/admin">Dashboard</a>
    <a href="${pageContext.request.contextPath}/admin/products">Products</a>
    <a href="${pageContext.request.contextPath}/admin/orders">Orders</a>
    <a href="${pageContext.request.contextPath}/admin/reservations">Reservations</a>
    <a href="${pageContext.request.contextPath}/admin/users">Users</a>
    <a href="${pageContext.request.contextPath}/admin/reviews">Reviews</a>
  </nav>
  <div class="header-actions">
    <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline btn-sm">Logout</a>
  </div>
</header>
