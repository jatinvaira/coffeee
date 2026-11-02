<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Page Not Found — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <section class="page-section">
    <h1 class="heading">404 <span>page not found</span></h1>
    <div class="panel-container">
      <div class="card-panel empty-state">
        <p>The page you are looking for could not be found.</p>
        <a href="${pageContext.request.contextPath}/home" class="btn">Return Home</a>
      </div>
    </div>
  </section>
</body>
</html>
