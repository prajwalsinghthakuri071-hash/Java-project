<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.fooddonation.model.FoodCategory" %>
<%--
  Add Donation JSP Page
--%>
<%@ include file="/jsp/header.jsp" %>
<%
    if (loggedInUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<div class="form-card card" style="max-width: 650px;">
    <h2 style="text-align: center; margin-bottom: 1.5rem; color: var(--primary-dark);">Post a New Food Donation</h2>

    <% String error = (String) request.getAttribute("error"); %>
    <% if (error != null) { %>
        <div class="alert alert-error">⚠ <%= error %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/donor/add-donation" method="POST">
        <div class="form-group">
            <label for="foodName">Food Name / Description *</label>
            <input type="text" id="foodName" name="foodName" class="form-control" required placeholder="e.g. 50 Cooked Lunch Meal Boxes">
        </div>

        <div class="grid grid-2">
            <div class="form-group">
                <label for="category">Category *</label>
                <select id="category" name="category" class="form-control" required>
                    <%
                        FoodCategory[] categories = (FoodCategory[]) request.getAttribute("categories");
                        if (categories != null) {
                            for (FoodCategory cat : categories) {
                    %>
                        <option value="<%= cat.name() %>"><%= cat.getDisplayName() %></option>
                    <%
                            }
                        }
                    %>
                </select>
            </div>

            <div class="grid grid-2">
                <div class="form-group">
                    <label for="quantity">Quantity *</label>
                    <input type="number" id="quantity" name="quantity" class="form-control" min="1" required placeholder="50">
                </div>
                <div class="form-group">
                    <label for="unit">Unit</label>
                    <select id="unit" name="unit" class="form-control">
                        <option value="KG">Kilograms (KG)</option>
                        <option value="BOXES">Boxes / Meals</option>
                        <option value="PACKETS">Packets</option>
                        <option value="LITERS">Liters</option>
                    </select>
                </div>
            </div>
        </div>

        <div class="grid grid-2">
            <div class="form-group">
                <label for="expiryDate">Expiry Date (YYYY-MM-DD)</label>
                <input type="date" id="expiryDate" name="expiryDate" class="form-control">
            </div>
            <div class="form-group">
                <label for="pickupTime">Preferred Pickup Time</label>
                <input type="text" id="pickupTime" name="pickupTime" class="form-control" placeholder="e.g. Before 6:00 PM">
            </div>
        </div>

        <div class="form-group">
            <label for="pickupAddress">Pickup Address *</label>
            <input type="text" id="pickupAddress" name="pickupAddress" class="form-control" required 
                   value="<%= loggedInUser.getAddress() != null ? loggedInUser.getAddress() : "" %>" 
                   placeholder="Detailed address for pickup">
        </div>

        <div class="form-group">
            <label for="description">Additional Notes / Handling Instructions</label>
            <textarea id="description" name="description" class="form-control" rows="3" placeholder="e.g. Keep refrigerated, vegetarian food freshly prepared at 1:00 PM"></textarea>
        </div>

        <div style="display: flex; gap: 1rem; margin-top: 1.5rem;">
            <button type="submit" class="btn btn-primary" style="flex: 1;">Publish Food Donation</button>
            <a href="<%= request.getContextPath() %>/donor/dashboard" class="btn btn-secondary">Cancel</a>
        </div>
    </form>
</div>

<%@ include file="/jsp/footer.jsp" %>
