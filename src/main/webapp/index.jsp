<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.fooddonation.dao.DonationDAO" %>
<%@ page import="com.fooddonation.factory.DAOFactory" %>
<%@ page import="com.fooddonation.model.FoodDonation" %>
<%@ page import="com.fooddonation.model.DonationStatus" %>
<%@ page import="java.util.List" %>
<%--
  Index / Welcome Page
--%>
<%@ include file="/jsp/header.jsp" %>

<div class="hero">
    <h1>Bridge the Gap Between Surplus & Need</h1>
    <p>Join our mission to reduce food waste and combat hunger. Restaurants, caterers, and individuals can share excess food with local NGOs and shelters seamlessly.</p>
    <div>
        <a href="<%= request.getContextPath() %>/register" class="btn btn-secondary">Get Started Now</a>
        <a href="<%= request.getContextPath() %>/login" class="btn" style="background: rgba(255,255,255,0.2); color: white; margin-left: 0.5rem;">Sign In</a>
    </div>
</div>

<%
    // Fetch live stats via DAO
    DonationDAO donationDAO = DAOFactory.getDonationDAO();
    int totalDonations = 0;
    int availableCount = 0;
    List<FoodDonation> availableList = null;
    try {
        totalDonations = donationDAO.countAll();
        availableCount = donationDAO.countByStatus(DonationStatus.AVAILABLE);
        availableList = donationDAO.findAvailable();
    } catch(Exception e) {
        // Handled silently for index
    }
%>

<div class="grid grid-4" style="margin-bottom: 2.5rem;">
    <div class="card stat-card">
        <div class="stat-value"><%= totalDonations %></div>
        <div class="stat-label">Total Donations Made</div>
    </div>
    <div class="card stat-card" style="border-left-color: #3b82f6;">
        <div class="stat-value" style="color: #2563eb;"><%= availableCount %></div>
        <div class="stat-label">Active Food Listings</div>
    </div>
    <div class="card stat-card" style="border-left-color: #f59e0b;">
        <div class="stat-value" style="color: #d97706;">100%</div>
        <div class="stat-label">Verified Partners</div>
    </div>
    <div class="card stat-card" style="border-left-color: #8b5cf6;">
        <div class="stat-value" style="color: #7c3aed;">Zero</div>
        <div class="stat-label">Food Wastage Goal</div>
    </div>
</div>

<div class="card">
    <div class="card-title">
        <span>🍲 Currently Available Food for Donation</span>
        <% if (loggedInUser != null && "RECIPIENT".equals(loggedInUser.getRole().name())) { %>
            <a href="<%= request.getContextPath() %>/recipient/dashboard" class="btn btn-primary btn-sm">Request via Dashboard</a>
        <% } %>
    </div>

    <% if (availableList != null && !availableList.isEmpty()) { %>
        <div class="table-responsive">
            <table class="table">
                <thead>
                    <tr>
                        <th>Tracking ID</th>
                        <th>Food Item</th>
                        <th>Category</th>
                        <th>Quantity</th>
                        <th>Pickup Address</th>
                        <th>Expiry Date</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (FoodDonation d : availableList) { %>
                    <tr>
                        <td><code><%= d.getTrackingId() %></code></td>
                        <td><strong><%= d.getFoodName() %></strong></td>
                        <td><%= d.getCategory().getDisplayName() %></td>
                        <td><%= d.getQuantity() %> <%= d.getUnit() %></td>
                        <td><%= d.getPickupAddress() %></td>
                        <td><%= d.getExpiryDate() != null ? d.getExpiryDate() : "Same Day" %></td>
                        <td><span class="badge badge-<%= d.getStatus().name() %>"><%= d.getStatus().getDisplayName() %></span></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    <% } else { %>
        <p style="text-align: center; color: var(--gray); padding: 2rem;">No active food listings right now. Check back soon or register as a donor to contribute!</p>
    <% } %>
</div>

<%@ include file="/jsp/footer.jsp" %>
