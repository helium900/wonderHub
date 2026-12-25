<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Group expenses"/>
<c:set var="pageKey" value="my-trips"/>
<%@ include file="fragments/header.jspf" %>
<%@ include file="fragments/group-nav.jspf" %>
<form:errors path="expenseForm.*" cssClass="alert alert-danger d-block" element="div"/>
<div class="row g-3 mb-4">
<div class="col-md-4">
<div class="stat-card">
<span>Total estimated expenses</span>
<strong>₹<fmt:formatNumber value="${summary.total}" minFractionDigits="2" maxFractionDigits="2"/>
</strong>
<span>From the expense list below</span>
</div>
</div>
<div class="col-md-4">
<div class="stat-card">
<span>Confirmed travellers</span>
<strong>
<c:out value="${fn:length(summary.shares)}"/>
</strong>
<span>Including the organiser</span>
</div>
</div>
<div class="col-md-4">
<div class="stat-card">
<span>Itinerary estimates</span>
<strong>₹<fmt:formatNumber value="${summary.activityTotal}" minFractionDigits="2" maxFractionDigits="2"/>
</strong>
<span>Reference only · not added twice</span>
</div>
</div>
</div>
<div class="row g-4">
<div class="col-lg-8">
<h2 class="h4">Expense list</h2>
<div class="card mb-4">
<div class="table-responsive">
<table class="table align-middle mb-0">
<thead>
<tr>
<th scope="col">Description</th>
<th scope="col">Paid / recorded by</th>
<th scope="col">Amount</th>
<th scope="col">Action</th>
</tr>
</thead>
<tbody>
<c:forEach items="${summary.expenses}" var="expense">
<tr>
<td>
<c:out value="${expense.description}"/>
</td>
<td>
<c:out value="${expense.paidBy.name}"/>
</td>
<td class="text-nowrap">₹<fmt:formatNumber value="${expense.amount}" minFractionDigits="2" maxFractionDigits="2"/>
</td>
<td>
<c:if test="${trip.active and (isOwner or expense.paidBy.id == currentUser.id)}">
<form action="${ctx}/trips/${trip.id}/expenses/${expense.id}/remove" method="post">
<%@ include file="fragments/csrf.jspf" %>
<button class="btn btn-sm btn-outline-danger" type="submit">Remove</button>
</form>
</c:if>
</td>
</tr>
</c:forEach>
<c:if test="${empty summary.expenses}">
<tr>
<td colspan="4" class="text-secondary p-4">No expenses recorded yet.</td>
</tr>
</c:if>
</tbody>
</table>
</div>
</div>
<h2 class="h4">Equal group shares</h2>
<p class="small text-secondary">Total expenses ÷ confirmed members. Any extra paise go to the earliest memberships so the shares add up exactly. Shares update when membership changes.</p>
<div class="card">
<div class="table-responsive">
<table class="table mb-0">
<thead>
<tr>
<th scope="col">Traveller</th>
<th scope="col">Estimated share</th>
</tr>
</thead>
<tbody>
<c:forEach items="${summary.shares}" var="share">
<tr>
<td>
<c:out value="${share.user.name}"/>
</td>
<td>₹<fmt:formatNumber value="${share.amount}" minFractionDigits="2" maxFractionDigits="2"/>
</td>
</tr>
</c:forEach>
<c:if test="${empty summary.shares}">
<tr>
<td colspan="2">No confirmed members to split expenses between.</td>
</tr>
</c:if>
</tbody>
</table>
</div>
</div>
</div>
<div class="col-lg-4">
<c:if test="${trip.active}">
<section class="card">
<div class="card-body p-4">
<h2 class="h4">Add an expense</h2>
<form:form modelAttribute="expenseForm" action="${ctx}/trips/${trip.id}/expenses" method="post">
<div class="mb-3">
<form:label path="description" cssClass="form-label">Description</form:label>
<form:input path="description" cssClass="form-control" maxlength="240" required="required" placeholder="e.g. Shared accommodation"/>
</div>
<div class="mb-3">
<form:label path="amount" cssClass="form-label">Group amount (₹)</form:label>
<form:input path="amount" type="number" min="0.01" max="9999999999.99" step="0.01" cssClass="form-control" required="required"/>
</div>
<p class="small text-secondary">Recorded under your name: <c:out value="${currentUser.name}"/>.</p>
<button class="btn btn-primary w-100" type="submit">Add expense</button>
</form:form>
</div>
</section>
</c:if>
<aside class="info-panel mt-3">
<h3 class="h6">A shared estimate</h3>
<p class="small mb-0">This is a planning tool. Shares do not represent money owed to anyone. No payments or debt settlements are processed.</p>
</aside>
</div>
</div>
<%@ include file="fragments/footer.jspf" %>
