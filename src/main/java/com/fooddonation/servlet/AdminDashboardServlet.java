package com.fooddonation.servlet;

import com.fooddonation.model.*;
import com.fooddonation.service.*;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Admin Dashboard Servlet.
 */
@SuppressWarnings("serial")
public class AdminDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private transient UserService userService;
    private transient DonationService donationService;
    private transient ReportService reportService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
        donationService = new DonationService();
        reportService = new ReportService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Get statistics
            Map<String, Integer> stats = reportService.getStatistics();
            request.setAttribute("stats", stats);

            // Get all users
            List<User> allUsers = userService.getAllUsers();
            request.setAttribute("allUsers", allUsers);

            // Get all donations
            List<FoodDonation> allDonations = donationService.getAllDonations();
            request.setAttribute("allDonations", allDonations);

            // Get active session count from ServletContext
            Integer activeSessions = (Integer) getServletContext().getAttribute("activeSessions");
            request.setAttribute("activeSessions", activeSessions != null ? activeSessions : 0);

            // Handle user status toggle
            String toggleUserId = request.getParameter("toggleUser");
            if (toggleUserId != null) {
                userService.toggleUserStatus(Integer.parseInt(toggleUserId));
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            }

            // Handle donation cancellation
            String cancelDonationId = request.getParameter("cancelDonation");
            if (cancelDonationId != null) {
                donationService.cancelDonation(Integer.parseInt(cancelDonationId));
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            }

        } catch (Exception e) {
            request.setAttribute("error", "Error: " + e.getMessage());
        }

        request.getRequestDispatcher("/jsp/admin-dashboard.jsp").forward(request, response);
    }
}
