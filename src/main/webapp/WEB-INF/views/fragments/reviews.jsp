<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<section class="review" id="review">
  <div class="section-header">
    <span class="section-eyebrow">Testimonials</span>
    <h2 class="section-title">What Our Guests Say</h2>
    <p class="section-subtitle">Real feedback from coffee lovers across our Bangalore cafés.</p>
  </div>

  <div class="swiper review-slider">
    <div class="swiper-wrapper">
      <c:forEach var="rev" items="${reviews}">
        <div class="swiper-slide box">
          <i class="fas fa-quote-left"></i>
          <i class="fas fa-quote-right"></i>
          <div class="reviewer-avatar" aria-hidden="true">
            <c:out value="${fn:toUpperCase(fn:substring(rev.name, 0, 1))}" />
          </div>
          <div class="stars">
            <c:forEach begin="1" end="${rev.star}">
              <i class="fas fa-star"></i>
            </c:forEach>
          </div>
          <p><c:out value="${rev.reviewText}" /></p>
          <h3><c:out value="${rev.name}" /></h3>
          <span>Verified Guest</span>
        </div>
      </c:forEach>
    </div>
    <div class="swiper-pagination"></div>
  </div>
</section>
