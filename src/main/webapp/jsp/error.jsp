<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%--
  Error Page
--%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Error - Food Donation Platform</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
<div class="container" style="display: flex; justify-content: center; align-items: center; min-height: 80vh;">
    <div class="card" style="max-width: 550px; text-align: center; padding: 2.5rem;">
        <div style="font-size: 3.5rem; margin-bottom: 1rem;">🍲⚠️</div>
        <h2 style="color: var(--danger); margin-bottom: 0.75rem;">Oops! Something Went Wrong</h2>
        <p style="color: var(--gray); margin-bottom: 1.5rem;">
            The request could not be completed. The application encountered an unexpected situation.
        </p>

        <% if (exception != null) { %>
            <div style="text-align: left; background: #fee2e2; padding: 1rem; border-radius: 0.5rem; margin-bottom: 1.5rem; font-size: 0.85rem; color: #991b1b; overflow-x: auto;">
                <strong>Exception:</strong> <%= exception.getClass().getName() %><br>
                <strong>Message:</strong> <%= exception.getMessage() %>
            </div>
        <% } %>

        <div style="display: flex; gap: 1rem; justify-content: center;">
            <a href="<%= request.getContextPath() %>/" class="btn btn-primary">Return to Homepage</a>
            <a href="javascript:history.back()" class="btn btn-secondary">Go Back</a>
        </div>
    </div>
</div>
</body>
</html>
