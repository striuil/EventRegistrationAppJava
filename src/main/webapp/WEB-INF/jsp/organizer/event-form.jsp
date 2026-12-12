<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Event Form | EventST</title>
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
        <div class="auth-heading">
            <h1>Event details</h1>
            <p>Create or update event schedule, capacity, and category.</p>
        </div>

        <form:form action="${pageContext.request.contextPath}${formAction}"
                   method="post"
                   modelAttribute="eventForm">
            <form:errors path="*"
                         cssClass="error-message"
                         element="div"/>

            <div class="form-group">
                <label for="name">Event name</label>
                <form:input path="name"
                            id="name"
                            cssClass="form-control"
                            placeholder="Enter event name"/>
                <form:errors path="name" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="categoryId">Category</label>
                <form:select path="categoryId"
                             id="categoryId"
                             cssClass="form-control">
                    <form:option value="" label="-- Select category --"/>
                    <c:forEach items="${categories}" var="cat">
                        <form:option value="${cat.id}" label="${cat.name}"/>
                    </c:forEach>
                </form:select>
                <form:errors path="categoryId" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="location">Location</label>
                <form:input path="location"
                            id="location"
                            cssClass="form-control"
                            placeholder="Enter location"/>
                <form:errors path="location" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="description">Description</label>
                <form:textarea path="description"
                               id="description"
                               rows="3"
                               cssClass="form-control"
                               placeholder="Optional details"/>
                <form:errors path="description" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="startTime">Start time</label>
                <form:input type="datetime-local"
                            path="startTime"
                            id="startTime"
                            cssClass="form-control"/>
                <form:errors path="startTime" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="endTime">End time</label>
                <form:input type="datetime-local"
                            path="endTime"
                            id="endTime"
                            cssClass="form-control"/>
                <form:errors path="endTime" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="registrationDeadline">Registration deadline</label>
                <form:input type="datetime-local"
                            path="registrationDeadline"
                            id="registrationDeadline"
                            cssClass="form-control"/>
                <form:errors path="registrationDeadline" cssClass="field-error"/>
            </div>

            <div class="form-group">
                <label for="capacity">Capacity</label>
                <form:input type="number"
                            path="capacity"
                            id="capacity"
                            min="1"
                            cssClass="form-control"/>
                <form:errors path="capacity" cssClass="field-error"/>
            </div>

            <button type="submit" class="primary-button">
                Save event
            </button>
        </form:form>

        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/organizer/events">
                Back to managed events
            </a>
        </div>
    </div>
</div>
</body>
</html>