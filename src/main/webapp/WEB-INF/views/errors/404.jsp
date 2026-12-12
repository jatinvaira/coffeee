<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Page Not Found — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Error 404</span>
      <h1 class="section-title">Page Not Found</h1>
    </div>
    <div class="panel-container">
      <div class="card-panel empty-state">
        <p>The page you are looking for could not be found.</p>
        <a href="${pageContext.request.contextPath}/home" class="btn">Return Home</a>
      </div>
    </div>
  </section>
</body>
</html>
