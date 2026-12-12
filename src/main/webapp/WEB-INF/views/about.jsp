<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>About Us &amp; Branches — Coffeee</title>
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
        <span class="section-eyebrow">Origin &amp; Team</span>
        <h1>Who We Are</h1>
        <p class="hero-subtitle">
          Born in Bangalore's vibrant coffee culture, Coffeee pairs small-batch Indian Arabica
          with a modern full-stack ordering and table reservation experience.
        </p>
        <div class="hero-actions">
          <a href="#about" class="btn btn-primary">Read Our Story</a>
          <a href="https://folio.vaira.cc" target="_blank" rel="noopener noreferrer" class="btn btn-outline">
            Portfolio: folio.vaira.cc <i class="fas fa-external-link-alt"></i>
          </a>
        </div>
      </div>
      <div class="hero-visual">
        <div class="hero-cup-stage">
          <img src="${pageContext.request.contextPath}/image/home-img-1.png" class="main-home-image" alt="Coffeee cup" />
        </div>
      </div>
    </div>
  </section>

  <section class="about" id="about">
    <div class="section-header">
      <span class="section-eyebrow">Since 2023</span>
      <h2 class="section-title">The Origin of Coffeee</h2>
      <p class="section-subtitle">Serving freshly roasted espresso and 18-hour cold brew daily from 8:00 AM to 11:00 PM.</p>
    </div>

    <div class="row">
      <div class="image">
        <img src="${pageContext.request.contextPath}/image/about-img.png" alt="Our cafe" />
      </div>
      <div class="content">
        <h3 class="title">Rooted in Bangalore</h3>
        <p>
          Coffeee started with a simple mission: bring estate-grown Chikmagalur &amp; Coorg Arabica
          to Bangalore's neighborhoods without compromise. Every espresso shot is dialed in each morning,
          and our cafés are designed for slow mornings, study sessions, and friendly catch-ups.
        </p>

        <h3 class="title">Our Bangalore Branches</h3>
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

        <div class="portfolio-callout">
          <p>
            <strong>Project Creator:</strong> Designed &amp; engineered by <strong>Jatin Vaira</strong>
            (Java 17 MVC, MySQL 8.0, Flyway, Docker).
          </p>
          <a href="https://folio.vaira.cc" target="_blank" rel="noopener noreferrer" class="btn btn-primary btn-sm">
            Visit folio.vaira.cc <i class="fas fa-external-link-alt"></i>
          </a>
        </div>
      </div>
    </div>
  </section>

  <section class="map" id="map">
    <div class="section-header">
      <span class="section-eyebrow">Visit Us</span>
      <h2 class="section-title">Find Our Flagship Café</h2>
    </div>
    <div class="container">
      <iframe
        src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d3887.985413283952!2d77.6033!3d12.9752!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x3bae167b826ffedd%3A0x8aefb6358f083984!2sMG%20Road%2C%20Bengaluru%2C%20Karnataka!5e0!3m2!1sen!2sin!4v1692010722052!5m2!1sen!2sin"
        width="100%" height="420" style="border: 0" allowfullscreen="" loading="lazy"
        referrerpolicy="no-referrer-when-downgrade"></iframe>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
