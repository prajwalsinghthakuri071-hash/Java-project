package com.fooddonation.exception;

/**
 * Base exception for the Food Donation Platform.
 */
public class FoodDonationException extends Exception {

    private static final long serialVersionUID = 1L;
    private final String errorCode;

    public FoodDonationException(String message) {
        super(message);
        this.errorCode = "GENERAL_ERROR";
    }

    public FoodDonationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public FoodDonationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "GENERAL_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
