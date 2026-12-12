<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Coffeee — Specialty Coffee Shop &amp; Java MVC Demo</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header.jsp" />

  <section class="home" id="home">
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />
    <div class="row">
      <div class="content">
        <span class="section-eyebrow">Bangalore Roastery &bull; Java 17 MVC Demo</span>
        <h1>Caffeinated with Coffeee</h1>
        <p class="hero-subtitle">
          Single-origin roasts, handcrafted espresso drinks, and cozy café seating &mdash;
          powered by a full-stack Java 17 Servlets, JSP, MySQL, and Docker platform.
        </p>
        <div class="hero-actions">
          <a href="#menu" class="btn btn-primary">Explore Menu</a>
          <a href="${pageContext.request.contextPath}/login" class="btn btn-outline">Try Demo Login</a>
          <a href="#project" class="btn btn-outline">About the Project</a>
        </div>
      </div>
      <div class="hero-visual">
        <div class="hero-cup-stage">
          <img src="${pageContext.request.contextPath}/image/home-img-1.png" class="main-home-image" alt="Signature coffee cup" />
        </div>
        <div class="image-slider">
          <img src="${pageContext.request.contextPath}/image/home-img-1.png" alt="Espresso Blend" />
          <img src="${pageContext.request.contextPath}/image/home-img-2.png" alt="Caramel Latte" />
          <img src="${pageContext.request.contextPath}/image/home-img-3.png" alt="Classic Cappuccino" />
        </div>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/menu.jsp" />

  <section class="about" id="about">
    <div class="section-header">
      <span class="section-eyebrow">Our Craft</span>
      <h2 class="section-title">Why Choose Coffeee</h2>
      <p class="section-subtitle">Ethically sourced Indian Arabica, small-batch roasted and brewed fresh to order.</p>
    </div>
    <div class="row">
      <div class="image">
        <img src="${pageContext.request.contextPath}/image/about-img.png" alt="Coffee beans and brewing" />
      </div>
      <div class="content">
        <h3 class="title">Craft coffee, from farm to cup</h3>
        <p>
          Every cup starts with single-origin Chikmagalur &amp; Coorg Arabica beans, roasted in small batches
          for balanced caramel, cocoa, and bright citrus notes. Order online with free delivery over ₹250
          or book a corner table at any of our three Bangalore cafés.
        </p>
        <div class="hero-actions">
          <a href="${pageContext.request.contextPath}/about" class="btn btn-primary">Our Story &amp; Branches</a>
          <a href="https://folio.vaira.cc" target="_blank" rel="noopener noreferrer" class="btn btn-outline">
            Developer: folio.vaira.cc <i class="fas fa-external-link-alt"></i>
          </a>
        </div>
        <div class="icons-container">
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/about-icon-1.png" alt="Quality coffee" />
            <h3>Single-Origin Beans</h3>
          </div>
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/about-icon-2.png" alt="Our branches" />
            <h3>3 Bangalore Cafés</h3>
          </div>
          <div class="icons">
            <img src="${pageContext.request.contextPath}/image/about-icon-3.png" alt="Free delivery" />
            <h3>Free Delivery ₹250+</h3>
          </div>
        </div>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/project-overview.jsp" />
  <jsp:include page="/WEB-INF/views/fragments/reviews.jsp" />
  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
