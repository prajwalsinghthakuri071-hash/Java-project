<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ page import="com.fooddonation.model.FoodDonation" %>
        <%@ page import="com.fooddonation.model.DonationRequest" %>
            <%@ page import="com.fooddonation.model.Notification" %>
                <%@ page import="java.util.List" %>
                    <%-- Recipient Dashboard JSP Demonstrates: - Unit VI: Hidden Form Fields (<input type="hidden">),
                        POST submission
                        - Unit II: Polymorphic method calls
                        - Unit V: Iteration over Collections
                        --%>
                        <%@ include file="/jsp/header.jsp" %>

                            <% if (loggedInUser==null) { response.sendRedirect(request.getContextPath() + "/login" );
                                return; } @SuppressWarnings("unchecked") List<FoodDonation> availableDonations = (List
                                <FoodDonation>) request.getAttribute("availableDonations");
                                    @SuppressWarnings("unchecked")
                                    List<DonationRequest> myRequests = (List<DonationRequest>)
                                            request.getAttribute("myRequests");
                                            @SuppressWarnings("unchecked")
                                            List<Notification> notifications = (List<Notification>)
                                                    request.getAttribute("notifications");
                                                    Integer unreadCount = (Integer) request.getAttribute("unreadCount");
                                                    String successMsg = (String) session.getAttribute("successMessage");
                                                    String errorMsg = (String) session.getAttribute("errorMessage");
                                                    if (successMsg != null) session.removeAttribute("successMessage");
                                                    if (errorMsg != null) session.removeAttribute("errorMessage");
                                                    %>

                                                    <div style="margin-bottom: 2rem;">
                                                        <h2>
                                                            <%= loggedInUser.getWelcomeMessage() %>
                                                        </h2>
                                                        <p style="color: var(--gray);">Browse verified food donations
                                                            available for collection and track your requests.</p>
                                                    </div>

                                                    <% if (successMsg !=null) { %>
                                                        <div class="alert alert-success">✓ <%= successMsg %>
                                                        </div>
                                                        <% } %>
                                                            <% if (errorMsg !=null) { %>
                                                                <div class="alert alert-error">⚠ <%= errorMsg %>
                                                                </div>
                                                                <% } %>

                                                                    <div class="card" style="margin-bottom: 2rem;">
                                                                        <div class="card-title">
                                                                            <span>🍲 Available Food Donations</span>
                                                                        </div>

                                                                        <% if (availableDonations !=null &&
                                                                            !availableDonations.isEmpty()) { %>
                                                                            <div class="table-responsive">
                                                                                <table class="table">
                                                                                    <thead>
                                                                                        <tr>
                                                                                            <th>Food Item</th>
                                                                                            <th>Category</th>
                                                                                            <th>Quantity</th>
                                                                                            <th>Pickup Address</th>
                                                                                            <th>Donor Organization</th>
                                                                                            <th>Expiry</th>
                                                                                            <th>Request Action</th>
                                                                                        </tr>
                                                                                    </thead>
                                                                                    <tbody>
                                                                                        <% for (FoodDonation d :
                                                                                            availableDonations) { %>
                                                                                            <tr>
                                                                                                <td>
                                                                                                    <strong>
                                                                                                        <%= d.getFoodName()
                                                                                                            %>
                                                                                                    </strong><br>
                                                                                                    <small
                                                                                                        style="color: var(--gray);">
                                                                                                        <%= d.getDescription()
                                                                                                            !=null ?
                                                                                                            d.getDescription()
                                                                                                            : "" %>
                                                                                                    </small>
                                                                                                </td>
                                                                                                <td>
                                                                                                    <%= d.getCategory().getDisplayName()
                                                                                                        %>
                                                                                                </td>
                                                                                                <td><strong>
                                                                                                        <%= d.getQuantity()
                                                                                                            %>
                                                                                                            <%= d.getUnit()
                                                                                                                %>
                                                                                                    </strong></td>
                                                                                                <td>
                                                                                                    <%= d.getPickupAddress()
                                                                                                        %>
                                                                                                </td>
                                                                                                <td>
                                                                                                    <%= d.getDonorName()
                                                                                                        !=null ?
                                                                                                        d.getDonorName()
                                                                                                        : "Anonymous" %>
                                                                                                </td>
                                                                                                <td>
                                                                                                    <%= d.getExpiryDate()
                                                                                                        !=null ?
                                                                                                        d.getExpiryDate()
                                                                                                        : "Same Day" %>
                                                                                                </td>
                                                                                                <td>
                                                                                                    <form
                                                                                                        action="<%= request.getContextPath() %>/recipient/request-food"
                                                                                                        method="POST"
                                                                                                        style="display: flex; gap: 0.25rem;">
                                                                                                        <%-- Unit VI:
                                                                                                            Hidden
                                                                                                            Fields
                                                                                                            Demonstration
                                                                                                            --%>
                                                                                                            <input
                                                                                                                type="hidden"
                                                                                                                name="donationId"
                                                                                                                value="<%= d.getId() %>">
                                                                                                            <input
                                                                                                                type="text"
                                                                                                                name="message"
                                                                                                                placeholder="Optional note"
                                                                                                                class="form-control"
                                                                                                                style="font-size: 0.8rem; padding: 0.25rem 0.5rem; width: 130px;">
                                                                                                            <button
                                                                                                                type="submit"
                                                                                                                class="btn btn-primary btn-sm">Request</button>
                                                                                                    </form>
                                                                                                </td>
                                                                                            </tr>
                                                                                            <% } %>
                                                                                    </tbody>
                                                                                </table>
                                                                            </div>
                                                                            <% } else { %>
                                                                                <p
                                                                                    style="color: var(--gray); padding: 1.5rem 0;">
                                                                                    No available donations at this
                                                                                    moment. Please check back shortly!
                                                                                </p>
                                                                                <% } %>
                                                                    </div>

                                                                    <div class="grid grid-2">
                                                                        <%-- My Sent Requests --%>
                                                                            <div class="card">
                                                                                <div class="card-title">
                                                                                    <span>📋 My Donation Requests</span>
                                                                                </div>
                                                                                <% if (myRequests !=null &&
                                                                                    !myRequests.isEmpty()) { %>
                                                                                    <div class="table-responsive">
                                                                                        <table class="table">
                                                                                            <thead>
                                                                                                <tr>
                                                                                                    <th>Food Item</th>
                                                                                                    <th>Note Sent</th>
                                                                                                    <th>Requested At
                                                                                                    </th>
                                                                                                    <th>Status</th>
                                                                                                </tr>
                                                                                            </thead>
                                                                                            <tbody>
                                                                                                <% for (DonationRequest
                                                                                                    req : myRequests) {
                                                                                                    %>
                                                                                                    <tr>
                                                                                                        <td><strong>
                                                                                                                <%= req.getDonationFoodName()
                                                                                                                    %>
                                                                                                            </strong>
                                                                                                        </td>
                                                                                                        <td>
                                                                                                            <%= req.getMessage()
                                                                                                                !=null ?
                                                                                                                req.getMessage()
                                                                                                                : "-" %>
                                                                                                        </td>
                                                                                                        <td>
                                                                                                            <%= req.getRequestedAt()
                                                                                                                %>
                                                                                                        </td>
                                                                                                        <td><span
                                                                                                                class="badge badge-<%= req.getStatus() %>">
                                                                                                                <%= req.getStatus()
                                                                                                                    %>
                                                                                                            </span></td>
                                                                                                    </tr>
                                                                                                    <% } %>
                                                                                            </tbody>
                                                                                        </table>
                                                                                    </div>
                                                                                    <% } else { %>
                                                                                        <p
                                                                                            style="color: var(--gray); padding: 1.5rem 0;">
                                                                                            You haven't requested any
                                                                                            donations yet.</p>
                                                                                        <% } %>
                                                                            </div>

                                                                            <%-- Notifications --%>
                                                                                <div class="card">
                                                                                    <div class="card-title">
                                                                                        <span>🔔 Status Alerts<%=
                                                                                                (unreadCount !=null &&
                                                                                                unreadCount> 0) ? " (" +
                                                                                                unreadCount + " unread)"
                                                                                                : "" %></span>
                                                                                    </div>
                                                                                    <% if (notifications !=null &&
                                                                                        !notifications.isEmpty()) { %>
                                                                                        <div
                                                                                            style="display: flex; flex-direction: column; gap: 0.75rem;">
                                                                                            <% for (Notification n :
                                                                                                notifications) { %>
                                                                                                <div
                                                                                                    style="padding: 0.75rem; background: #f8fafc; border-radius: 0.5rem; border-left: 3px solid var(--primary);">
                                                                                                    <strong>
                                                                                                        <%= n.getTitle()
                                                                                                            %>
                                                                                                    </strong>
                                                                                                    <p
                                                                                                        style="font-size: 0.85rem; color: #4b5563; margin-top: 0.25rem;">
                                                                                                        <%= n.getMessage()
                                                                                                            %>
                                                                                                    </p>
                                                                                                    <small
                                                                                                        style="color: var(--gray); font-size: 0.75rem;">
                                                                                                        <%= n.getCreatedAt()
                                                                                                            %>
                                                                                                    </small>
                                                                                                </div>
                                                                                                <% } %>
                                                                                        </div>
                                                                                        <% } else { %>
                                                                                            <p
                                                                                                style="color: var(--gray); padding: 1.5rem 0;">
                                                                                                No alerts received yet.
                                                                                            </p>
                                                                                            <% } %>
                                                                                </div>
                                                                    </div>

                                                                    <%@ include file="/jsp/footer.jsp" %>