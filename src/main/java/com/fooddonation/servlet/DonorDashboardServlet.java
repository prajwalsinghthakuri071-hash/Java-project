package com.fooddonation.servlet;

import com.fooddonation.model.*;
import com.fooddonation.service.DonationService;
import com.fooddonation.service.NotificationService;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Donor Dashboard Servlet.
 */
@SuppressWarnings("serial")
public class DonorDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private transient DonationService donationService;
    private transient NotificationService notificationService;

    @Override
    public void init() throws ServletException {
        donationService = new DonationService();
        notificationService = new NotificationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        try {
            // Get donor's donations
            List<FoodDonation> myDonations = donationService.getDonationsByDonor(user.getId());
            request.setAttribute("myDonations", myDonations);

            // Get pending requests for donor's donations
            int totalRequests = 0;
            for (FoodDonation donation : myDonations) {
                List<DonationRequest> requests = donationService.getRequestsForDonation(donation.getId());
                totalRequests += requests.size();
            }
            request.setAttribute("totalRequests", totalRequests);

            // Get notifications
            List<Notification> notifications = notificationService.getUserNotifications(user.getId());
            request.setAttribute("notifications", notifications);
            request.setAttribute("unreadCount", notificationService.getUnreadCount(user.getId()));

            // Handle action parameter (approve/reject request)
            String action = request.getParameter("action");
            String requestId = request.getParameter("requestId");
            if (action != null && requestId != null) {
                int reqId = Integer.parseInt(requestId);
                if ("approve".equals(action)) {
                    donationService.approveRequest(reqId);
                } else if ("reject".equals(action)) {
                    donationService.rejectRequest(reqId);
                }
                response.sendRedirect(request.getContextPath() + "/donor/dashboard");
                return;
            }

            // View requests for a specific donation
            String donationIdStr = request.getParameter("viewRequests");
            if (donationIdStr != null) {
                int donationId = Integer.parseInt(donationIdStr);
                List<DonationRequest> donationRequests = donationService.getRequestsForDonation(donationId);
                request.setAttribute("donationRequests", donationRequests);
                request.setAttribute("selectedDonationId", donationId);
            }

        } catch (Exception e) {
            request.setAttribute("error", "Error loading dashboard: " + e.getMessage());
        }

        request.getRequestDispatcher("/jsp/donor-dashboard.jsp").forward(request, response);
    }
}
