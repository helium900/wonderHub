<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Trip overview"/>
<c:set var="pageKey" value="my-trips"/>
<%@ include file="fragments/header.jspf" %>
<div class="page-heading">
<div>
<h1>
<c:out value="${trip.destination}"/>
</h1>
<p class="text-secondary">Organised by <c:out value="${trip.creator.name}"/> · <c:out value="${trip.displayStatus}"/>
</p>
</div>
<a class="btn btn-outline-secondary" href="${ctx}/trips">Browse trips</a>
</div>
<c:if test="${trip.status == 'CANCELLED'}">
<div class="alert alert-secondary">This trip is cancelled. Its plans remain available to confirmed members for reference.</div>
</c:if>
<c:if test="${trip.displayStatus == 'EXPIRED'}">
<div class="alert alert-secondary">This trip has ended. Confirmed members can view its itinerary and expenses.</div>
</c:if>
<div class="row g-4">
<div class="col-lg-8">
<section class="card mb-4">
<div class="card-body p-4">
<h2 class="h4">About this trip</h2>
<p class="preserve-lines">
<c:out value="${trip.description}"/>
</p>
<div class="tags">
<span class="tag">
<c:out value="${trip.travelStyle}"/>
</span>
<c:forEach items="${trip.interests}" var="interest">
<span class="tag">
<c:out value="${interest}"/>
</span>
</c:forEach>
</div>
<div class="detail-facts">
<div>
<span>Travel dates</span>
<strong>
<c:out value="${trip.startDate}"/> to <c:out value="${trip.endDate}"/>
</strong>
</div>
<div>
<span>Budget per person</span>
<strong>₹<fmt:formatNumber value="${trip.budget}" minFractionDigits="2" maxFractionDigits="2"/>
</strong>
</div>
<div>
<span>Group size</span>
<strong>
<c:out value="${fn:length(members)}"/> / <c:out value="${trip.maxMembers}"/> travellers</strong>
</div>
</div>
</div>
</section>
<section class="card">
<div class="card-body p-4">
<h2 class="h4">Members</h2>
<div class="member-list">
<c:forEach items="${members}" var="member">
<div class="member-row">
<div>
<strong>
<c:out value="${member.user.name}"/>
</strong>
<span class="small text-secondary d-block">${member.role == 'ORGANIZER' ? 'Trip organiser' : 'Confirmed traveller'}</span>
<c:if test="${isMember and member.user.id != currentUser.id and sharedContacts.contains(member.user.id)}">
<c:choose>
<c:when test="${revealedUserId == member.user.id}">
<span class="d-block" role="status"><c:out value="${revealedPhone}"/></span>
</c:when>
<c:otherwise>
<form action="${ctx}/trips/${trip.id}/members/${member.user.id}/contact" method="post" class="mt-2">
<%@ include file="fragments/csrf.jspf" %>
<button class="btn btn-sm btn-outline-primary" type="submit">Reveal contact</button>
</form>
</c:otherwise>
</c:choose>
</c:if>
</div>
</div>
</c:forEach>
</div>
</div>
</section>
</div>
<div class="col-lg-4">
<aside class="card">
<div class="card-body p-4">
<c:choose>
<c:when test="${isMember}">
<h2 class="h4">Trip plan</h2>
<div class="d-grid gap-2">
<a class="btn btn-primary" href="${ctx}/trips/${trip.id}/itinerary">Plan the itinerary</a>
<a class="btn btn-outline-primary" href="${ctx}/trips/${trip.id}/expenses">Manage expenses</a>
</div>
</c:when>
<c:otherwise>
<h2 class="h4">Join trip</h2>
<p class="text-secondary">Send a request to the organiser. Track the response in Join requests.</p>
<c:choose>
<c:when test="${trip.active and fn:length(members) < trip.maxMembers}">
<form action="${ctx}/trips/${trip.id}/join" method="post">
<%@ include file="fragments/csrf.jspf" %>
<button class="btn btn-primary w-100" type="submit">Request to join</button>
</form>
</c:when>
<c:otherwise>
<p class="badge text-bg-secondary">This trip is not accepting members</p>
</c:otherwise>
</c:choose>
<a class="d-block mt-3" href="${ctx}/join-requests">Check your request status</a>
</c:otherwise>
</c:choose>
<c:if test="${isOwner and trip.active}">
<hr>
<a class="btn btn-outline-secondary w-100" href="${ctx}/trips/${trip.id}/edit">Edit trip details</a>
<details class="mt-3">
<summary class="text-danger">Cancel this trip</summary>
<p class="small mt-2">This closes pending requests. This cannot be undone.</p>
<form action="${ctx}/trips/${trip.id}/cancel" method="post">
<%@ include file="fragments/csrf.jspf" %>
<button class="btn btn-outline-danger w-100" type="submit">Confirm cancellation</button>
</form>
</details>
</c:if>
<c:if test="${isMember and not isOwner}">
<hr>
<details>
<summary>Leave this group</summary>
<p class="small mt-2">You’ll lose access to the group plans and shared contacts. Your recorded expenses remain in the trip history.</p>
<form action="${ctx}/trips/${trip.id}/leave" method="post">
<%@ include file="fragments/csrf.jspf" %>
<button class="btn btn-outline-danger w-100" type="submit">Confirm leaving</button>
</form>
</details>
</c:if>
</div>
</aside>
</div>
</div>
<%@ include file="fragments/footer.jspf" %>
