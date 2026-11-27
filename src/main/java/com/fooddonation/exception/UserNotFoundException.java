package com.fooddonation.exception;

/**
 * Exception when user is not found.
 */
public class UserNotFoundException extends FoodDonationException {

    private static final long serialVersionUID = 1L;

    public UserNotFoundException(String username) {
        super("User not found: " + username, "USER_NOT_FOUND");
    }

    public UserNotFoundException(int userId) {
        super("User not found with ID: " + userId, "USER_NOT_FOUND");
    }
}
