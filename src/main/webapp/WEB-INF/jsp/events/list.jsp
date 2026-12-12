<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Events | EventST</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-container">
    <div class="auth-card" style="max-width: 820px;">
        <div class="brand">
            <span class="brand-icon">ST</span>
            <span>EventST</span>
        </div>
        <div class="auth-heading">
            <h1>Upcoming events</h1>
            <p>Browse and search events by keyword or category.</p>
        </div>
        <form action="${pageContext.request.contextPath}/events" method="get" style="margin-bottom: 24px;">
            <div class="form-group">
                <label for="keyword">Search</label>
                <input type="text"
                       id="keyword"
                       name="keyword"
                       class="form-control"
                       value="<c:out value='${keyword}'/>"
                       placeholder="Search by event name or location">
            </div>
            <div class="form-group">
                <label for="categoryId">Category</label>
                <select id="categoryId" name="categoryId" class="form-control">
                    <option value="">All categories</option>
                    <c:forEach items="${categories}" var="cat">
                        <option value="${cat.id}" ${cat.id == selectedCategoryId ? 'selected' : ''}>
                            <c:out value="${cat.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <button type="submit" class="primary-button">Filter events</button>
        </form>
        <c:choose>
            <c:when test="${empty events}">
                <div class="account-info">
                    <p>No events match your current filter.</p>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach items="${events}" var="ev">
                    <div class="account-info">
                        <h3><c:out value="${ev.name}"/></h3>
                        <p><strong>Category:</strong> <c:out value="${ev.category.name}"/></p>
                        <p><strong>Location:</strong> <c:out value="${ev.location}"/></p>
                        <p><strong>Capacity:</strong> <c:out value="${ev.capacity}"/></p>
                        <p><strong>Status:</strong> <c:out value="${ev.status}"/></p>
                        <a href="${pageContext.request.contextPath}/events/${ev.id}"
                           class="primary-button button-link"
                           style="margin-top: 10px;">
                            View details &amp; register
                        </a>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/registrations">My registrations</a>
            &middot;
            <a href="${pageContext.request.contextPath}/">Home</a>
        </div>
    </div>
</div>
</body>
</html>