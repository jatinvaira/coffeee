<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>My Orders — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Track Purchases</span>
      <h1 class="section-title">My Order History</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <c:choose>
        <c:when test="${empty orders}">
          <div class="card-panel empty-state">
            <p>You haven't placed any orders yet.</p>
            <a href="${pageContext.request.contextPath}/customer#menu" class="btn">Explore Menu</a>
          </div>
        </c:when>
        <c:otherwise>
          <c:forEach var="order" items="${orders}">
            <div class="card-panel">
              <div class="checkout-summary" style="margin-top: 0; padding-top: 0; border-top: none; margin-bottom: 1.5rem;">
                <div>
                  <h2>Order #<c:out value="${order.orderId}" /></h2>
                  <p style="font-size: 1.4rem;">
                    Payment: <c:out value="${order.paymentMethod}" /> (<c:out value="${order.paymentStatus}" />)
                    <c:if test="${not empty order.paymentReference}">
                      &bull; Ref: <code><c:out value="${order.paymentReference}" /></code>
                    </c:if><br />
                    Deliver to: <c:out value="${order.deliveryAddress}" />
                  </p>
                </div>
                <div class="inline-actions">
                  <span class="status-pill status-${order.status}"><c:out value="${order.status}" /></span>
                  <strong style="font-size: 1.9rem;">₹<fmt:formatNumber value="${order.totalAmount}" minFractionDigits="2" maxFractionDigits="2" /></strong>
                  <a href="${pageContext.request.contextPath}/order-receipt?id=${order.orderId}" class="btn btn-sm">Receipt</a>
                  <c:if test="${order.status == 'Pending'}">
                    <form action="${pageContext.request.contextPath}/orders" method="post" onsubmit="return confirm('Cancel this order?')">
                      <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                      <input type="hidden" name="action" value="cancel" />
                      <input type="hidden" name="orderId" value="${order.orderId}" />
                      <button type="submit" class="btn btn-sm btn-danger">Cancel</button>
                    </form>
                  </c:if>
                </div>
              </div>

              <table class="data-table">
                <thead>
                  <tr>
                    <th>Item</th>
                    <th>Unit Price</th>
                    <th>Qty</th>
                    <th>Total</th>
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
        </c:otherwise>
      </c:choose>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
