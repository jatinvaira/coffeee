<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Something Went Wrong — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <section class="page-section">
    <h1 class="heading">500 <span>server error</span></h1>
    <div class="panel-container">
      <div class="card-panel empty-state">
        <p>Something unexpected happened while processing your request. Please try again.</p>
        <a href="${pageContext.request.contextPath}/home" class="btn">Return Home</a>
      </div>
    </div>
  </section>
</body>
</html>
