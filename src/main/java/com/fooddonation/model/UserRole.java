package com.fooddonation.model;

/**
 * Enum representing user roles in the system.
 */
public enum UserRole {
    DONOR("Donor"),
    RECIPIENT("Recipient"),
    ADMIN("Administrator");

    private final String displayName;

    // Constructor for enum
    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Convert string to UserRole safely.
     */
    public static UserRole fromString(String role) {
        if (role == null) return DONOR;
        switch (role.toUpperCase()) {
            case "DONOR":     return DONOR;
            case "RECIPIENT": return RECIPIENT;
            case "ADMIN":     return ADMIN;
            default:          return DONOR;
        }
    }
}
