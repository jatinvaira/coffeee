<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>My Profile — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Account Settings</span>
      <h1 class="section-title">My Profile</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="card-panel">
        <h2>Personal Information</h2>
        <form action="${pageContext.request.contextPath}/profile" method="post" class="styled-form">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <input type="hidden" name="action" value="updateProfile" />
          <label class="form-label">Email</label>
          <input type="email" class="box" value="<c:out value='${sessionScope.currentUser.email}' />" disabled />
          <label class="form-label" for="name">Full Name</label>
          <input type="text" id="name" name="name" class="box" value="<c:out value='${sessionScope.currentUser.name}' />" minlength="2" required />
          <label class="form-label" for="phone">Phone (10 digits)</label>
          <input type="text" id="phone" name="phone" class="box" value="<c:out value='${sessionScope.currentUser.phone}' />" pattern="\d{10}" required />
          <button type="submit" class="btn">Save Profile</button>
        </form>
      </div>

      <div class="card-panel">
        <h2>Change Password</h2>
        <form action="${pageContext.request.contextPath}/profile" method="post" class="styled-form">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <input type="hidden" name="action" value="changePassword" />
          <label class="form-label" for="currentPassword">Current Password</label>
          <input type="password" id="currentPassword" name="currentPassword" class="box" required />
          <label class="form-label" for="newPassword">New Password (min 6 chars)</label>
          <input type="password" id="newPassword" name="newPassword" class="box" minlength="6" required />
          <label class="form-label" for="confirmPassword">Confirm New Password</label>
          <input type="password" id="confirmPassword" name="confirmPassword" class="box" minlength="6" required />
          <button type="submit" class="btn">Update Password</button>
        </form>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
