<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Sign Up — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/register.css" />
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

  <section class="book page-section">
    <h1 class="heading">join us <span>create account</span></h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />
    <div id="client-error" class="alert alert-error" style="display: none;"></div>

    <div class="form">
      <form onsubmit="return validateRegisterForm()" name="reg" action="${pageContext.request.contextPath}/register" method="post">
        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
        <div class="signup-t">SignUp</div>
        <br />
        <input type="text" placeholder="Full Name" id="Name" name="Name" class="box"
               value="<c:out value='${nameValue}' />" required />
        <input type="email" placeholder="Email" id="Email" name="Email" class="box"
               value="<c:out value='${emailValue}' />" required />
        <input type="text" placeholder="10-digit Phone" id="Phone" name="Phone" class="box"
               value="<c:out value='${phoneValue}' />" pattern="\d{10}" required />
        <input type="password" placeholder="Password (min 6 chars)" id="Password" name="Password" class="box" minlength="6" required />
        <input type="password" placeholder="Confirm Password" id="CPass" name="CPass" class="box" minlength="6" required />
        <div class="tac">
          <input type="checkbox" class="tac1" id="Check" name="Check" required />
          <label for="Check">I agree to the terms and conditions</label>
        </div>
        <button type="submit" class="btn">SignUp</button>
      </form>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
