<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<section class="review" id="review">
  <h1 class="heading">reviews <span>what people say</span></h1>

  <div class="swiper review-slider">
    <div class="swiper-wrapper">
      <c:forEach var="rev" items="${reviews}" varStatus="loop">
        <c:set var="avatarIndex" value="${(loop.index % 13) + 1}" />
        <div class="swiper-slide box">
          <i class="fas fa-quote-left"></i>
          <i class="fas fa-quote-right"></i>
          <img src="${pageContext.request.contextPath}/image/pic-${avatarIndex}.png" alt="<c:out value='${rev.name}' />" />
          <div class="stars">
            <c:forEach begin="1" end="${rev.star}">
              <i class="fas fa-star"></i>
            </c:forEach>
          </div>
          <p><c:out value="${rev.reviewText}" /></p>
          <h3><c:out value="${rev.name}" /></h3>
          <span>satisfied client</span>
        </div>
      </c:forEach>
    </div>
    <div class="swiper-pagination"></div>
  </div>
</section>
