<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Manage Reservations — Coffeee Admin</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_admin.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Admin Portal</span>
      <h1 class="section-title">Table Reservations</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="menu-categories" style="margin-bottom: 2rem; justify-content: center;">
        <c:forEach var="st" items="${['All', 'Pending', 'Confirmed', 'Cancelled']}">
          <a href="${pageContext.request.contextPath}/admin/reservations?status=${st}"
             class="filter-pill ${statusFilter == st ? 'active' : ''}"><c:out value="${st}" /></a>
        </c:forEach>
      </div>

      <div class="card-panel">
        <c:choose>
          <c:when test="${empty reservations}">
            <p class="empty-state">No table reservations found.</p>
          </c:when>
          <c:otherwise>
            <table class="data-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Customer</th>
                  <th>Date &amp; Time</th>
                  <th>Guests</th>
                  <th>Notes</th>
                  <th>Status</th>
                  <th>Update</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="res" items="${reservations}">
                  <tr>
                    <td><c:out value="${res.id}" /></td>
                    <td>
                      <strong><c:out value="${res.name}" /></strong><br />
                      <small><c:out value="${res.email}" /> &bull; <c:out value="${res.phone}" /></small>
                    </td>
                    <td>
                      <c:out value="${res.date}" /><br />
                      <small><c:out value="${res.arrivalTime}" /> – <c:out value="${res.departureTime}" /></small>
                    </td>
                    <td><c:out value="${res.guests}" /></td>
                    <td><c:out value="${res.message}" /></td>
                    <td><span class="status-pill status-${res.status}"><c:out value="${res.status}" /></span></td>
                    <td>
                      <form action="${pageContext.request.contextPath}/admin/reservations" method="post" class="inline-actions">
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                        <input type="hidden" name="id" value="${res.id}" />
                        <select name="status" class="qty-input" style="width: auto;">
                          <option value="Pending" ${res.status == 'Pending' ? 'selected' : ''}>Pending</option>
                          <option value="Confirmed" ${res.status == 'Confirmed' ? 'selected' : ''}>Confirmed</option>
                          <option value="Cancelled" ${res.status == 'Cancelled' ? 'selected' : ''}>Cancelled</option>
                        </select>
                        <button type="submit" class="btn btn-sm">Save</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>

            <c:if test="${totalPages > 1}">
              <div class="pagination">
                <c:forEach var="p" begin="1" end="${totalPages}">
                  <a href="${pageContext.request.contextPath}/admin/reservations?status=${statusFilter}&page=${p}"
                     class="btn btn-sm ${p == currentPage ? 'active' : ''}">${p}</a>
                </c:forEach>
              </div>
            </c:if>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
