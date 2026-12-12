<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In | EventST</title>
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
            <h1>Welcome back</h1>
            <p>Sign in to continue to your account.</p>
        </div>
        <%-- successful registration --%>
        <% if (request.getAttribute("registrationSuccess") != null) { %>
        <div class="success-message">
            <%= org.springframework.web.util.HtmlUtils.htmlEscape(
                    request.getAttribute("registrationSuccess").toString()) %>
        </div>
        <% } %>
        <%--authentication failure --%>
        <% if (request.getParameter("error") != null) { %>
        <div class="error-message">
            Invalid username or password. Please try again.
        </div>
        <% } %>
        <%-- successful logout --%>
        <% if (request.getParameter("logout") != null) { %>
        <div class="success-message">
            You have been logged out successfully.
        </div>
        <% } %>
        <form action="${pageContext.request.contextPath}/login"
              method="post">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text"
                       id="username"
                       name="username"
                       class="form-control"
                       placeholder="Enter your username"
                       autocomplete="username"
                       required>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password"
                       id="password"
                       name="password"
                       class="form-control"
                       placeholder="Enter your password"
                       autocomplete="current-password"
                       required>
            </div>
            <%-- CSRF protection --%>
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}">
            <button type="submit" class="primary-button">
                Sign in
            </button>
        </form>
        <div class="auth-footer">
            Don't have an account?
            <a href="${pageContext.request.contextPath}/register">
                Create account
            </a>
        </div>
    </div>
</div>
</body>
</html>
