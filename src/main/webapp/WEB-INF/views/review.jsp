<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Add Review — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="book page-section">
    <h1 class="heading">feedback <span>add review</span></h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="form">
      <form action="${pageContext.request.contextPath}/reviews" method="post">
        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
        <div class="signup-t">Share Your Experience</div>
        <br />
        <input type="text" placeholder="Name" name="name" class="box" value="<c:out value='${sessionScope.currentUser.name}' />" required />
        <input type="email" placeholder="Email" name="email" class="box" value="<c:out value='${sessionScope.currentUser.email}' />" required />
        <select name="star" class="box" required>
          <option value="5">5 Stars — Excellent</option>
          <option value="4">4 Stars — Very Good</option>
          <option value="3">3 Stars — Good</option>
          <option value="2">2 Stars — Fair</option>
          <option value="1">1 Star — Poor</option>
        </select>
        <textarea placeholder="Write your review..." class="box" name="review" rows="5" required></textarea>
        <button type="submit" class="btn">Submit Review</button>
      </form>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
