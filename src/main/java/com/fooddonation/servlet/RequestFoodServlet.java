package com.fooddonation.servlet;

import com.fooddonation.model.User;
import com.fooddonation.service.DonationService;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Request Food Servlet - handles food donation requests from recipients.
 */
@SuppressWarnings("serial")
public class RequestFoodServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private transient DonationService donationService;

    @Override
    public void init() throws ServletException {
        donationService = new DonationService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        String donationIdStr = request.getParameter("donationId");
        String message = request.getParameter("message");

        try {
            int donationId = Integer.parseInt(donationIdStr);
            donationService.requestDonation(donationId, user.getId(), message);

            session.setAttribute("successMessage", "Your request has been submitted successfully!");
        } catch (NumberFormatException e) {
            session.setAttribute("errorMessage", "Invalid donation ID.");
        } catch (Exception e) {
            session.setAttribute("errorMessage", "Error: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/recipient/dashboard");
    }
}
