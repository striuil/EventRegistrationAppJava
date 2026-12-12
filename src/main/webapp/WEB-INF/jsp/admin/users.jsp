<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Management | EventST</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-container">
    <div class="auth-card" style="max-width: 760px;">
        <div class="brand">
            <span class="brand-icon">ST</span>
            <span>EventST</span>
        </div>
        <div class="auth-heading">
            <h1>User &amp; role management</h1>
            <p>Assign participant, organizer, or administrator roles.</p>
        </div>

        <c:if test="${not empty message}">
            <div class="success-message"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="error-message"><c:out value="${errorMessage}"/></div>
        </c:if>

        <c:forEach items="${users}" var="u">
            <div class="account-info">
                <h3><c:out value="${u.username}"/></h3>
                <p><strong>Current role:</strong> <c:out value="${u.role}"/></p>
                <form action="${pageContext.request.contextPath}/admin/users/${u.id}/role"
                      method="post"
                      style="display: flex; gap: 10px; align-items: center; margin-top: 10px; flex-wrap: wrap;">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <select name="role" class="form-control" style="width: auto;">
                        <c:forEach items="${allowedRoles}" var="r">
                            <option value="${r}" ${r == u.role ? 'selected' : ''}>
                                <c:out value="${r}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <button type="submit"
                            class="primary-button"
                            style="width: auto; padding: 10px 16px; font-size: 13px;">
                        Save role
                    </button>
                </form>
            </div>
        </c:forEach>

        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/events">Main page</a>
        </div>
    </div>
</div>
</body>
</html>