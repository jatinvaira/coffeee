<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Reset Password — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header.jsp" />

  <section class="book page-section">
    <h1 class="heading">security <span>new password</span></h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="form">
      <form method="post" action="${pageContext.request.contextPath}/reset-password">
        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
        <input type="hidden" name="token" value="<c:out value='${token}' />" />
        <div class="signup-t">Choose New Password</div>
        <br />
        <input type="password" placeholder="New Password (min 6 chars)" name="newPassword" class="box" minlength="6" required />
        <input type="password" placeholder="Confirm New Password" name="confirmPassword" class="box" minlength="6" required />
        <button type="submit" class="btn">Reset Password</button>
      </form>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
