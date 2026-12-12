<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Account</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-container">
    <div class="auth-card">
        <div class="brand">
            <span class="brand-icon">ST</span>
            <span>EventST</span>
        </div>
        <div class="auth-heading">
            <h1>Create your account</h1>
            <p>Join us and discover upcoming events.</p>
        </div>
        <c:if test="${not empty registrationError}">
            <div class="error-message">
                <c:out value="${registrationError}"/>
            </div>
        </c:if>
        <form:form
                action="${pageContext.request.contextPath}/register"
                method="post"
                modelAttribute="registerForm">
            <form:errors path="*"
                         cssClass="error-message"
                         element="div"/>
            <div class="form-group">
                <label for="username">Username</label>
                <form:input
                        path="username"
                        id="username"
                        placeholder="Choose a username"
                        cssClass="form-control"
                        autocomplete="username"/>
                <form:errors path="username"
                             cssClass="field-error"/>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <form:password
                        path="password"
                        id="password"
                        placeholder="At least 8 characters"
                        cssClass="form-control"
                        autocomplete="new-password"/>
                <form:errors path="password"
                             cssClass="field-error"/>
            </div>
            <div class="form-group">
                <label for="confirmPassword">Confirm password</label>
                <form:password
                        path="confirmPassword"
                        id="confirmPassword"
                        placeholder="Repeat your password"
                        cssClass="form-control"
                        autocomplete="new-password"/>
                <form:errors path="confirmPassword"
                             cssClass="field-error"/>
            </div>
            <button type="submit" class="primary-button">
                Create account
            </button>
        </form:form>
        <div class="auth-footer">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login">
                Sign in
            </a>
        </div>
    </div>
</div>
</body>
</html>
