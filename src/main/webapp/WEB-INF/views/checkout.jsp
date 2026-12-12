<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Checkout — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <script>
    function togglePaymentFields() {
      const method = document.getElementById('paymentMethod').value;
      document.getElementById('upi-fields').style.display = method === 'UPI' ? 'block' : 'none';
      document.getElementById('card-fields').style.display = method === 'Card' ? 'block' : 'none';
    }
  </script>
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Final Step</span>
      <h1 class="section-title">Checkout &amp; Payment</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="card-panel">
        <h2>Order Summary</h2>
        <table class="data-table">
          <thead>
            <tr>
              <th>Product</th>
              <th>Qty</th>
              <th>Total</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="item" items="${cartItems}">
              <tr>
                <td><c:out value="${item.productName}" /></td>
                <td><c:out value="${item.quantity}" /></td>
                <td>₹<fmt:formatNumber value="${item.lineTotal}" minFractionDigits="2" maxFractionDigits="2" /></td>
              </tr>
            </c:forEach>
          </tbody>
        </table>

        <div style="margin-top: 2rem; font-size: 1.5rem; max-width: 40rem; margin-left: auto;">
          <div style="display: flex; justify-content: space-between; margin-bottom: 0.4rem;">
            <span>Subtotal:</span>
            <span>₹<fmt:formatNumber value="${pricing.subtotal()}" minFractionDigits="2" maxFractionDigits="2" /></span>
          </div>
          <c:if test="${pricing.discountAmount() > 0}">
            <div style="display: flex; justify-content: space-between; margin-bottom: 0.4rem; color: #276749;">
              <span>Promo (<c:out value="${pricing.appliedCouponCode()}" />):</span>
              <span>-₹<fmt:formatNumber value="${pricing.discountAmount()}" minFractionDigits="2" maxFractionDigits="2" /></span>
            </div>
          </c:if>
          <div style="display: flex; justify-content: space-between; margin-bottom: 0.4rem;">
            <span>Tax (5% GST):</span>
            <span>₹<fmt:formatNumber value="${pricing.taxAmount()}" minFractionDigits="2" maxFractionDigits="2" /></span>
          </div>
          <div style="display: flex; justify-content: space-between; margin-bottom: 0.8rem;">
            <span>Delivery Fee (Free over ₹250):</span>
            <span>₹<fmt:formatNumber value="${pricing.deliveryFee()}" minFractionDigits="2" maxFractionDigits="2" /></span>
          </div>
          <div style="display: flex; justify-content: space-between; font-size: 2rem; font-weight: 700; border-top: 2px solid rgba(68,68,51,0.2); padding-top: 0.8rem;">
            <span>Grand Total:</span>
            <span>₹<fmt:formatNumber value="${pricing.totalAmount()}" minFractionDigits="2" maxFractionDigits="2" /></span>
          </div>
        </div>

        <form action="${pageContext.request.contextPath}/checkout" method="post" class="inline-actions" style="margin-top: 2rem;">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <input type="hidden" name="action" value="applyCoupon" />
          <input type="hidden" name="deliveryAddress" value="<c:out value='${addressValue}' />" />
          <input type="hidden" name="phone" value="<c:out value='${phoneValue}' />" />
          <input type="text" name="couponCode" class="box" style="max-width: 24rem; margin: 0;"
                 placeholder="Promo code (COFFEE10 / WELCOME20)" value="<c:out value='${couponCode}' />" />
          <button type="submit" class="btn btn-sm">Apply Coupon</button>
          <c:if test="${not empty couponFeedback}">
            <span style="color: #9b2c2c; font-size: 1.4rem;"><c:out value="${couponFeedback}" /></span>
          </c:if>
          <c:if test="${not empty couponSuccess}">
            <span style="color: #276749; font-size: 1.4rem;"><c:out value="${couponSuccess}" /></span>
          </c:if>
        </form>
      </div>

      <div class="card-panel">
        <h2>Delivery &amp; Sandbox Payment</h2>
        <form action="${pageContext.request.contextPath}/checkout" method="post" class="styled-form">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <input type="hidden" name="couponCode" value="<c:out value='${pricing.appliedCouponCode()}' />" />

          <label class="form-label" for="deliveryAddress">Delivery Address</label>
          <textarea id="deliveryAddress" name="deliveryAddress" class="box" rows="3" placeholder="House / Street / Landmark, Bangalore" required><c:out value="${addressValue}" /></textarea>

          <label class="form-label" for="phone">Contact Phone (10 digits)</label>
          <input type="text" id="phone" name="phone" class="box" pattern="\d{10}" value="<c:out value='${phoneValue}' />" required />

          <label class="form-label" for="paymentMethod">Payment Method</label>
          <select id="paymentMethod" name="paymentMethod" class="box" onchange="togglePaymentFields()">
            <option value="Cash on Delivery">Cash on Delivery</option>
            <option value="UPI">UPI (Sandbox Instant Pay)</option>
            <option value="Card">Card (Sandbox Instant Pay)</option>
          </select>

          <div id="upi-fields" style="display: none; width: 100%;">
            <label class="form-label" for="upiId">Sandbox UPI ID</label>
            <input type="text" id="upiId" name="upiId" class="box" placeholder="demo@upi" />
          </div>

          <div id="card-fields" style="display: none; width: 100%;">
            <label class="form-label" for="cardLast4">Test Card Last 4 Digits</label>
            <input type="text" id="cardLast4" name="cardLast4" class="box" maxlength="4" pattern="\d{4}" placeholder="4242" />
          </div>

          <div class="inline-actions" style="margin-top: 1rem;">
            <a href="${pageContext.request.contextPath}/cart" class="btn btn-outline">Back to Cart</a>
            <button type="submit" class="btn btn-primary">Place Order</button>
          </div>
        </form>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
