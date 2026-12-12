<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Add Review — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css?v=20261213" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Guest Feedback</span>
      <h1 class="section-title">Add Your Review</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="auth-wrapper">
      <div class="auth-card">
        <h2>Share Your Experience</h2>
        <p class="auth-sub">Rate your coffee and service (1 to 5 stars).</p>
        <form action="${pageContext.request.contextPath}/reviews" method="post">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <label class="form-label" for="revName">Your Name</label>
          <input type="text" id="revName" placeholder="Name" name="name" class="box" value="<c:out value='${sessionScope.currentUser.name}' />" required />
          <label class="form-label" for="revEmail">Email</label>
          <input type="email" id="revEmail" placeholder="Email" name="email" class="box" value="<c:out value='${sessionScope.currentUser.email}' />" required />
          <label class="form-label" for="revStar">Rating</label>
          <select id="revStar" name="star" class="box" required>
            <option value="5">5 Stars — Excellent</option>
            <option value="4">4 Stars — Very Good</option>
            <option value="3">3 Stars — Good</option>
            <option value="2">2 Stars — Fair</option>
            <option value="1">1 Star — Poor</option>
          </select>
          <label class="form-label" for="revText">Your Review</label>
          <textarea id="revText" placeholder="Tell us what you loved..." class="box" name="review" rows="5" required></textarea>
          <button type="submit" class="btn btn-primary btn-block">Submit Review</button>
        </form>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
