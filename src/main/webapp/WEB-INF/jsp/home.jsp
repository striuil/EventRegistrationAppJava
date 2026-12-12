
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Home | EventST</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>
<jsp:include page="/WEB-INF/jsp/fragments/header.jsp"/>
<div class="auth-container">
    <div class="auth-card">
        <div class="brand">
            <span class="brand-icon">ST</span>
            <span>EventST</span>
        </div>
        <c:choose>
            <c:when test="${loggedIn}">
                <div class="auth-heading">
                    <h1>Welcome, <c:out value="${username}"/>!</h1>
                    <p>You are successfully authenticated.</p>
                </div>
                <div class="account-info">
                    <h3>Account information</h3>
                    <p>
                        <strong>Username:</strong>
                        <c:out value="${username}"/>
                    </p>
                    <p>
                        <strong>Authorities:</strong>
                        <c:forEach items="${roles}" var="role">
                            <c:out value="${role.authority}"/>
                        </c:forEach>
                    </p>
                </div>
                <form action="${pageContext.request.contextPath}/logout"
                      method="post">
                    <input type="hidden"
                           name="${_csrf.parameterName}"
                           value="${_csrf.token}">
                    <button type="submit" class="primary-button">
                        Log out
                    </button>
                </form>
            </c:when>
            <c:otherwise>
                <div class="auth-heading">
                    <h1>Discover new events</h1>
                    <p>
                        Find interesting events and become part
                        of something exciting.
                    </p>
                </div>
                <a href="${pageContext.request.contextPath}/login"
                   class="primary-button button-link">
                    Sign in
                </a>
                <div class="auth-footer">
                    New here?
                    <a href="${pageContext.request.contextPath}/register">
                        Create an account
                    </a>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>
</body>
</html>
