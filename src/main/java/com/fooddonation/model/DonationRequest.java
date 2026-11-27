package com.fooddonation.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * DonationRequest model - represents a recipient's request for a donation.
 */
public class DonationRequest implements Serializable {

    private static final long serialVersionUID = 6L;

    private int id;
    private int donationId;
    private int recipientId;
    private String recipientName; // display field
    private String donationFoodName; // display field
    private String message;
    private String status; // PENDING, APPROVED, REJECTED
    private Timestamp requestedAt;
    private Timestamp respondedAt;

    public DonationRequest() {
        this.status = "PENDING";
        this.requestedAt = new Timestamp(System.currentTimeMillis());
    }

    public DonationRequest(int donationId, int recipientId, String message) {
        this();
        this.donationId = donationId;
        this.recipientId = recipientId;
        this.message = message;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDonationId() { return donationId; }
    public void setDonationId(int donationId) { this.donationId = donationId; }

    public int getRecipientId() { return recipientId; }
    public void setRecipientId(int recipientId) { this.recipientId = recipientId; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getDonationFoodName() { return donationFoodName; }
    public void setDonationFoodName(String donationFoodName) { this.donationFoodName = donationFoodName; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Timestamp requestedAt) { this.requestedAt = requestedAt; }

    public Timestamp getRespondedAt() { return respondedAt; }
    public void setRespondedAt(Timestamp respondedAt) { this.respondedAt = respondedAt; }

    /**
     * Check if request is still pending.
     */
    public boolean isPending() {
        return "PENDING".equals(this.status);
    }

    @Override
    public String toString() {
        return "DonationRequest{id=" + id +
                ", donationId=" + donationId +
                ", recipientId=" + recipientId +
                ", status='" + status + '\'' + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DonationRequest)) return false;
        DonationRequest other = (DonationRequest) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
