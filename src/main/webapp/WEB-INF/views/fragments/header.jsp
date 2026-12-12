<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<header class="header">
  <div id="menu-btn" class="fas fa-bars"></div>
  <a href="${pageContext.request.contextPath}/home" class="logo">coffeee <i class="fas fa-mug-hot"></i></a>
  <nav class="navbar">
    <a href="${pageContext.request.contextPath}/home">Home</a>
    <a href="${pageContext.request.contextPath}/home#menu">Menu</a>
    <a href="${pageContext.request.contextPath}/home#project">Project</a>
    <a href="${pageContext.request.contextPath}/about">About Us</a>
    <a href="${pageContext.request.contextPath}/home#review">Reviews</a>
  </nav>
  <div class="header-actions">
    <a href="${pageContext.request.contextPath}/login" class="btn btn-outline btn-sm">Sign In</a>
    <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-sm">Sign Up</a>
  </div>
</header>
