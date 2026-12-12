<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Manage Users — Coffeee Admin</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_admin.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Admin Portal</span>
      <h1 class="section-title">User Accounts</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="card-panel">
        <form method="get" action="${pageContext.request.contextPath}/admin/users" class="inline-actions" style="margin-bottom: 1.5rem;">
          <input type="search" name="q" class="box" style="max-width: 30rem; margin: 0;" placeholder="Search name or email..." value="<c:out value='${searchQuery}' />" />
          <button type="submit" class="btn btn-sm">Search</button>
        </form>

        <table class="data-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Name</th>
              <th>Email</th>
              <th>Phone</th>
              <th>Role</th>
              <th>Change Role</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="u" items="${users}">
              <tr>
                <td><c:out value="${u.id}" /></td>
                <td><strong><c:out value="${u.name}" /></strong></td>
                <td><c:out value="${u.email}" /></td>
                <td><c:out value="${u.phone}" /></td>
                <td><span class="status-pill ${u.admin ? 'status-Confirmed' : 'status-Preparing'}"><c:out value="${u.role}" /></span></td>
                <td>
                  <c:choose>
                    <c:when test="${u.id == sessionScope.currentUser.id}">
                      <small>(Current session)</small>
                    </c:when>
                    <c:otherwise>
                      <form action="${pageContext.request.contextPath}/admin/users" method="post" class="inline-actions">
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                        <input type="hidden" name="userId" value="${u.id}" />
                        <select name="role" class="qty-input" style="width: auto;">
                          <option value="Customer" ${u.role == 'Customer' ? 'selected' : ''}>Customer</option>
                          <option value="Admin" ${u.role == 'Admin' ? 'selected' : ''}>Admin</option>
                        </select>
                        <button type="submit" class="btn btn-sm">Save</button>
                      </form>
                    </c:otherwise>
                  </c:choose>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>
  </section>

  <jsp:include page="/WEB-INF/views/fragments/footer.jsp" />
</body>
</html>
