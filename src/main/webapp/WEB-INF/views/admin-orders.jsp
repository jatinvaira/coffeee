<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Manage Orders — Coffeee Admin</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_admin.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Admin Portal</span>
      <h1 class="section-title">Customer Orders</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="menu-categories" style="margin-bottom: 2rem; justify-content: center;">
        <c:forEach var="st" items="${['All', 'Pending', 'Preparing', 'Completed', 'Cancelled']}">
          <a href="${pageContext.request.contextPath}/admin/orders?status=${st}"
             class="filter-pill ${statusFilter == st ? 'active' : ''}"><c:out value="${st}" /></a>
        </c:forEach>
      </div>

      <c:choose>
        <c:when test="${empty orders}">
          <div class="card-panel empty-state">No orders found for this filter.</div>
        </c:when>
        <c:otherwise>
          <c:forEach var="order" items="${orders}">
            <div class="card-panel">
              <div class="checkout-summary" style="margin-top: 0; padding-top: 0; border-top: none; margin-bottom: 1.5rem;">
                <div>
                  <h2>Order #<c:out value="${order.orderId}" /> &mdash; <c:out value="${order.customerName}" /></h2>
                  <p style="font-size: 1.4rem;">
                    <c:out value="${order.customerEmail}" /> &bull; <c:out value="${order.phone}" /> &bull;
                    <c:out value="${order.paymentMethod}" /> (<c:out value="${order.paymentStatus}" />)<br />
                    Address: <c:out value="${order.deliveryAddress}" />
                  </p>
                </div>
                <div class="inline-actions">
                  <strong style="font-size: 1.8rem;">₹<fmt:formatNumber value="${order.totalAmount}" minFractionDigits="2" maxFractionDigits="2" /></strong>
                  <span class="status-pill status-${order.status}"><c:out value="${order.status}" /></span>
                  <form action="${pageContext.request.contextPath}/admin/orders" method="post" class="inline-actions">
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                    <input type="hidden" name="orderId" value="${order.orderId}" />
                    <select name="status" class="qty-input" style="width: auto;">
                      <option value="Pending" ${order.status == 'Pending' ? 'selected' : ''}>Pending</option>
                      <option value="Preparing" ${order.status == 'Preparing' ? 'selected' : ''}>Preparing</option>
                      <option value="Completed" ${order.status == 'Completed' ? 'selected' : ''}>Completed</option>
                      <option value="Cancelled" ${order.status == 'Cancelled' ? 'selected' : ''}>Cancelled</option>
                    </select>
                    <button type="submit" class="btn btn-sm">Update</button>
                  </form>
                </div>
              </div>

              <table class="data-table">
                <thead>
                  <tr>
                    <th>Item</th>
                    <th>Unit Price</th>
                    <th>Qty</th>
                    <th>Line Total</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="item" items="${order.items}">
                    <tr>
                      <td><c:out value="${item.productName}" /></td>
                      <td>₹<fmt:formatNumber value="${item.unitPrice}" minFractionDigits="2" maxFractionDigits="2" /></td>
                      <td><c:out value="${item.quantity}" /></td>
                      <td>₹<fmt:formatNumber value="${item.lineTotal}" minFractionDigits="2" maxFractionDigits="2" /></td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:forEach>

          <c:if test="${totalPages > 1}">
            <div class="pagination">
              <c:forEach var="p" begin="1" end="${totalPages}">
                <a href="${pageContext.request.contextPath}/admin/orders?status=${statusFilter}&page=${p}"
                   class="btn btn-sm ${p == currentPage ? 'active' : ''}">${p}</a>
              </c:forEach>
            </div>
          </c:if>
        </c:otherwise>
      </c:choose>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
