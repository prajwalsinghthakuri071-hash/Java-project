<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.fooddonation.model.FoodDonation" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.List" %>
<%--
  Reports JSP Page
--%>
<%@ include file="/jsp/header.jsp" %>

<%
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("stats");
    Map<String, Integer> categoryDistribution = (Map<String, Integer>) request.getAttribute("categoryDistribution");
    List<FoodDonation> recentDonations = (List<FoodDonation>) request.getAttribute("recentDonations");
%>

<div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem;">
    <div>
        <h2>System Reports & Analytics</h2>
    </div>
    <div>
        <a href="<%= request.getContextPath() %>/admin/reports?format=TEXT" class="btn btn-secondary" target="_blank">Export Plain Text Report</a>
        <a href="<%= request.getContextPath() %>/admin/dashboard" class="btn btn-primary" style="margin-left: 0.5rem;">Back to Dashboard</a>
    </div>
</div>

<div class="grid grid-2" style="margin-bottom: 2rem;">
    <div class="card">
        <div class="card-title">
            <span>📊 Food Category Distribution (Sorted Map)</span>
        </div>
        <% if (categoryDistribution != null && !categoryDistribution.isEmpty()) { %>
            <div class="table-responsive">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Category Name</th>
                            <th>Total Listings</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Map.Entry<String, Integer> entry : categoryDistribution.entrySet()) { %>
                        <tr>
                            <td><strong><%= entry.getKey() %></strong></td>
                            <td><%= entry.getValue() %> items</td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        <% } else { %>
            <p style="color: var(--gray);">No category data available yet.</p>
        <% } %>
    </div>

    <div class="card">
        <div class="card-title">
            <span>📈 Donation Status Breakdown</span>
        </div>
        <% if (stats != null) { %>
            <div class="table-responsive">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Metric / Status</th>
                            <th>Count</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr><td>Available for Collection</td><td><strong><%= stats.get("availableDonations") %></strong></td></tr>
                        <tr><td>Reserved by Recipient</td><td><strong><%= stats.get("reservedDonations") %></strong></td></tr>
                        <tr><td>Successfully Collected</td><td><strong><%= stats.get("collectedDonations") %></strong></td></tr>
                        <tr><td>Expired Listings</td><td><strong><%= stats.get("expiredDonations") %></strong></td></tr>
                        <tr><td>Total Platform Donations</td><td><strong><%= stats.get("totalDonations") %></strong></td></tr>
                    </tbody>
                </table>
            </div>
        <% } %>
    </div>
</div>

<div class="card">
    <div class="card-title">
        <span>🕒 Recent 10 Donations Log</span>
    </div>
    <% if (recentDonations != null && !recentDonations.isEmpty()) { %>
        <div class="table-responsive">
            <table class="table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Item</th>
                        <th>Category</th>
                        <th>Quantity</th>
                        <th>Status</th>
                        <th>Timestamp</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (FoodDonation d : recentDonations) { %>
                    <tr>
                        <td><code><%= d.getTrackingId() %></code></td>
                        <td><%= d.getFoodName() %></td>
                        <td><%= d.getCategory().getDisplayName() %></td>
                        <td><%= d.getQuantity() %> <%= d.getUnit() %></td>
                        <td><span class="badge badge-<%= d.getStatus().name() %>"><%= d.getStatus().getDisplayName() %></span></td>
                        <td><%= d.getCreatedAt() %></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    <% } %>
</div>

<%@ include file="/jsp/footer.jsp" %>
