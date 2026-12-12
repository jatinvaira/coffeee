<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Your Cart — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Your Order</span>
      <h1 class="section-title">Shopping Cart</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="card-panel">
        <c:choose>
          <c:when test="${empty cartItems}">
            <div class="empty-state">
              <p>Your cart is currently empty.</p>
              <a href="${pageContext.request.contextPath}/customer#menu" class="btn">Browse Menu</a>
            </div>
          </c:when>
          <c:otherwise>
            <table class="data-table">
              <thead>
                <tr>
                  <th>Item</th>
                  <th>Unit Price</th>
                  <th>Quantity</th>
                  <th>Total</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="item" items="${cartItems}">
                  <c:set var="resolvedImg" value="${fn:startsWith(item.imageUrl, 'http') ? item.imageUrl : pageContext.request.contextPath.concat('/').concat(item.imageUrl)}" />
                  <tr>
                    <td>
                      <div class="inline-actions">
                        <img src="<c:out value='${resolvedImg}' />" alt="<c:out value='${item.productName}' />" style="height: 4.5rem;" />
                        <strong><c:out value="${item.productName}" /></strong>
                      </div>
                    </td>
                    <td>₹<fmt:formatNumber value="${item.unitPrice}" minFractionDigits="2" maxFractionDigits="2" /></td>
                    <td>
                      <form action="${pageContext.request.contextPath}/cart" method="post" class="inline-actions">
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                        <input type="hidden" name="action" value="update" />
                        <input type="hidden" name="productId" value="${item.productId}" />
                        <input type="number" name="quantity" value="${item.quantity}" min="1" max="50" class="qty-input" />
                        <button type="submit" class="btn btn-sm">Update</button>
                      </form>
                    </td>
                    <td>₹<fmt:formatNumber value="${item.lineTotal}" minFractionDigits="2" maxFractionDigits="2" /></td>
                    <td>
                      <form action="${pageContext.request.contextPath}/cart" method="post">
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                        <input type="hidden" name="action" value="remove" />
                        <input type="hidden" name="productId" value="${item.productId}" />
                        <button type="submit" class="btn btn-sm btn-danger">Remove</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>

            <div class="checkout-summary">
              <form action="${pageContext.request.contextPath}/cart" method="post">
                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                <input type="hidden" name="action" value="clear" />
                <button type="submit" class="btn btn-sm btn-danger">Clear Cart</button>
              </form>
              <div class="inline-actions">
                <strong style="font-size: 2rem;">Subtotal: ₹<fmt:formatNumber value="${cartSubtotal}" minFractionDigits="2" maxFractionDigits="2" /></strong>
                <a href="${pageContext.request.contextPath}/customer#menu" class="btn btn-outline">Continue Shopping</a>
                <a href="${pageContext.request.contextPath}/checkout" class="btn btn-primary">Proceed to Checkout</a>
              </div>
            </div>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
