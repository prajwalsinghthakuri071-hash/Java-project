<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%--
  Login JSP Page
--%>
<%@ include file="/jsp/header.jsp" %>

<div class="form-card card">
    <h2 style="text-align: center; margin-bottom: 1.5rem; color: var(--primary-dark);">Sign In</h2>

    <%-- Error / Success message alerts from request/session attributes --%>
    <% 
        String error = (String) request.getAttribute("error");
        String success = (String) session.getAttribute("successMessage");
        if (success != null) {
            session.removeAttribute("successMessage");
    %>
        <div class="alert alert-success">✓ <%= success %></div>
    <% } %>
    <% if (error != null) { %>
        <div class="alert alert-error">⚠ <%= error %></div>
    <% } %>
    <% if (request.getParameter("logout") != null) { %>
        <div class="alert alert-success">✓ You have been logged out successfully.</div>
    <% } %>

    <form action="<%= request.getContextPath() %>/login" method="POST">
        <%-- Form input parameters --%>
        <div class="form-group">
            <label for="username">Username</label>
            <input type="text" id="username" name="username" class="form-control" 
                   value="<%= request.getAttribute("rememberedUser") != null ? request.getAttribute("rememberedUser") : "" %>" 
                   required autofocus placeholder="Enter your username">
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" class="form-control" 
                   required placeholder="Enter your password">
        </div>

        <%-- Cookies demo via Remember Me checkbox --%>
        <div class="form-group" style="display: flex; align-items: center; gap: 0.5rem;">
            <input type="checkbox" id="rememberMe" name="rememberMe" 
                   <%= request.getAttribute("rememberedUser") != null ? "checked" : "" %>>
            <label for="rememberMe" style="margin-bottom: 0; font-weight: normal;">Remember my username (via Cookie)</label>
        </div>

        <button type="submit" class="btn btn-primary" style="width: 100%;">Login</button>
    </form>

    <div style="margin-top: 1.5rem; text-align: center; font-size: 0.9rem;">
        Don't have an account? <a href="<%= request.getContextPath() %>/register" style="color: var(--primary); font-weight: 600;">Register here</a>
    </div>

    <div style="margin-top: 1.5rem; padding: 1rem; background: #f9fafb; border-radius: 0.5rem; font-size: 0.85rem; border: 1px dashed var(--light-gray);">
        <strong>Demo Accounts (Pre-seeded):</strong>
        <ul style="margin-left: 1.25rem; margin-top: 0.25rem;">
            <li>Admin: <code>admin</code> / <code>admin123</code></li>
            <li>Donor: <code>donor1</code> / <code>donor123</code></li>
            <li>Recipient (NGO): <code>ngo1</code> / <code>ngo123</code></li>
        </ul>
    </div>
</div>

<%@ include file="/jsp/footer.jsp" %>
