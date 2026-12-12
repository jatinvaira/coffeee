<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Sign In — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css?v=20261213" />
  <script>
    function fillDemoCredentials(email, password) {
      const emailField = document.getElementById('Email');
      const passField = document.getElementById('Password');
      if (emailField && passField) {
        emailField.value = email;
        passField.value = password;
        emailField.focus();
      }
    }
  </script>
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Account Access</span>
      <h1 class="section-title">Welcome Back</h1>
    </div>

    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="auth-wrapper">
      <div class="auth-card">
        <h2>Sign In to Coffeee</h2>
        <p class="auth-sub">Order coffee, manage reservations, or explore the admin dashboard.</p>

        <form name="reg" method="post" action="${pageContext.request.contextPath}/login">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <label class="form-label" for="Email">Email Address</label>
          <input type="email" placeholder="you@example.com" id="Email" name="Email" class="box"
                 value="<c:out value='${emailValue}' />" required />

          <label class="form-label" for="Password">Password</label>
          <input type="password" placeholder="Enter your password" id="Password" name="Password" class="box" required />

          <button type="submit" class="btn btn-primary btn-block" style="margin-top: 0.6rem;">Sign In</button>
        </form>

        <div class="auth-footer-links">
          <a href="${pageContext.request.contextPath}/forgot-password">Forgot password?</a>
          <a href="${pageContext.request.contextPath}/register">Create an account</a>
        </div>
      </div>

      <div class="demo-credentials-box">
        <h3>Demo Credentials (Pre-Seeded)</h3>
        <div class="demo-cred-grid">
          <div class="demo-cred-item">
            <strong>Customer Demo</strong><br />
            <code>customer@coffeee.com</code><br />
            <code>Coffee@123</code><br />
            <button type="button" class="btn btn-outline btn-sm btn-block" style="margin-top: 0.9rem;"
                    onclick="fillDemoCredentials('customer@coffeee.com', 'Coffee@123')">
              Fill Customer
            </button>
          </div>
          <div class="demo-cred-item">
            <strong>Admin Demo</strong><br />
            <code>admin@coffeee.com</code><br />
            <code>Admin@123</code><br />
            <button type="button" class="btn btn-outline btn-sm btn-block" style="margin-top: 0.9rem;"
                    onclick="fillDemoCredentials('admin@coffeee.com', 'Admin@123')">
              Fill Admin
            </button>
          </div>
        </div>
        <p style="font-size: 1.25rem; color: var(--text-muted); text-align: center; margin-top: 1.2rem;">
          Checkout promo codes: <code>COFFEE10</code> (10% off ₹150+) &bull; <code>WELCOME20</code> (20% off ₹300+)
        </p>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
