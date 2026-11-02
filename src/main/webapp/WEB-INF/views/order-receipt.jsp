<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Receipt #${order.orderId} — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="page-section">
    <div class="no-print">
      <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />
    </div>

    <div class="receipt-box">
      <div class="checkout-summary" style="margin-top: 0; padding-top: 0; border-top: none;">
        <div>
          <h1 style="font-size: 2.8rem;">coffeee <i class="fas fa-mug-hot"></i></h1>
          <p style="font-size: 1.4rem;">Order Receipt #<c:out value="${order.orderId}" /></p>
        </div>
        <div style="text-align: right; font-size: 1.4rem;">
          <span class="status-pill status-${order.status}"><c:out value="${order.status}" /></span><br />
          <small><fmt:formatDate value="${order.createdAt}" pattern="yyyy-MM-dd HH:mm" /></small>
        </div>
      </div>

      <hr style="border-top: 1px solid rgba(68,68,51,0.2); margin: 1.5rem 0;" />

      <div style="font-size: 1.4rem; margin-bottom: 1.5rem;">
        <strong>Customer:</strong> <c:out value="${order.customerName}" /> (<c:out value="${order.customerEmail}" />)<br />
        <strong>Phone:</strong> <c:out value="${order.phone}" /><br />
        <strong>Address:</strong> <c:out value="${order.deliveryAddress}" /><br />
        <strong>Payment:</strong> <c:out value="${order.paymentMethod}" /> &mdash; <c:out value="${order.paymentStatus}" />
        <c:if test="${not empty order.paymentReference}">
          (Ref: <c:out value="${order.paymentReference}" />)
        </c:if>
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

      <div style="margin-top: 2rem; font-size: 1.5rem; max-width: 34rem; margin-left: auto;">
        <div style="display: flex; justify-content: space-between;"><span>Subtotal:</span><span>₹<fmt:formatNumber value="${order.subtotal}" minFractionDigits="2" maxFractionDigits="2" /></span></div>
        <c:if test="${order.discountAmount > 0}">
          <div style="display: flex; justify-content: space-between; color: #276749;"><span>Discount (<c:out value="${order.couponCode}" />):</span><span>-₹<fmt:formatNumber value="${order.discountAmount}" minFractionDigits="2" maxFractionDigits="2" /></span></div>
        </c:if>
        <div style="display: flex; justify-content: space-between;"><span>Tax (5% GST):</span><span>₹<fmt:formatNumber value="${order.taxAmount}" minFractionDigits="2" maxFractionDigits="2" /></span></div>
        <div style="display: flex; justify-content: space-between;"><span>Delivery Fee:</span><span>₹<fmt:formatNumber value="${order.deliveryFee}" minFractionDigits="2" maxFractionDigits="2" /></span></div>
        <div style="display: flex; justify-content: space-between; font-size: 2rem; font-weight: 700; border-top: 2px solid rgba(68,68,51,0.2); margin-top: 0.6rem; padding-top: 0.6rem;">
          <span>Total Paid/Due:</span><span>₹<fmt:formatNumber value="${order.totalAmount}" minFractionDigits="2" maxFractionDigits="2" /></span>
        </div>
      </div>

      <div class="inline-actions no-print" style="margin-top: 2.5rem;">
        <button type="button" onclick="window.print()" class="btn">Print / Save PDF</button>
        <a href="${pageContext.request.contextPath}/orders" class="btn">Back to Orders</a>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
