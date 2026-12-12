<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Reset Password — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css?v=20261213" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Security</span>
      <h1 class="section-title">Choose a New Password</h1>
    </div>

    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="auth-wrapper">
      <div class="auth-card">
        <h2>New Password</h2>
        <p class="auth-sub">Choose a strong password with at least 6 characters.</p>

        <form method="post" action="${pageContext.request.contextPath}/reset-password">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <input type="hidden" name="token" value="<c:out value='${token}' />" />
          <label class="form-label" for="newPassword">New Password</label>
          <input type="password" placeholder="Min 6 characters" id="newPassword" name="newPassword" class="box" minlength="6" required />
          <label class="form-label" for="confirmPassword">Confirm New Password</label>
          <input type="password" placeholder="Repeat new password" id="confirmPassword" name="confirmPassword" class="box" minlength="6" required />
          <button type="submit" class="btn btn-primary btn-block">Reset Password</button>
        </form>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
