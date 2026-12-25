<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Plan a trip"/>
<c:set var="pageKey" value="my-trips"/>
<%@ include file="fragments/header.jspf" %>
<section class="narrow">
<h1>${empty editingId ? 'Create a trip' : 'Edit your trip'}</h1>
<c:choose>
<c:when test="${empty editingId}">
<c:set var="saveTripUrl" value="${ctx}/trips"/>
</c:when>
<c:otherwise>
<c:set var="saveTripUrl" value="${ctx}/trips/${editingId}/edit"/>
</c:otherwise>
</c:choose>
<form:form modelAttribute="tripForm" action="${saveTripUrl}" method="post">
<form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
<div class="mb-3">
<form:label path="destination" cssClass="form-label">Destination</form:label>
<form:input path="destination" cssClass="form-control" maxlength="120" required="required" placeholder="e.g. Manali"/>
</div>
<div class="mb-3">
<form:label path="description" cssClass="form-label">Description</form:label>
<form:textarea path="description" cssClass="form-control" rows="4" maxlength="2000" required="required"/>
</div>
<div class="row g-3">
<div class="col-md-6">
<form:label path="startDate" cssClass="form-label">Start date</form:label>
<form:input path="startDate" type="date" cssClass="form-control" required="required"/>
</div>
<div class="col-md-6">
<form:label path="endDate" cssClass="form-label">End date</form:label>
<form:input path="endDate" type="date" cssClass="form-control" required="required"/>
</div>
<div class="col-md-6">
<form:label path="budget" cssClass="form-label">Estimated budget per person (₹)</form:label>
<form:input path="budget" type="number" min="0.01" max="9999999999.99" step="0.01" cssClass="form-control" required="required"/>
</div>
<div class="col-md-6">
<form:label path="maxMembers" cssClass="form-label">Maximum travellers</form:label>
<form:input path="maxMembers" type="number" min="1" max="100" cssClass="form-control" required="required"/>
<div class="form-text">Includes you, the organiser. Up to 100 travellers.</div>
</div>
<div class="col-md-6">
<form:label path="travelStyle" cssClass="form-label">Travel style</form:label>
<form:select path="travelStyle" items="${travelStyles}" cssClass="form-select"/>
</div>
<div class="col-md-6">
<form:label path="interests" cssClass="form-label">Interests</form:label>
<form:input path="interests" cssClass="form-control" maxlength="500" placeholder="Hiking, food, photography"/>
<div class="form-text">Separate interests with commas.</div>
</div>
</div>
<div class="d-flex gap-2 mt-4">
<button class="btn btn-primary" type="submit">${empty editingId ? 'Create trip' : 'Save changes'}</button>
<a class="btn btn-outline-secondary" href="${ctx}/my-trips">Back to my trips</a>
</div>
</form:form>
</section>
<%@ include file="fragments/footer.jspf" %>
