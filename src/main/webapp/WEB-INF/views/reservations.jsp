<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Reserve a Table — Coffeee</title>
  <jsp:include page="/WEB-INF/views/fragments/head.jsp" />
</head>
<body>
  <jsp:include page="/WEB-INF/views/fragments/header_customer.jsp" />

  <section class="page-section">
    <div class="section-header" style="margin-bottom: 2.6rem;">
      <span class="section-eyebrow">Café Seating</span>
      <h1 class="section-title">Reserve a Table</h1>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp" />

    <div class="panel-container">
      <div class="card-panel">
        <h2>Book Your Table</h2>
        <form action="${pageContext.request.contextPath}/reservations" method="post" class="styled-form">
        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
        <input type="hidden" name="action" value="create" />
        <input type="text" placeholder="Name" name="Name" class="box" value="<c:out value='${sessionScope.currentUser.name}' />" required />
        <input type="email" placeholder="Email" name="Email" class="box" value="<c:out value='${sessionScope.currentUser.email}' />" required />
        <input type="text" placeholder="10-digit Phone" name="Phone" class="box" pattern="\d{10}" value="<c:out value='${sessionScope.currentUser.phone}' />" required />

        <label class="form-label" for="Date">Date</label>
        <input type="date" id="Date" name="Date" class="box" min="<c:out value='${todayDate}' />" required />

        <div class="time">
          <div>
            <label class="form-label" for="ATime">Arrival Time</label>
            <input type="time" id="ATime" name="ATime" class="box" required />
          </div>
          <div>
            <label class="form-label" for="DTime">Departure Time</label>
            <input type="time" id="DTime" name="DTime" class="box" required />
          </div>
        </div>

        <label class="form-label" for="Guests">Number of Guests (1–20)</label>
        <input type="number" id="Guests" name="Guests" class="box" min="1" max="20" value="2" required />

        <textarea name="Info" placeholder="Special requests (e.g., window seat)" class="box" rows="4"></textarea>
        <button type="submit" class="btn btn-primary">Book Table</button>
      </form>
      </div>

      <div class="card-panel">
        <h2>My Reservations</h2>
        <c:choose>
          <c:when test="${empty myReservations}">
            <p class="empty-state">No reservations yet.</p>
          </c:when>
          <c:otherwise>
            <table class="data-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Date</th>
                  <th>Time</th>
                  <th>Guests</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="res" items="${myReservations}">
                  <tr>
                    <td><c:out value="${res.id}" /></td>
                    <td><c:out value="${res.date}" /></td>
                    <td><c:out value="${res.arrivalTime}" /> – <c:out value="${res.departureTime}" /></td>
                    <td><c:out value="${res.guests}" /></td>
                    <td><span class="status-pill status-${res.status}"><c:out value="${res.status}" /></span></td>
                    <td>
                      <c:if test="${res.status == 'Pending'}">
                        <form action="${pageContext.request.contextPath}/reservations" method="post">
                          <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />" />
                          <input type="hidden" name="action" value="cancel" />
                          <input type="hidden" name="id" value="${res.id}" />
                          <button type="submit" class="btn btn-sm btn-danger">Cancel</button>
                        </form>
                      </c:if>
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
