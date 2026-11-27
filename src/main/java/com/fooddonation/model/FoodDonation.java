package com.fooddonation.model;

import com.fooddonation.interfaces.Trackable;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * FoodDonation model with Builder pattern (static inner class).
 */
public class FoodDonation implements Trackable, Serializable {

    private static final long serialVersionUID = 5L;

    private int id;
    private int donorId;
    private String donorName; // transient display field
    private String foodName;
    private FoodCategory category;
    private int quantity;
    private String unit;
    private String description;
    private Date expiryDate;
    private String pickupAddress;
    private String pickupTime;
    private DonationStatus status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    /**
     * Default constructor initializing status and timestamps.
     */
    public FoodDonation() {
        this.status = DonationStatus.AVAILABLE;
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.updatedAt = this.createdAt;
    }

    /**
     * Constructor used by the Builder.
     */
    private FoodDonation(Builder builder) {
        this.id = builder.id;
        this.donorId = builder.donorId;
        this.foodName = builder.foodName;
        this.category = builder.category;
        this.quantity = builder.quantity;
        this.unit = builder.unit;
        this.description = builder.description;
        this.expiryDate = builder.expiryDate;
        this.pickupAddress = builder.pickupAddress;
        this.pickupTime = builder.pickupTime;
        this.status = builder.status;
        this.createdAt = new Timestamp(System.currentTimeMillis());
        this.updatedAt = this.createdAt;
    }

    // ========== Trackable interface implementation ==========

    @Override
    public String getTrackingId() {
        return "DON-" + String.format("%05d", id);
    }

    @Override
    public String getCurrentStatus() {
        return status.getDisplayName();
    }

    @Override
    public Timestamp getLastUpdated() {
        return updatedAt;
    }

    // ========== Getters and Setters ==========

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public FoodCategory getCategory() { return category; }
    public void setCategory(FoodCategory category) { this.category = category; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public String getPickupTime() { return pickupTime; }
    public void setPickupTime(String pickupTime) { this.pickupTime = pickupTime; }

    public DonationStatus getStatus() { return status; }
    public void setStatus(DonationStatus status) {
        this.status = status;
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Check if donation is expired.
     */
    public boolean isExpired() {
        if (expiryDate == null) return false;
        return expiryDate.before(new Date(System.currentTimeMillis()));
    }

    @Override
    public String toString() {
        return "FoodDonation{" +
                "id=" + id +
                ", foodName='" + foodName + '\'' +
                ", category=" + category +
                ", quantity=" + quantity + " " + unit +
                ", status=" + status +
                ", trackingId=" + getTrackingId() +
                '}';
    }

    // ==========================================================
    // Static Nested Class: Builder Pattern
    // ==========================================================
    public static class Builder {
        private int id;
        private int donorId;
        private String foodName;
        private FoodCategory category = FoodCategory.OTHER;
        private int quantity;
        private String unit = "KG";
        private String description;
        private Date expiryDate;
        private String pickupAddress;
        private String pickupTime;
        private DonationStatus status = DonationStatus.AVAILABLE;

        public Builder(String foodName, int donorId) {
            this.foodName = foodName;
            this.donorId = donorId;
        }

        public Builder id(int id)                       { this.id = id; return this; }
        public Builder category(FoodCategory category)   { this.category = category; return this; }
        public Builder quantity(int quantity)             { this.quantity = quantity; return this; }
        public Builder unit(String unit)                 { this.unit = unit; return this; }
        public Builder description(String description)   { this.description = description; return this; }
        public Builder expiryDate(Date expiryDate)       { this.expiryDate = expiryDate; return this; }
        public Builder pickupAddress(String address)     { this.pickupAddress = address; return this; }
        public Builder pickupTime(String time)           { this.pickupTime = time; return this; }
        public Builder status(DonationStatus status)     { this.status = status; return this; }

        /**
         * Build the FoodDonation object.
         */
        public FoodDonation build() {
            return new FoodDonation(this);
        }
    }
}
