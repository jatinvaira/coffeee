<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Admin Dashboard — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_admin.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Admin Portal</span>
      <h1 class="section-title">Store Overview</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-value">₹<fmt:formatNumber value="${totalRevenue}" minFractionDigits="0" maxFractionDigits="0" /></div>
          <div class="stat-label">Total Revenue</div>
          <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-sm" style="margin-top: 1rem;">View Orders</a>
        </div>
        <div class="stat-card">
          <div class="stat-value"><c:out value="${orderCount}" /></div>
          <div class="stat-label">Orders (<c:out value="${pendingOrderCount}" /> Pending)</div>
          <a href="${pageContext.request.contextPath}/admin/orders?status=Pending" class="btn btn-sm" style="margin-top: 1rem;">Pending Orders</a>
        </div>
        <div class="stat-card">
          <div class="stat-value"><c:out value="${productCount}" /></div>
          <div class="stat-label">Menu Products</div>
          <a href="${pageContext.request.contextPath}/admin/products" class="btn btn-sm" style="margin-top: 1rem;">Manage Products</a>
        </div>
        <div class="stat-card">
          <div class="stat-value"><c:out value="${pendingReservationCount}" /></div>
          <div class="stat-label">Pending Reservations</div>
          <a href="${pageContext.request.contextPath}/admin/reservations?status=Pending" class="btn btn-sm" style="margin-top: 1rem;">Review Bookings</a>
        </div>
      </div>

      <div class="card-panel">
        <h2>Top Selling Menu Items</h2>
        <c:choose>
          <c:when test="${empty topProducts}">
            <p class="empty-state">No sales recorded yet.</p>
          </c:when>
          <c:otherwise>
            <table class="data-table">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Units Sold</th>
                  <th>Revenue</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="stat" items="${topProducts}">
                  <tr>
                    <td><strong><c:out value="${stat.productName()}" /></strong></td>
                    <td><c:out value="${stat.unitsSold()}" /></td>
                    <td>₹<fmt:formatNumber value="${stat.revenue()}" minFractionDigits="2" maxFractionDigits="2" /></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/menu.jsp" />
  <jsp:include page="/WEB-INF/views/fragments/reviews.jsp" />
  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
