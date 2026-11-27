package com.fooddonation.model;

/**
 * Enum representing donation status.
 */
public enum DonationStatus {
    AVAILABLE("Available", "success"),
    RESERVED("Reserved", "warning"),
    COLLECTED("Collected", "info"),
    EXPIRED("Expired", "danger"),
    CANCELLED("Cancelled", "secondary");

    private final String displayName;
    private final String badgeClass; // CSS class for UI

    DonationStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() { return displayName; }
    public String getBadgeClass()  { return badgeClass; }

    public static DonationStatus fromString(String status) {
        if (status == null) return AVAILABLE;
        for (DonationStatus ds : values()) {
            if (ds.name().equalsIgnoreCase(status)) return ds;
        }
        return AVAILABLE;
    }
}
