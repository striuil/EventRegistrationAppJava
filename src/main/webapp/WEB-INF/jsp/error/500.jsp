<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Server Error | EventST</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-container">
    <div class="auth-card error-page">
        <div class="error-code">500</div>
        <div class="auth-heading">
            <h1>Something went wrong</h1>
            <p>
                We encountered an internal error while processing your request.
                Please try again shortly.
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