package com.fooddonation.exception;

/**
 * Exception for invalid donation data.
 */
public class InvalidDonationException extends FoodDonationException {

    private static final long serialVersionUID = 1L;

    public InvalidDonationException(String message) {
        super(message, "INVALID_DONATION");
    }

    public InvalidDonationException(String fieldName, String reason) {
        super("Invalid donation: " + fieldName + " - " + reason, "INVALID_DONATION");
    }
}
