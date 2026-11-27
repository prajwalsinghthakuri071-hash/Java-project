package com.fooddonation.exception;

/**
 * Exception for authentication failures.
 */
public class AuthenticationException extends FoodDonationException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message, "AUTH_ERROR");
    }
}
