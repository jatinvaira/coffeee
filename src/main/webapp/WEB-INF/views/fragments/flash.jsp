<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${not empty flashSuccess}">
  <div class="alert alert-success"><c:out value="${flashSuccess}" /></div>
</c:if>
<c:if test="${not empty flashError}">
  <div class="alert alert-error"><c:out value="${flashError}" /></div>
</c:if>
<c:if test="${not empty errorMessage}">
  <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
</c:if>
<c:if test="${not empty infoMessage}">
  <div class="alert alert-info"><c:out value="${infoMessage}" /></div>
</c:if>
