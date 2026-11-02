<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Access Denied — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <section class="page-section">
    <h1 class="heading">403 <span>access denied</span></h1>
    <div class="panel-container">
      <div class="card-panel empty-state">
        <p>You do not have permission to perform that action or your security token expired.</p>
        <a href="${pageContext.request.contextPath}/home" class="btn">Return Home</a>
      </div>
    </div>
  </section>
</body>
</html>
