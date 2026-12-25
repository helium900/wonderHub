<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Group itinerary"/>
<c:set var="pageKey" value="my-trips"/>
<%@ include file="fragments/header.jspf" %>
<%@ include file="fragments/group-nav.jspf" %>
<form:errors path="activityForm.*" cssClass="alert alert-danger d-block" element="div"/>
<div class="row g-4">
<div class="col-lg-8">
<h2 class="h4 mb-3">Your itinerary</h2>
<c:choose>
<c:when test="${empty activities}">
<div class="empty-state">
<h3>Room for adventure</h3>
<p>Add your first activity to start planning the days ahead.</p>
</div>
</c:when>
<c:otherwise>
<c:forEach items="${activities}" var="activity">
<article class="card mb-3">
<div class="card-body p-4">
<p class="eyebrow">
<c:out value="${activity.date}"/> · <c:out value="${activity.startTime}"/>–<c:out value="${activity.endTime}"/>
</p>
<h3 class="h5">
<c:out value="${activity.activity}"/>
</h3>
<p class="preserve-lines">
<c:out value="${activity.description}"/>
</p>
<div class="d-flex justify-content-between align-items-center">
<span>Estimated cost: <strong>₹<fmt:formatNumber value="${activity.estimatedCost}" minFractionDigits="2" maxFractionDigits="2"/>
</strong>
</span>
<c:if test="${isOwner and trip.active}">
<form action="${ctx}/trips/${trip.id}/itinerary/${activity.id}/remove" method="post">
<%@ include file="fragments/csrf.jspf" %>
<button class="btn btn-sm btn-outline-danger" type="submit">Remove</button>
</form>
</c:if>
</div>
</div>
</article>
</c:forEach>
</c:otherwise>
</c:choose>
</div>
<div class="col-lg-4">
<c:if test="${trip.active}">
<section class="card">
<div class="card-body p-4">
<h2 class="h4">Add an activity</h2>
<p class="small text-secondary">Activities must fit within your trip dates and must not overlap.</p>
<form:form modelAttribute="activityForm" action="${ctx}/trips/${trip.id}/itinerary" method="post">
<div class="mb-3">
<form:label path="activity" cssClass="form-label">Activity</form:label>
<form:input path="activity" cssClass="form-control" maxlength="120" required="required"/>
</div>
<div class="mb-3">
<form:label path="description" cssClass="form-label">Description</form:label>
<form:textarea path="description" cssClass="form-control" rows="2" maxlength="1000"/>
</div>
<div class="mb-3">
<form:label path="date" cssClass="form-label">Date</form:label>
<form:input path="date" type="date" min="${trip.startDate}" max="${trip.endDate}" cssClass="form-control" required="required"/>
</div>
<div class="row g-2 mb-3">
<div class="col-6">
<form:label path="startTime" cssClass="form-label">Start time</form:label>
<form:input path="startTime" type="time" cssClass="form-control" required="required"/>
</div>
<div class="col-6">
<form:label path="endTime" cssClass="form-label">End time</form:label>
<form:input path="endTime" type="time" cssClass="form-control" required="required"/>
</div>
</div>
<div class="mb-3">
<form:label path="estimatedCost" cssClass="form-label">Estimated group cost (₹)</form:label>
<form:input path="estimatedCost" type="number" min="0" max="9999999999.99" step="0.01" cssClass="form-control" required="required"/>
</div>
<button class="btn btn-primary w-100" type="submit">Add activity</button>
</form:form>
</div>
</section>
</c:if>
<p class="small text-secondary mt-3">Activity estimates are a planning reference. Add entries on the Expenses page when you want them included in group shares.</p>
</div>
</div>
<%@ include file="fragments/footer.jspf" %>
