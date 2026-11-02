<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Forgot Password — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header.jsp" />

  <section class="book page-section">
    <h1 class="heading">recovery <span>reset password</span></h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <c:if test="${not empty demoResetLink}">
      <div class="alert alert-info">
        Demo reset link (local mode):
        <a href="<c:out value='${demoResetLink}' />" style="text-decoration: underline; font-weight: 600;">Click here to reset password</a>
      </div>
    </c:if>

    <div class="form">
      <form method="post" action="${pageContext.request.contextPath}/forgot-password">
        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
        <div class="signup-t">Forgot Password</div>
        <br />
        <input type="email" placeholder="Registered Email" name="Email" class="box" required />
        <button type="submit" class="btn">Generate Link</button>
        <p style="font-size: 1.4rem; margin-top: 1.5rem;">
          <a href="${pageContext.request.contextPath}/login" style="text-decoration: underline; color: var(--main-color);">Back to Login</a>
        </p>
      </form>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
