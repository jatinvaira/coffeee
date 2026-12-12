<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Sign Up — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css?v=20261213" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/register.css?v=20261213" />
  <script>
    function validateRegisterForm() {
      const form = document.forms['reg'];
      const clientErr = document.getElementById('client-error');
      const showErr = (msg) => {
        clientErr.textContent = msg;
        clientErr.style.display = 'block';
        return false;
      };
      clientErr.style.display = 'none';

      if (form.Name.value.trim().length < 2) return showErr('Name must be at least 2 characters.');
      if (!/^\d{10}$/.test(form.Phone.value.trim())) return showErr('Enter a 10-digit phone number.');
      if (form.Password.value.length < 6) return showErr('Password must be at least 6 characters.');
      if (form.Password.value !== form.CPass.value) return showErr('Passwords do not match.');
      if (!document.getElementById('Check').checked) return showErr('Please agree to the terms and conditions.');
      return true;
    }
  </script>
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Join Coffeee</span>
      <h1 class="section-title">Create Your Account</h1>
    </div>

    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />
    <div id="client-error" class="alert alert-error" style="display: none;"></div>

    <div class="auth-wrapper">
      <div class="auth-card">
        <h2>Sign Up</h2>
        <p class="auth-sub">Order online, track deliveries, and book café tables in seconds.</p>

        <form onsubmit="return validateRegisterForm()" name="reg" action="${pageContext.request.contextPath}/register" method="post">
          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
          <label class="form-label" for="Name">Full Name</label>
          <input type="text" placeholder="Jatin Vaira" id="Name" name="Name" class="box"
                 value="<c:out value='${nameValue}' />" required />

          <label class="form-label" for="Email">Email Address</label>
          <input type="email" placeholder="you@example.com" id="Email" name="Email" class="box"
                 value="<c:out value='${emailValue}' />" required />

          <label class="form-label" for="Phone">Phone Number (10 digits)</label>
          <input type="text" placeholder="9876543210" id="Phone" name="Phone" class="box"
                 value="<c:out value='${phoneValue}' />" pattern="\d{10}" required />

          <label class="form-label" for="Password">Password (min 6 chars)</label>
          <input type="password" placeholder="Create password" id="Password" name="Password" class="box" minlength="6" required />

          <label class="form-label" for="CPass">Confirm Password</label>
          <input type="password" placeholder="Repeat password" id="CPass" name="CPass" class="box" minlength="6" required />

          <div class="tac">
            <input type="checkbox" class="tac1" id="Check" name="Check" required />
            <label for="Check">I agree to the terms and conditions</label>
          </div>
          <button type="submit" class="btn btn-primary btn-block">Create Account</button>
        </form>

        <div class="auth-footer-links" style="justify-content: center;">
          <span>Already registered? <a href="${pageContext.request.contextPath}/login">Sign In</a></span>
        </div>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
