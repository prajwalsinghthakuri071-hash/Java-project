<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.fooddonation.model.User" %>
<%@ page import="com.fooddonation.model.FoodDonation" %>
<%@ page import="com.fooddonation.model.DonationRequest" %>
<%@ page import="com.fooddonation.model.Notification" %>
<%@ page import="java.util.List" %>
<%--
  Donor Dashboard JSP
--%>
<%@ include file="/jsp/header.jsp" %>

<%
    if (loggedInUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    @SuppressWarnings("unchecked")
    List<FoodDonation> myDonations = (List<FoodDonation>) request.getAttribute("myDonations");
    @SuppressWarnings("unchecked")
    List<DonationRequest> donationRequests = (List<DonationRequest>) request.getAttribute("donationRequests");
    @SuppressWarnings("unchecked")
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    Integer totalRequests = (Integer) request.getAttribute("totalRequests");
    Integer unreadCount = (Integer) request.getAttribute("unreadCount");
    String successMsg = (String) session.getAttribute("successMessage");
    if (successMsg != null) {
        session.removeAttribute("successMessage");
    }
%>

<div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem;">
    <div>
        <h2><%= loggedInUser.getWelcomeMessage() %></h2>
    </div>
    <a href="<%= request.getContextPath() %>/donor/add-donation" class="btn btn-primary">+ Post New Food Donation</a>
</div>

<% if (successMsg != null) { %>
    <div class="alert alert-success">✓ <%= successMsg %></div>
<% } %>

<div class="grid grid-3" style="margin-bottom: 2rem;">
    <div class="card stat-card">
        <div class="stat-value"><%= myDonations != null ? myDonations.size() : 0 %></div>
        <div class="stat-label">My Donations Created</div>
    </div>
    <div class="card stat-card" style="border-left-color: #3b82f6;">
        <div class="stat-value" style="color: #2563eb;"><%= totalRequests != null ? totalRequests : 0 %></div>
        <div class="stat-label">Recipient Requests Received</div>
    </div>
    <div class="card stat-card" style="border-left-color: #f59e0b;">
        <div class="stat-value" style="color: #d97706;"><%= unreadCount != null ? unreadCount : 0 %></div>
        <div class="stat-label">Unread Notifications</div>
    </div>
</div>

<%-- View requests section if a specific donation was selected --%>
<% if (donationRequests != null) { %>
    <div class="card" style="margin-bottom: 2rem; border-left: 4px solid var(--secondary);">
        <div class="card-title">
            <span>Requests for Donation #<%= request.getAttribute("selectedDonationId") %></span>
            <a href="<%= request.getContextPath() %>/donor/dashboard" class="btn btn-secondary btn-sm">Close View</a>
        </div>
        <% if (donationRequests.isEmpty()) { %>
            <p style="color: var(--gray);">No requests received for this item yet.</p>
        <% } else { %>
            <div class="table-responsive">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Recipient</th>
                            <th>Note / Message</th>
                            <th>Requested At</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (DonationRequest req : donationRequests) { %>
                        <tr>
                            <td><strong><%= req.getRecipientName() %></strong></td>
                            <td><%= req.getMessage() != null ? req.getMessage() : "-" %></td>
                            <td><%= req.getRequestedAt() %></td>
                            <td><span class="badge badge-<%= req.getStatus() %>"><%= req.getStatus() %></span></td>
                            <td>
                                <% if (req.isPending()) { %>
                                    <a href="<%= request.getContextPath() %>/donor/dashboard?action=approve&requestId=<%= req.getId() %>" class="btn btn-primary btn-sm">Approve</a>
                                    <a href="<%= request.getContextPath() %>/donor/dashboard?action=reject&requestId=<%= req.getId() %>" class="btn btn-danger btn-sm" style="margin-left: 0.25rem;">Reject</a>
                                <% } else { %>
                                    <em>Decision made</em>
                                <% } %>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </div>
<% } %>

<div class="grid grid-2">
    <%-- My Food Listings Table --%>
    <div class="card">
        <div class="card-title">
            <span>📦 My Listed Donations</span>
        </div>
        <% if (myDonations != null && !myDonations.isEmpty()) { %>
            <div class="table-responsive">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Item</th>
                            <th>Qty</th>
                            <th>Expiry</th>
                            <th>Status</th>
                            <th>Requests</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (FoodDonation d : myDonations) { %>
                        <tr>
                            <td>
                                <strong><%= d.getFoodName() %></strong><br>
                                <small style="color: var(--gray);"><%= d.getTrackingId() %></small>
                            </td>
                            <td><%= d.getQuantity() %> <%= d.getUnit() %></td>
                            <td><%= d.getExpiryDate() != null ? d.getExpiryDate() : "Same Day" %></td>
                            <td><span class="badge badge-<%= d.getStatus().name() %>"><%= d.getStatus().getDisplayName() %></span></td>
                            <td>
                                <a href="<%= request.getContextPath() %>/donor/dashboard?viewRequests=<%= d.getId() %>" class="btn btn-secondary btn-sm">View</a>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        <% } else { %>
            <p style="color: var(--gray); padding: 1.5rem 0;">You have not listed any donations yet.</p>
        <% } %>
    </div>

    <%-- Real-time Notifications --%>
    <div class="card">
        <div class="card-title">
            <span>🔔 Recent Notifications</span>
        </div>
        <% if (notifications != null && !notifications.isEmpty()) { %>
            <div style="display: flex; flex-direction: column; gap: 0.75rem;">
                <% for (Notification n : notifications) { %>
                    <div style="padding: 0.75rem; background: #f8fafc; border-radius: 0.5rem; border-left: 3px solid var(--primary);">
                        <strong><%= n.getTitle() %></strong>
                        <p style="font-size: 0.85rem; color: #4b5563; margin-top: 0.25rem;"><%= n.getMessage() %></p>
                        <small style="color: var(--gray); font-size: 0.75rem;"><%= n.getCreatedAt() %></small>
                    </div>
                <% } %>
            </div>
        <% } else { %>
            <p style="color: var(--gray); padding: 1.5rem 0;">No notifications at this time.</p>
        <% } %>
    </div>
</div>

<%@ include file="/jsp/footer.jsp" %>
