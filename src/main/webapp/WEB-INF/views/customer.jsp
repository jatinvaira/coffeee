<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Coffeee — Welcome</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="home" id="home">
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />
    <div class="row">
      <div class="content">
        <h3>Welcome back, <c:out value="${sessionScope.currentUser.name}" /></h3>
        <a href="#menu" class="btn">order now</a>
        <a href="${pageContext.request.contextPath}/reservations" class="btn">reserve a table</a>
      </div>
      <div class="image">
        <img src="${pageContext.request.contextPath}/image/home-img-1.png" class="main-home-image" alt="Signature coffee cup" />
      </div>
    </div>
    <div class="image-slider">
      <img src="${pageContext.request.contextPath}/image/home-img-1.png" alt="Coffee cup 1" />
      <img src="${pageContext.request.contextPath}/image/home-img-2.png" alt="Coffee cup 2" />
      <img src="${pageContext.request.contextPath}/image/home-img-3.png" alt="Coffee cup 3" />
    </div>
  </section>

  <section class="about" id="about">
    <h1 class="heading">about us <span>why choose us</span></h1>
    <div class="row">
      <div class="image">
        <img src="${pageContext.request.contextPath}/image/about-img.png" alt="Coffee beans and brewing" />
      </div>
      <div class="content">
        <h3 class="title">what makes our coffee special!</h3>
        <p>
          Experience the journey from bean to brew. Ethical beans, handpicked,
          precision-roasted, and brewed with care, offer flavors that dance on
          your palate. Join us to celebrate exceptional coffee that awakens your
          senses, supports communities, and cherishes the environment.
        </p>
        <a href="${pageContext.request.contextPath}/about" class="btn">read more</a>
        <div class="icons-container">
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/about-icon-1.png" alt="Quality coffee" />
            <h3>quality coffee</h3>
          </div>
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/about-icon-2.png" alt="Our branches" />
            <h3>our branches</h3>
          </div>
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/about-icon-3.png" alt="Free delivery" />
            <h3>free delivery</h3>
          </div>
        </div>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/menu.jsp" />
  <jsp:include page="/WEB-INF/views/fragments/reviews.jsp" />
  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
