<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="site-header-wrapper">
    <header class="site-header">
        <a href="${pageContext.request.contextPath}/events" class="brand">
            <span class="brand-icon">ST</span>
            <span>EventST</span>
        </a>

        <nav class="site-nav">
            <a href="${pageContext.request.contextPath}/events">Events</a>

            <c:if test="${pageContext.request.userPrincipal != null}">
                <a href="${pageContext.request.contextPath}/registrations">My registrations</a>

                <c:if test="${pageContext.request.isUserInRole('ROLE_ORGANIZER') || pageContext.request.isUserInRole('ROLE_ADMIN')}">
                    <a href="${pageContext.request.contextPath}/organizer/events">Manage events</a>
                </c:if>

                <c:if test="${pageContext.request.isUserInRole('ROLE_ADMIN')}">
                    <a href="${pageContext.request.contextPath}/admin/users">Admin</a>
                </c:if>

                <form action="${pageContext.request.contextPath}/logout" method="post" style="display: inline;">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <button type="submit" class="nav-logout-btn">Log out</button>
                </form>
            </c:if>

            <c:if test="${pageContext.request.userPrincipal == null}">
                <a href="${pageContext.request.contextPath}/login">Sign in</a>
            </c:if>
        </nav>
    </header>
</div>