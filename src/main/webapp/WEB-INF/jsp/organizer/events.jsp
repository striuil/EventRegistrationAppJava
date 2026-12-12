<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en" xmlns:padding-top="http://www.w3.org/1999/xhtml" xmlns:align-items="http://www.w3.org/1999/xhtml"
      xmlns:min-height="http://www.w3.org/1999/xhtml">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Managed Events | EventST</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>
<div class="auth-container style="min-height: auto; align-items: flex-start; padding-top: 8px;">
    <div class="auth-card" style="max-width: 820px;">
        <div class="brand">
            <span class="brand-icon">ST</span>
            <span>EventST</span>
        </div>
        <div class="auth-heading">
            <h1>Managed events</h1>
            <p>Create, edit, or cancel events you organize.</p>
        </div>

        <c:if test="${not empty message}">
            <div class="success-message">
                <c:out value="${message}"/>
            </div>
        </c:if>

        <div style="margin-bottom: 20px;">
            <a href="${pageContext.request.contextPath}/events/new"
               class="primary-button button-link">
                Create new event
            </a>
        </div>

        <c:forEach items="${events}" var="ev">
            <div class="account-info">
                <h3><c:out value="${ev.name}"/></h3>
                <p><strong>Category:</strong> <c:out value="${ev.category.name}"/></p>
                <p><strong>Location:</strong> <c:out value="${ev.location}"/></p>
                <p><strong>Capacity:</strong> <c:out value="${ev.capacity}"/></p>
                <p><strong>Status:</strong> <c:out value="${ev.status}"/></p>
                <div style="margin-top: 12px; display: flex; gap: 12px; flex-wrap: wrap;">
                    <a href="${pageContext.request.contextPath}/events/${ev.id}/edit"
                       class="button-link"
                       style="color: #5ba4db; font-weight: 600;">
                        Edit
                    </a>
                    <form action="${pageContext.request.contextPath}/events/${ev.id}/delete"
                          method="post"
                          style="display: inline;">
                        <input type="hidden"
                               name="${_csrf.parameterName}"
                               value="${_csrf.token}">
                        <button type="submit"
                                class="primary-button"
                                style="width: auto; padding: 8px 14px; font-size: 13px;">
                            Cancel / Delete
                        </button>
                    </form>
                </div>
            </div>
        </c:forEach>

        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/events">
                Back to main page
            </a>
        </div>
    </div>
</div>
</body>
</html>