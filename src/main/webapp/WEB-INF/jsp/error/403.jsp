<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Access Denied | EventST</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="auth-container">
    <div class="auth-card error-page">
        <div class="error-code">403</div>
        <div class="auth-heading">
            <h1>Access denied</h1>
            <p>
                You don't have permission to access this page.
                Your account may not have the required role.
            </p>
        </div>
        <a href="${pageContext.request.contextPath}/events"
           class="primary-button button-link">
            Back to main page
        </a>
    </div>
</div>
</body>
</html>
