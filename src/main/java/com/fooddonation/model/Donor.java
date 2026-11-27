package com.fooddonation.model;

import com.fooddonation.interfaces.Donatable;
import java.sql.Timestamp;

/**
 * Donor class - extends User abstract class and implements Donatable interface.
 */
public class Donor extends User implements Donatable {

    private static final long serialVersionUID = 2L;
    private int totalDonations;

    /**
     * Default constructor - calls super() implicitly.
     */
    public Donor() {
        super(UserRole.DONOR);
        this.totalDonations = 0;
    }

    /**
     * Parameterized constructor using super().
     */
    public Donor(String username, String password, String email, String fullName) {
        super(username, password, email, fullName, UserRole.DONOR);
        this.totalDonations = 0;
    }

    /**
     * Full constructor.
     */
    public Donor(int id, String username, String password, String email, String phone,
                 String fullName, String address, String organizationName,
                 Timestamp createdAt, boolean active) {
        super(id, username, password, email, phone, fullName, address,
              UserRole.DONOR, organizationName, createdAt, active);
        this.totalDonations = 0;
    }

    // ========== Abstract method implementations ==========

    @Override
    public String getDashboardPath() {
        return "/donor/dashboard";
    }

    @Override
    public String getWelcomeMessage() {
        return "Welcome, " + getFullName() + "! Thank you for your generous donations.";
    }

    // ========== Donatable interface implementation ==========

    @Override
    public boolean canDonate() {
        return isActive();
    }

    @Override
    public String getDonorType() {
        if (getOrganizationName() != null && !getOrganizationName().isEmpty()) {
            return "Organization (" + getOrganizationName() + ")";
        }
        return "Individual";
    }

    // ========== Donor-specific methods ==========

    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }

    public void incrementDonations() { this.totalDonations++; }

    /**
     * Override toString to include donor-specific info.
     */
    @Override
    public String toString() {
        return "Donor{" + super.toString() +
                ", totalDonations=" + totalDonations +
                ", donorType=" + getDonorType() +
                '}';
    }
}
