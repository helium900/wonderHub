<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Unable to complete request"/>
<c:set var="pageKey" value=""/>
<%@ include file="fragments/header.jspf" %>
<section class="empty-state error-panel">
<h1 class="h2">We couldn’t complete that request</h1>
<p role="alert">
<c:out value="${errorMessage}" default="Something went wrong. Please try again."/>
</p>
<div class="d-flex justify-content-center flex-wrap gap-2">
<a class="btn btn-primary" href="${ctx}/dashboard">My trips</a>
<a class="btn btn-outline-primary" href="${ctx}/join-requests">Review join requests</a>
<a class="btn btn-outline-secondary" href="${ctx}/trips">Browse trips</a>
</div>
</section>
<%@ include file="fragments/footer.jspf" %>
