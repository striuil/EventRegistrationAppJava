<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${event.name}"/> | EventST</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>
<div class="auth-container">
    <div class="auth-card" style="max-width: 600px;">
        <div class="brand">
            <span class="brand-icon">ST</span>
            <span>EventST</span>
        </div>
        <div class="auth-heading">
            <h1><c:out value="${event.name}"/></h1>
            <p><c:out value="${event.description}"/></p>
        </div>
        <c:if test="${not empty message}">
            <div class="success-message"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="error-message"><c:out value="${errorMessage}"/></div>
        </c:if>
        <div class="account-info">
            <p><strong>Category:</strong> <c:out value="${event.category.name}"/></p>
            <p><strong>Location:</strong> <c:out value="${event.location}"/></p>
            <p><strong>Starts:</strong> <c:out value="${event.startTime}"/></p>
            <p><strong>Ends:</strong> <c:out value="${event.endTime}"/></p>
            <p><strong>Registration deadline:</strong> <c:out value="${event.registrationDeadline}"/></p>
            <p><strong>Spots remaining:</strong> <c:out value="${remainingSpots}"/> / <c:out value="${event.capacity}"/></p>
            <p><strong>Status:</strong> <c:out value="${event.status}"/></p>
        </div>
        <form action="${pageContext.request.contextPath}/events/${event.id}/register" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <button type="submit" class="primary-button">Register for event</button>
        </form>
        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/events">Back to events</a>
        </div>
    </div>
</div>
</body>
</html>