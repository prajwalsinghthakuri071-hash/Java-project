package com.fooddonation.servlet;

import com.fooddonation.model.*;
import com.fooddonation.service.DonationService;
import com.fooddonation.service.NotificationService;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Recipient Dashboard Servlet.
 */
@SuppressWarnings("serial")
public class RecipientDashboardServlet extends HttpServlet {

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
            // Get available donations
            List<FoodDonation> availableDonations = donationService.getAvailableDonations();
            request.setAttribute("availableDonations", availableDonations);

            // Get recipient's requests
            List<DonationRequest> myRequests = donationService.getRequestsByRecipient(user.getId());
            request.setAttribute("myRequests", myRequests);

            // Get notifications
            List<Notification> notifications = notificationService.getUserNotifications(user.getId());
            request.setAttribute("notifications", notifications);
            request.setAttribute("unreadCount", notificationService.getUnreadCount(user.getId()));

        } catch (Exception e) {
            request.setAttribute("error", "Error loading dashboard: " + e.getMessage());
        }

        request.getRequestDispatcher("/jsp/recipient-dashboard.jsp").forward(request, response);
    }
}
