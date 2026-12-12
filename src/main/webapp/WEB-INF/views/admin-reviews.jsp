<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Moderate Reviews — Coffeee Admin</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_admin.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Admin Portal</span>
      <h1 class="section-title">Review Moderation</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="card-panel">
        <c:choose>
          <c:when test="${empty reviews}">
            <p class="empty-state">No reviews submitted yet.</p>
          </c:when>
          <c:otherwise>
            <table class="data-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Author</th>
                  <th>Rating</th>
                  <th>Review</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="rev" items="${reviews}">
                  <tr>
                    <td><c:out value="${rev.id}" /></td>
                    <td><strong><c:out value="${rev.name}" /></strong><br /><small><c:out value="${rev.email}" /></small></td>
                    <td><c:out value="${rev.star}" /> / 5</td>
                    <td><c:out value="${rev.reviewText}" /></td>
                    <td>
                      <form action="${pageContext.request.contextPath}/admin/reviews" method="post" onsubmit="return confirm('Delete this review?')">
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                        <input type="hidden" name="reviewId" value="${rev.id}" />
                        <button type="submit" class="btn btn-sm btn-danger">Delete</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
