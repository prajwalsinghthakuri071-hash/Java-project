package com.fooddonation.service;

import com.fooddonation.dao.DonationDAO;
import com.fooddonation.dao.UserDAO;
import com.fooddonation.exception.FoodDonationException;
import com.fooddonation.factory.DAOFactory;
import com.fooddonation.model.*;

import java.util.*;

/**
 * Service for generating reports.
 */
public class ReportService {

    private final DonationDAO donationDAO;
    private final UserDAO userDAO;

    public ReportService() {
        this.donationDAO = DAOFactory.getDonationDAO();
        this.userDAO = DAOFactory.getUserDAO();
    }

    /**
     * Generate a summary report using StringBuilder.
     */
    public String generateSummaryReport() throws FoodDonationException {
        StringBuilder report = new StringBuilder(); // StringBuilder

        report.append("=== FOOD DONATION PLATFORM - SUMMARY REPORT ===\n");
        report.append("Generated: ").append(new Date().toString()).append("\n\n");

        // User statistics
        int donorCount = userDAO.countByRole(UserRole.DONOR);
        int recipientCount = userDAO.countByRole(UserRole.RECIPIENT);
        report.append("--- USER STATISTICS ---\n");
        report.append("Total Donors: ").append(donorCount).append("\n");
        report.append("Total Recipients: ").append(recipientCount).append("\n\n");

        // Donation statistics
        int totalDonations = donationDAO.countAll();
        int available = donationDAO.countByStatus(DonationStatus.AVAILABLE);
        int reserved = donationDAO.countByStatus(DonationStatus.RESERVED);
        int collected = donationDAO.countByStatus(DonationStatus.COLLECTED);
        int expired = donationDAO.countByStatus(DonationStatus.EXPIRED);

        report.append("--- DONATION STATISTICS ---\n");
        report.append("Total Donations: ").append(totalDonations).append("\n");
        report.append("Available: ").append(available).append("\n");
        report.append("Reserved: ").append(reserved).append("\n");
        report.append("Collected: ").append(collected).append("\n");
        report.append("Expired: ").append(expired).append("\n\n");

        return report.toString();
    }

    /**
     * Get statistics as a Map.
     */
    public Map<String, Integer> getStatistics() throws FoodDonationException {
        // Using LinkedHashMap to maintain insertion order
        Map<String, Integer> stats = new LinkedHashMap<>();

        stats.put("totalDonors", userDAO.countByRole(UserRole.DONOR));
        stats.put("totalRecipients", userDAO.countByRole(UserRole.RECIPIENT));
        stats.put("totalDonations", donationDAO.countAll());
        stats.put("availableDonations", donationDAO.countByStatus(DonationStatus.AVAILABLE));
        stats.put("reservedDonations", donationDAO.countByStatus(DonationStatus.RESERVED));
        stats.put("collectedDonations", donationDAO.countByStatus(DonationStatus.COLLECTED));
        stats.put("expiredDonations", donationDAO.countByStatus(DonationStatus.EXPIRED));

        return stats;
    }

    /**
     * Get donation distribution by category.
     */
    public Map<String, Integer> getCategoryDistribution() throws FoodDonationException {
        List<FoodDonation> allDonations = donationDAO.findAll();
        Map<String, Integer> distribution = new TreeMap<>(); // SortedMap (TreeMap)

        for (FoodDonation donation : allDonations) {
            String categoryName = donation.getCategory().getDisplayName();
            // Using Wrapper class Integer
            Integer count = distribution.getOrDefault(categoryName, Integer.valueOf(0));
            distribution.put(categoryName, count + 1);
        }

        return distribution;
    }

    /**
     * Get recent donations.
     */
    public List<FoodDonation> getRecentDonations(int limit) throws FoodDonationException {
        List<FoodDonation> all = donationDAO.findAll();

        // Return sublist
        if (all.size() <= limit) return all;
        return new ArrayList<>(all.subList(0, limit));
    }
}
