<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Something Went Wrong — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Error 500</span>
      <h1 class="section-title">Server Error</h1>
    </div>
    <div class="panel-container">
      <div class="card-panel empty-state">
        <p>Something unexpected happened while processing your request. Please try again.</p>
        <a href="${pageContext.request.contextPath}/home" class="btn">Return Home</a>
      </div>
    </div>
  </section>
</body>
</html>
