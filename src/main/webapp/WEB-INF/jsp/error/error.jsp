<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Request Error | EventST</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-container">
    <div class="auth-card error-page">
        <div class="error-code"><c:out value="${statusCode != null ? statusCode : '400'}"/></div>
        <div class="auth-heading">
            <h1><c:out value="${errorTitle != null ? errorTitle : 'Request could not be completed'}"/></h1>
            <p>
                <c:out value="${errorMessage != null ? errorMessage : 'Please check your input and try again.'}"/>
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