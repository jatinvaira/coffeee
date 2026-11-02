<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Login — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header.jsp" />

  <section class="book page-section">
    <h1 class="heading">sign in <span>welcome back</span></h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="form">
      <form name="reg" method="post" action="${pageContext.request.contextPath}/login">
        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
        <div class="signup-t">Login</div>
        <br />
        <input type="email" placeholder="Email" id="Email" name="Email" class="box"
               value="<c:out value='${emailValue}' />" required />
        <input type="password" placeholder="Password" id="Password" name="Password" class="box" required />
        <button type="submit" class="btn">Sign In</button>
        <p style="font-size: 1.4rem; margin-top: 1.5rem;">
          <a href="${pageContext.request.contextPath}/forgot-password" style="text-decoration: underline; color: var(--main-color);">Forgot password?</a>
          &nbsp;&bull;&nbsp;
          <a href="${pageContext.request.contextPath}/register" style="text-decoration: underline; color: var(--main-color);">Create an account</a>
        </p>
      </form>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
