package com.fooddonation.exception;

/**
 * Exception for duplicate user registration.
 */
public class DuplicateUserException extends FoodDonationException {

    private static final long serialVersionUID = 1L;

    public DuplicateUserException(String username) {
        super("User already exists with username: " + username, "DUPLICATE_USER");
    }
}
