<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Traveller profile"/>
<c:set var="pageKey" value="profile"/>
<%@ include file="fragments/header.jspf" %>
<section class="narrow">
<h1>Your profile</h1>
<form:form modelAttribute="profileForm" action="${ctx}/profile" method="post">
<form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
<div class="row g-3">
<div class="col-md-6">
<form:label path="name" cssClass="form-label">Your name</form:label>
<form:input path="name" cssClass="form-control" required="required" maxlength="80"/>
</div>
<div class="col-md-6">
<form:label path="location" cssClass="form-label">Home city</form:label>
<form:input path="location" cssClass="form-control" maxlength="120" placeholder="e.g. Pune"/>
</div>
<div class="col-md-6">
<form:label path="phoneNumber" cssClass="form-label">Phone number (optional)</form:label>
<form:input path="phoneNumber" type="tel" autocomplete="tel" maxlength="16" cssClass="form-control"/>
<div class="form-text">Enter 7 to 15 digits, optionally starting with +.</div>
</div>
<div class="col-md-6 align-self-center">
<div class="form-check">
<form:checkbox path="contactVisible" cssClass="form-check-input" id="contactVisible"/>
<form:label path="contactVisible" for="contactVisible" cssClass="form-check-label">Share my phone with confirmed trip members</form:label>
</div>
</div>
<div class="col-md-6">
<form:label path="budget" cssClass="form-label">Preferred budget per trip (₹)</form:label>
<form:input path="budget" type="number" min="0.01" max="9999999999.99" step="0.01" cssClass="form-control" required="required"/>
</div>
<div class="col-md-6">
<form:label path="travelStyle" cssClass="form-label">Travel style</form:label>
<form:select path="travelStyle" items="${travelStyles}" cssClass="form-select"/>
</div>
<div class="col-12">
<form:label path="destinations" cssClass="form-label">Destinations on your list</form:label>
<form:input path="destinations" cssClass="form-control" maxlength="1000" placeholder="Goa, Manali, Jaipur"/>
<div class="form-text">Separate destinations with commas.</div>
</div>
<div class="col-12">
<form:label path="interests" cssClass="form-label">Travel interests</form:label>
<form:input path="interests" cssClass="form-control" maxlength="500" placeholder="Hiking, food, photography"/>
<div class="form-text">Separate interests with commas.</div>
</div>
<div class="col-md-6">
<form:label path="travelStartDate" cssClass="form-label">Available from</form:label>
<form:input path="travelStartDate" type="date" cssClass="form-control"/>
</div>
<div class="col-md-6">
<form:label path="travelEndDate" cssClass="form-label">Available until</form:label>
<form:input path="travelEndDate" type="date" cssClass="form-control"/>
</div>
</div>
<p class="form-text mt-2">Travel dates are optional. If you add travel dates, enter both.</p>
<button class="btn btn-primary mt-3" type="submit">Save profile</button>
</form:form>
</section>
<%@ include file="fragments/footer.jspf" %>
