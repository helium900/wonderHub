<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="fragments/tags.jspf" %>
<c:set var="pageTitle" value="Sign in"/>
<c:set var="pageKey" value=""/>
<%@ include file="fragments/header.jspf" %>
<section class="auth">
<h1>Sign in</h1>
<c:if test="${param.error != null}">
<div class="alert alert-danger" role="alert">Invalid email or password.</div>
</c:if>
<c:if test="${param.logout != null}">
<div class="alert alert-success" role="status">You have been signed out.</div>
</c:if>
<form action="${ctx}/login" method="post">
<%@ include file="fragments/csrf.jspf" %>
<div class="mb-3">
<label class="form-label" for="email">Email address</label>
<input class="form-control" id="email" name="email" type="email" autocomplete="username" maxlength="180" required>
</div>
<div class="mb-4">
<label class="form-label" for="password">Password</label>
<input class="form-control" id="password" name="password" type="password" autocomplete="current-password" required>
</div>
<button class="btn btn-primary w-100" type="submit">Sign in</button>
</form>
<p class="mt-4 mb-0 text-secondary">New to wonderLink? <a href="${ctx}/register">Create an account</a>
</p>
</section>
<%@ include file="fragments/footer.jspf" %>
