<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Create account"/>
<c:set var="pageKey" value=""/>
<%@ include file="fragments/header.jspf" %>
<section class="auth">
<h1>Create account</h1>
<form:form modelAttribute="registrationForm" action="${ctx}/register" method="post">
<form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
<div class="mb-3">
<form:label path="name" cssClass="form-label">Your name</form:label>
<form:input path="name" cssClass="form-control" autocomplete="name" maxlength="80" required="required"/>
</div>
<div class="mb-3">
<form:label path="email" cssClass="form-label">Email address</form:label>
<form:input path="email" type="email" cssClass="form-control" autocomplete="email" maxlength="180" required="required"/>
</div>
<div class="mb-4">
<form:label path="password" cssClass="form-label">Password</form:label>
<form:password path="password" cssClass="form-control" autocomplete="new-password" minlength="8" maxlength="72" required="required"/>
<div class="form-text">Use 8–72 characters (at most 72 UTF-8 bytes).</div>
</div>
<button class="btn btn-primary w-100" type="submit">Create account</button>
</form:form>
<p class="mt-4 mb-0 text-secondary">Already registered? <a href="${ctx}/login">Sign in</a>
</p>
</section>
<%@ include file="fragments/footer.jspf" %>
