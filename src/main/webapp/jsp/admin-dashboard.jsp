<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.fooddonation.model.User" %>
<%@ page import="com.fooddonation.model.FoodDonation" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%--
  Admin Dashboard JSP
--%>
<%@ include file="/jsp/header.jsp" %>

<%
    if (loggedInUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    @SuppressWarnings("unchecked")
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("stats");
    @SuppressWarnings("unchecked")
    List<User> allUsers = (List<User>) request.getAttribute("allUsers");
    @SuppressWarnings("unchecked")
    List<FoodDonation> allDonations = (List<FoodDonation>) request.getAttribute("allDonations");
    Integer activeSessions = (Integer) request.getAttribute("activeSessions");
%>

<div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem;">
    <div>
        <h2>System Administration Control Panel</h2>
    </div>
    <a href="<%= request.getContextPath() %>/admin/reports" class="btn btn-primary">Generate Reports</a>
</div>

<div class="grid grid-4" style="margin-bottom: 2rem;">
    <div class="card stat-card">
        <div class="stat-value"><%= stats != null ? stats.get("totalDonors") : 0 %></div>
        <div class="stat-label">Registered Donors</div>
    </div>
    <div class="card stat-card" style="border-left-color: #3b82f6;">
        <div class="stat-value" style="color: #2563eb;"><%= stats != null ? stats.get("totalRecipients") : 0 %></div>
        <div class="stat-label">Registered Recipients</div>
    </div>
    <div class="card stat-card" style="border-left-color: #f59e0b;">
        <div class="stat-value" style="color: #d97706;"><%= stats != null ? stats.get("totalDonations") : 0 %></div>
        <div class="stat-label">Total Donations</div>
    </div>
    <div class="card stat-card" style="border-left-color: #8b5cf6;">
        <div class="stat-value" style="color: #7c3aed;"><%= activeSessions != null ? activeSessions : 1 %></div>
        <div class="stat-label">Active HTTP Sessions</div>
    </div>
</div>

<div class="card" style="margin-bottom: 2rem;">
    <div class="card-title">
        <span>👥 User Management</span>
    </div>
    <div class="table-responsive">
        <table class="table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Username</th>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Organization</th>
                    <th>Status</th>
                    <th>Action (URL Rewriting)</th>
                </tr>
            </thead>
            <tbody>
                <% if (allUsers != null) {
                    for (User u : allUsers) { %>
                <tr>
                    <td><%= u.getId() %></td>
                    <td><code><%= u.getUsername() %></code></td>
                    <td><%= u.getFullName() %></td>
                    <td><%= u.getEmail() %></td>
                    <td><span class="badge-role"><%= u.getRole().name() %></span></td>
                    <td><%= u.getOrganizationName() != null ? u.getOrganizationName() : "-" %></td>
                    <td>
                        <span class="badge <%= u.isActive() ? "badge-success" : "badge-danger" %>">
                            <%= u.isActive() ? "ACTIVE" : "DISABLED" %>
                        </span>
                    </td>
                    <td>
                        <%-- URL Rewriting demonstration --%>
                        <% if (!"ADMIN".equals(u.getRole().name())) { %>
                            <a href="<%= request.getContextPath() %>/admin/dashboard?toggleUser=<%= u.getId() %>" 
                               class="btn btn-sm <%= u.isActive() ? "btn-danger" : "btn-primary" %>">
                                <%= u.isActive() ? "Deactivate" : "Activate" %>
                            </a>
                        <% } else { %>
                            <em>System Core</em>
                        <% } %>
                    </td>
                </tr>
                <%  }
                } %>
            </tbody>
        </table>
    </div>
</div>

<div class="card">
    <div class="card-title">
        <span>📦 Platform All Food Donations</span>
    </div>
    <div class="table-responsive">
        <table class="table">
            <thead>
                <tr>
                    <th>Tracking ID</th>
                    <th>Food Item</th>
                    <th>Category</th>
                    <th>Quantity</th>
                    <th>Status</th>
                    <th>Created</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <% if (allDonations != null) {
                    for (FoodDonation d : allDonations) { %>
                <tr>
                    <td><code><%= d.getTrackingId() %></code></td>
                    <td><%= d.getFoodName() %></td>
                    <td><%= d.getCategory().getDisplayName() %></td>
                    <td><%= d.getQuantity() %> <%= d.getUnit() %></td>
                    <td><span class="badge badge-<%= d.getStatus().name() %>"><%= d.getStatus().getDisplayName() %></span></td>
                    <td><%= d.getCreatedAt() %></td>
                    <td>
                        <% if (d.getStatus().name().equals("AVAILABLE")) { %>
                            <a href="<%= request.getContextPath() %>/admin/dashboard?cancelDonation=<%= d.getId() %>" class="btn btn-danger btn-sm">Cancel Listing</a>
                        <% } else { %>
                            -
                        <% } %>
                    </td>
                </tr>
                <%  }
                } %>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/jsp/footer.jsp" %>
