package com.fooddonation.servlet;

import com.fooddonation.exception.FoodDonationException;
import com.fooddonation.exception.InvalidDonationException;
import com.fooddonation.model.*;
import com.fooddonation.service.DonationService;
import com.fooddonation.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Add Donation Servlet - handles creating new food donations.
 */
@SuppressWarnings("serial")
public class AddDonationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private transient DonationService donationService;

    @Override
    public void init() throws ServletException {
        donationService = new DonationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Pass food categories to JSP
        request.setAttribute("categories", FoodCategory.values());
        request.getRequestDispatcher("/jsp/add-donation.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        String foodName = request.getParameter("foodName");
        String category = request.getParameter("category");
        String quantityStr = request.getParameter("quantity");
        String unit = request.getParameter("unit");
        String description = request.getParameter("description");
        String expiryDate = request.getParameter("expiryDate");
        String pickupAddress = request.getParameter("pickupAddress");
        String pickupTime = request.getParameter("pickupTime");

        try {
            // Parse quantity using Wrapper class
            int quantity = ValidationUtil.parseIntSafely(quantityStr, 0);

            FoodDonation donation = donationService.createDonation(
                    user.getId(), foodName, category, quantity, unit,
                    description, expiryDate, pickupAddress, pickupTime);

            session.setAttribute("successMessage",
                    "Donation '" + donation.getFoodName() + "' created successfully! " +
                    "Tracking ID: " + donation.getTrackingId());

            response.sendRedirect(request.getContextPath() + "/donor/dashboard");

        } catch (InvalidDonationException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("categories", FoodCategory.values());
            request.getRequestDispatcher("/jsp/add-donation.jsp").forward(request, response);
        } catch (FoodDonationException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("categories", FoodCategory.values());
            request.getRequestDispatcher("/jsp/add-donation.jsp").forward(request, response);
        }
    }
}
