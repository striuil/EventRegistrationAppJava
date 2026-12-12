<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Registrations | EventST</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-container">
    <div class="auth-card" style="max-width: 720px;">
        <div class="brand">
            <span class="brand-icon">ST</span>
            <span>EventST</span>
        </div>
        <div class="auth-heading">
            <h1>My registrations</h1>
            <p>View your event registrations or cancel an active spot.</p>
        </div>
        <c:if test="${not empty message}">
            <div class="success-message"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="error-message"><c:out value="${errorMessage}"/></div>
        </c:if>

        <c:choose>
            <c:when test="${empty registrations}">
                <div class="account-info">
                    <p>You have no event registrations yet.</p>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach items="${registrations}" var="reg">
                    <div class="account-info">
                        <h3><c:out value="${reg.event.name}"/></h3>
                        <p><strong>Status:</strong> <c:out value="${reg.status}"/></p>
                        <p><strong>Registered at:</strong> <c:out value="${reg.registeredAt}"/></p>
                        <c:if test="${not empty reg.cancelledAt}">
                            <p><strong>Cancelled at:</strong> <c:out value="${reg.cancelledAt}"/></p>
                        </c:if>

                        <c:if test="${reg.status == 'CONFIRMED'}">
                            <form action="${pageContext.request.contextPath}/registrations/${reg.id}/cancel"
                                  method="post"
                                  style="margin-top: 10px;">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button type="submit"
                                        class="primary-button"
                                        style="width: auto; padding: 8px 16px; font-size: 13px;">
                                    Cancel registration
                                </button>
                            </form>
                        </c:if>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/events">Browse events</a>
            &middot;
            <a href="${pageContext.request.contextPath}/">Home</a>
        </div>
    </div>
</div>
</body>
</html>