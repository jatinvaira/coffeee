<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<section class="menu" id="menu">
  <div class="section-header">
    <span class="section-eyebrow">Our Menu</span>
    <h2 class="section-title">Freshly Brewed Favorites</h2>
    <p class="section-subtitle">Filter by roast style or search for your favorite espresso, latte, or iced brew.</p>
  </div>

  <div class="menu-controls">
    <div class="menu-search">
      <input
        type="search"
        id="menu-search-input"
        placeholder="Search coffee, latte, mocha..."
        value="<c:out value='${searchQuery}' />"
        oninput="applyMenuFilters()"
      />
      <input type="hidden" id="menu-category-input" value="<c:out value='${empty selectedCategory ? "All" : selectedCategory}' />" />
    </div>
    <div class="menu-categories">
      <button type="button" class="filter-pill ${empty selectedCategory or selectedCategory == 'All' ? 'active' : ''}" data-category="All" onclick="filterMenuClient('All')">All</button>
      <c:forEach var="cat" items="${categories}">
        <button type="button" class="filter-pill ${selectedCategory == cat ? 'active' : ''}" data-category="<c:out value='${cat}' />" onclick="filterMenuClient(this.dataset.category)">
          <c:out value="${cat}" />
        </button>
      </c:forEach>
    </div>
  </div>

  <div class="box-container">
    <c:choose>
      <c:when test="${empty products}">
        <p class="empty-state">No products match your search right now.</p>
      </c:when>
      <c:otherwise>
        <c:forEach var="product" items="${products}">
          <c:set var="resolvedImg" value="${fn:startsWith(product.imageUrl, 'http') ? product.imageUrl : pageContext.request.contextPath.concat('/').concat(product.imageUrl)}" />
          <div class="box menu-product-card"
               data-name="<c:out value='${product.productName}' />"
               data-desc="<c:out value='${product.description}' />"
               data-category="<c:out value='${product.category}' />">
            <div class="menu-card-top">
              <img class="menu-card-img" src="<c:out value='${resolvedImg}' />" alt="<c:out value='${product.productName}' />" loading="lazy" />
              <div class="menu-card-body">
                <span class="category-tag"><c:out value="${product.category}" /></span>
                <c:if test="${not product.available}">
                  <span class="status-pill status-Cancelled" style="margin-left: 0.4rem;">Out of Stock</span>
                </c:if>
                <h3><c:out value="${product.productName}" /></h3>
                <p><c:out value="${product.description}" /></p>
              </div>
            </div>

            <div class="menu-card-footer">
              <span class="menu-price">₹<fmt:formatNumber value="${product.price}" minFractionDigits="2" maxFractionDigits="2" /></span>
              <c:choose>
                <c:when test="${not product.available}">
                  <span class="btn btn-outline btn-sm" style="opacity: 0.55; cursor: not-allowed;">Unavailable</span>
                </c:when>
                <c:when test="${not empty sessionScope.currentUser and not sessionScope.currentUser.admin}">
                  <form action="${pageContext.request.contextPath}/cart" method="post"
                        data-login-url="${pageContext.request.contextPath}/login"
                        onsubmit="return addToCartAjax(event, this)">
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                    <input type="hidden" name="action" value="add" />
                    <input type="hidden" name="productId" value="${product.productId}" />
                    <input type="hidden" name="quantity" value="1" />
                    <button type="submit" class="btn btn-primary btn-sm">Add to Cart</button>
                  </form>
                </c:when>
                <c:when test="${empty sessionScope.currentUser}">
                  <a href="${pageContext.request.contextPath}/login" class="btn btn-outline btn-sm">Sign in to Order</a>
                </c:when>
              </c:choose>
            </div>
          </div>
        </c:forEach>
      </c:otherwise>
    </c:choose>
  </div>
</section>
