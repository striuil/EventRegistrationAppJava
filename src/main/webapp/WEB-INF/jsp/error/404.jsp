<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Page Not Found | EventST</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>
<div class="auth-container">
    <div class="auth-card error-page">
        <div class="error-code">404</div>
        <div class="auth-heading">
            <h1>Page not found</h1>
            <p>
                Sorry, the page you're looking for doesn't exist
                or may have been moved.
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
