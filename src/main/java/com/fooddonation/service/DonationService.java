package com.fooddonation.service;

import com.fooddonation.dao.DonationDAO;
import com.fooddonation.dao.DonationRequestDAO;
import com.fooddonation.exception.*;
import com.fooddonation.factory.DAOFactory;
import com.fooddonation.model.*;
import com.fooddonation.util.ValidationUtil;

import java.sql.Date;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for donation operations.
 */
public class DonationService {

    private final DonationDAO donationDAO;
    private final DonationRequestDAO requestDAO;
    private final NotificationService notificationService;

    public DonationService() {
        this.donationDAO = DAOFactory.getDonationDAO();
        this.requestDAO = DAOFactory.getDonationRequestDAO();
        this.notificationService = new NotificationService();
    }

    /**
     * Create a new donation.
     */
    public FoodDonation createDonation(int donorId, String foodName, String category,
                                        int quantity, String unit, String description,
                                        String expiryDateStr, String pickupAddress, String pickupTime)
            throws FoodDonationException {

        // Validate
        if (foodName == null || foodName.trim().isEmpty()) {
            throw new InvalidDonationException("foodName", "Food name is required");
        }
        if (!ValidationUtil.isValidQuantity(quantity)) {
            throw new InvalidDonationException("quantity", "Quantity must be greater than 0");
        }
        if (pickupAddress == null || pickupAddress.trim().isEmpty()) {
            throw new InvalidDonationException("pickupAddress", "Pickup address is required");
        }

        // Build donation using Builder pattern
        FoodDonation.Builder builder = new FoodDonation.Builder(foodName.trim(), donorId)
                .category(FoodCategory.fromString(category))
                .quantity(quantity)
                .unit(unit != null ? unit : "KG")
                .description(description)
                .pickupAddress(pickupAddress.trim())
                .pickupTime(pickupTime);

        // Parse expiry date
        if (expiryDateStr != null && !expiryDateStr.trim().isEmpty()) {
            try {
                builder.expiryDate(Date.valueOf(expiryDateStr.trim()));
            } catch (IllegalArgumentException e) {
                throw new InvalidDonationException("expiryDate", "Invalid date format. Use YYYY-MM-DD");
            }
        }

        FoodDonation donation = builder.build();
        donationDAO.insert(donation);

        return donation;
    }

    /**
     * Get available donations for recipients.
     */
    public List<FoodDonation> getAvailableDonations() throws FoodDonationException {
        return donationDAO.findAvailable();
    }

    /**
     * Get donations by donor.
     */
    public List<FoodDonation> getDonationsByDonor(int donorId) throws FoodDonationException {
        return donationDAO.findByDonorId(donorId);
    }

    /**
     * Get all donations.
     */
    public List<FoodDonation> getAllDonations() throws FoodDonationException {
        return donationDAO.findAll();
    }

    /**
     * Get donation by ID.
     */
    public FoodDonation getDonationById(int id) throws FoodDonationException {
        FoodDonation donation = donationDAO.findById(id);
        if (donation == null) {
            throw new FoodDonationException("Donation not found with ID: " + id);
        }
        return donation;
    }

    /**
     * Request a donation (recipient requests food).
     */
    public DonationRequest requestDonation(int donationId, int recipientId, String message)
            throws FoodDonationException {

        FoodDonation donation = getDonationById(donationId);
        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new FoodDonationException("This donation is no longer available.");
        }

        DonationRequest request = new DonationRequest(donationId, recipientId, message);
        requestDAO.insert(request);

        // Send notification to donor using threads
        notificationService.notifyAsync(donation.getDonorId(),
                "New Request", "Someone has requested your donation: " + donation.getFoodName());

        return request;
    }

    /**
     * Approve a donation request.
     */
    public void approveRequest(int requestId) throws FoodDonationException {
        DonationRequest request = requestDAO.findById(requestId);
        if (request == null) {
            throw new FoodDonationException("Request not found");
        }

        request.setStatus("APPROVED");
        requestDAO.update(request);

        // Update donation status
        donationDAO.updateStatus(request.getDonationId(), DonationStatus.RESERVED);

        // Notify recipient
        notificationService.notifyAsync(request.getRecipientId(),
                "Request Approved", "Your food request has been approved!");
    }

    /**
     * Reject a donation request.
     */
    public void rejectRequest(int requestId) throws FoodDonationException {
        DonationRequest request = requestDAO.findById(requestId);
        if (request == null) {
            throw new FoodDonationException("Request not found");
        }

        request.setStatus("REJECTED");
        requestDAO.update(request);

        notificationService.notifyAsync(request.getRecipientId(),
                "Request Rejected", "Sorry, your food request was not approved.");
    }

    /**
     * Get requests for a donation (for donor to see who requested).
     */
    public List<DonationRequest> getRequestsForDonation(int donationId) throws FoodDonationException {
        return requestDAO.findByDonationId(donationId);
    }

    /**
     * Get requests by recipient.
     */
    public List<DonationRequest> getRequestsByRecipient(int recipientId) throws FoodDonationException {
        return requestDAO.findByRecipientId(recipientId);
    }

    /**
     * Sort donations by quantity (descending).
     */
    public List<FoodDonation> sortByQuantityDesc(List<FoodDonation> donations) {
        // Using anonymous inner class
        Collections.sort(donations, new Comparator<FoodDonation>() {
            @Override
            public int compare(FoodDonation d1, FoodDonation d2) {
                return Integer.compare(d2.getQuantity(), d1.getQuantity());
            }
        });
        return donations;
    }

    /**
     * Group donations by category.
     */
    public Map<FoodCategory, List<FoodDonation>> groupByCategory(List<FoodDonation> donations) {
        Map<FoodCategory, List<FoodDonation>> grouped = new HashMap<>();

        for (FoodDonation donation : donations) {
            FoodCategory cat = donation.getCategory();
            if (!grouped.containsKey(cat)) {
                grouped.put(cat, new ArrayList<>());
            }
            grouped.get(cat).add(donation);
        }
        return grouped;
    }

    /**
     * Count donations by status.
     */
    public int countByStatus(DonationStatus status) throws FoodDonationException {
        return donationDAO.countByStatus(status);
    }

    /**
     * Count total donations.
     */
    public int countAll() throws FoodDonationException {
        return donationDAO.countAll();
    }

    /**
     * Cancel a donation.
     */
    public void cancelDonation(int donationId) throws FoodDonationException {
        donationDAO.updateStatus(donationId, DonationStatus.CANCELLED);
    }
}
