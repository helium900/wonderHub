<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Discover trips"/>
<c:set var="pageKey" value="discover"/>
<%@ include file="fragments/header.jspf" %>
<div class="page-heading">
  <h1>Discover trips</h1>
  <a class="btn btn-primary" href="${ctx}/trips/new">Create trip</a>
</div>
<form action="${ctx}/trips" method="get" class="d-flex gap-2 mb-4">
  <label class="visually-hidden" for="destination">Destination</label>
  <input class="form-control" type="search" id="destination" name="destination" placeholder="Search by destination" value="<c:out value='${param.destination}'/>" maxlength="120">
  <button class="btn btn-primary" type="submit">Search</button>
  <c:if test="${not empty param.destination}"><a class="btn btn-outline-secondary" href="${ctx}/trips">Reset</a></c:if>
</form>
<c:if test="${empty cards}"><p class="empty-state">No trips found.</p></c:if>
<%@ include file="fragments/trip-list.jspf" %>
<%@ include file="fragments/footer.jspf" %>
