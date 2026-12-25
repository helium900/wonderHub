<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="My trips"/>
<c:set var="pageKey" value="my-trips"/>
<%@ include file="fragments/header.jspf" %>
<div class="page-heading">
  <h1>My trips</h1>
  <a class="btn btn-primary" href="${ctx}/trips/new">Create trip</a>
</div>
<c:if test="${pendingCount > 0}">
  <p><a href="${ctx}/join-requests">Review pending requests (${pendingCount})</a></p>
</c:if>
<c:if test="${empty cards}">
  <p class="empty-state">No trips yet. <a href="${ctx}/trips">Find a trip to join</a></p>
</c:if>
<%@ include file="fragments/trip-list.jspf" %>
<%@ include file="fragments/footer.jspf" %>
