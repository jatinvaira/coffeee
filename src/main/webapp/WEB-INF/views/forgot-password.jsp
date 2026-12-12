<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Forgot Password — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css?v=20261213" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Account Recovery</span>
      <h1 class="section-title">Reset Password</h1>
    </div>

    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <c:if test="${not empty demoResetLink}">
      <div class="alert alert-info">
        Demo reset link (local mode):
        <a href="<c:out value='${demoResetLink}' />" style="text-decoration: underline; font-weight: 600;">Click here to reset password</a>
      </div>
    </c:if>

    <div class="auth-wrapper">
      <div class="auth-card">
        <h2>Forgot Your Password?</h2>
        <p class="auth-sub">Enter your registered email to generate a 30-minute reset link.</p>

        <form method="post" action="${pageContext.request.contextPath}/forgot-password">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <label class="form-label" for="Email">Registered Email</label>
          <input type="email" placeholder="you@example.com" id="Email" name="Email" class="box" required />
          <button type="submit" class="btn btn-primary btn-block">Generate Reset Link</button>
        </form>

        <div class="auth-footer-links" style="justify-content: center;">
          <a href="${pageContext.request.contextPath}/login">Back to Sign In</a>
        </div>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
