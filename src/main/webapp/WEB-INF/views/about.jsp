<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>About Us — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <c:choose>
    <c:when test="${not empty sessionScope.currentUser}">
      <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />
    </c:when>
    <c:otherwise>
      <jsp:include page="/WEB-INF/views/fragments/header.jsp" />
    </c:otherwise>
  </c:choose>

  <section class="home" id="home">
    <div class="row">
      <div class="content">
        <h3 class="about-heading">Who We Are</h3>
      </div>
      <div class="image">
        <img src="${pageContext.request.contextPath}/image/home-img-1.png" class="main-home-image" alt="Coffeee cup" />
      </div>
    </div>
    <div class="image-slider">
      <img src="${pageContext.request.contextPath}/image/home-img-1.png" alt="Cup 1" />
      <img src="${pageContext.request.contextPath}/image/home-img-2.png" alt="Cup 2" />
      <img src="${pageContext.request.contextPath}/image/home-img-3.png" alt="Cup 3" />
    </div>
  </section>

  <section class="about" id="about">
    <h1 class="heading">Who we Are<span>Origin of Coffeee</span></h1>
    <div class="row">
      <div class="image">
        <img src="${pageContext.request.contextPath}/image/about-img.png" alt="Our cafe" />
      </div>
      <div class="content">
        <h3 class="title">About Us</h3>
        <p>
          Welcome to the heart and soul of coffee aficionados in Bangalore.
          Our journey began in the bustling streets of this vibrant city, where
          the love for exceptional coffee ignited our passion.
        </p>

        <h3 class="title">Origin</h3>
        <p>
          Nestled amidst the energetic vibes of Bangalore, our coffee shop was
          born out of a desire to create a haven for coffee enthusiasts—serving
          the finest coffee brewed to perfection in a cozy, inviting space.
        </p>

        <h3 class="title">Our Branches</h3>
        <div class="icons-container">
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/store-1.png" alt="Koramangala branch" />
            <h3>Koramangala</h3>
          </div>
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/store-3.png" alt="Indiranagar branch" />
            <h3>Indiranagar</h3>
          </div>
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/store-2.png" alt="MG Road branch" />
            <h3>MG Road</h3>
          </div>
        </div>
      </div>
    </div>
  </section>

  <section class="map" id="map">
    <h1 class="heading">FIND US<span>MAP</span></h1>
    <iframe
      src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d7775.865018435065!2d77.59187629357913!3d12.976168499999996!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x3bae167b826ffedd%3A0x8aefb6358f083984!2sHard%20Rock%20Cafe!5e0!3m2!1sen!2sin!4v1692010722052!5m2!1sen!2sin"
      width="100%" height="450" style="border: 0" allowfullscreen="" loading="lazy"
      referrerpolicy="no-referrer-when-downgrade"></iframe>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
