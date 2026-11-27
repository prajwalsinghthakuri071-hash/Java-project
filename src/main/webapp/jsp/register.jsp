<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%--
  Register JSP Page
--%>
<%@ include file="/jsp/header.jsp" %>

<div class="form-card card" style="max-width: 600px;">
    <h2 style="text-align: center; margin-bottom: 1.5rem; color: var(--primary-dark);">Create an Account</h2>

    <% String error = (String) request.getAttribute("error"); %>
    <% if (error != null) { %>
        <div class="alert alert-error">⚠ <%= error %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/register" method="POST">
        <div class="grid grid-2">
            <div class="form-group">
                <label for="username">Username *</label>
                <input type="text" id="username" name="username" class="form-control" required placeholder="Choose a username">
            </div>
            <div class="form-group">
                <label for="password">Password *</label>
                <input type="password" id="password" name="password" class="form-control" required placeholder="Min 6 characters">
            </div>
        </div>

        <div class="grid grid-2">
            <div class="form-group">
                <label for="fullName">Full Name / Contact Person *</label>
                <input type="text" id="fullName" name="fullName" class="form-control" required placeholder="John Doe">
            </div>
            <div class="form-group">
                <label for="role">Account Type *</label>
                <select id="role" name="role" class="form-control" required>
                    <option value="DONOR">Donor (Restaurant, Individual, Caterer)</option>
                    <option value="RECIPIENT">Recipient (NGO, Shelter, Food Bank)</option>
                </select>
            </div>
        </div>

        <div class="grid grid-2">
            <div class="form-group">
                <label for="email">Email Address *</label>
                <input type="email" id="email" name="email" class="form-control" required placeholder="you@example.com">
            </div>
            <div class="form-group">
                <label for="phone">Phone Number (10 digits)</label>
                <input type="tel" id="phone" name="phone" class="form-control" placeholder="9876543210">
            </div>
        </div>

        <div class="form-group">
            <label for="organizationName">Organization / Restaurant Name (Optional)</label>
            <input type="text" id="organizationName" name="organizationName" class="form-control" placeholder="e.g. City Food Bank / Grand Hotel">
        </div>

        <div class="form-group">
            <label for="address">Pickup / Delivery Address</label>
            <textarea id="address" name="address" class="form-control" rows="2" placeholder="Street, City, Postal Code"></textarea>
        </div>

        <button type="submit" class="btn btn-primary" style="width: 100%;">Complete Registration</button>
    </form>

    <div style="margin-top: 1.5rem; text-align: center; font-size: 0.9rem;">
        Already registered? <a href="<%= request.getContextPath() %>/login" style="color: var(--primary); font-weight: 600;">Sign in here</a>
    </div>
</div>

<%@ include file="/jsp/footer.jsp" %>
