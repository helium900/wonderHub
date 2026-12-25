<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Join requests"/>
<c:set var="pageKey" value="join-requests"/>
<%@ include file="fragments/header.jspf" %>
<div class="page-heading">
<div>
<h1>Join requests</h1>
<p class="text-secondary">Review requests for your trips and track requests you’ve sent.</p>
</div>
</div>
<c:choose>
<c:when test="${empty joinRequests}">
<div class="empty-state">
<h2>No requests yet</h2>
<p>Find a trip and send a request to join.</p>
<a class="btn btn-primary" href="${ctx}/trips">Discover trips</a>
</div>
</c:when>
<c:otherwise>
<div class="card">
<div class="table-responsive">
<table class="table align-middle mb-0">
<thead>
<tr>
<th scope="col">Trip</th>
<th scope="col">From / to</th>
<th scope="col">Status</th>
<th scope="col">Response</th>
</tr>
</thead>
<tbody>
<c:forEach items="${joinRequests}" var="requestItem">
<tr>
<td>
<a href="${ctx}/trips/${requestItem.trip.id}">
<c:out value="${requestItem.trip.destination}"/>
</a>
</td>
<td>
<c:out value="${requestItem.sender.name}"/>
<span class="text-secondary d-block small">to <c:out value="${requestItem.receiver.name}"/>
</span>
</td>
<td>
<span class="badge ${requestItem.status == 'ACCEPTED' ? 'text-bg-success' : (requestItem.status == 'REJECTED' ? 'text-bg-secondary' : 'text-bg-warning')}">
<c:out value="${requestItem.status}"/>
</span>
</td>
<td>
<c:choose>
<c:when test="${requestItem.status == 'PENDING' and requestItem.receiver.id == currentUser.id and requestItem.trip.active}">
<form action="${ctx}/trips/${requestItem.trip.id}/requests/${requestItem.id}/respond" method="post" class="d-flex gap-2">
<%@ include file="fragments/csrf.jspf" %>
<button class="btn btn-primary btn-sm" name="accept" value="true" type="submit">Accept</button>
<button class="btn btn-outline-secondary btn-sm" name="accept" value="false" type="submit">Reject</button>
</form>
</c:when>
<c:otherwise>
<span class="small text-secondary">${requestItem.status != 'PENDING' ? 'Resolved' : (requestItem.trip.active ? 'Awaiting reply' : 'Trip closed')}</span>
</c:otherwise>
</c:choose>
</td>
</tr>
</c:forEach>
</tbody>
</table>
</div>
</div>
</c:otherwise>
</c:choose>
<%@ include file="fragments/footer.jspf" %>
