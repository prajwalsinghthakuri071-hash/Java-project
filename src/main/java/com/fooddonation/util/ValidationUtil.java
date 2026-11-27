package com.fooddonation.util;

/**
 * Validation utility class.
 */
public final class ValidationUtil {

    private ValidationUtil() {}

    /**
     * Validate email format.
     */
    public static boolean isValidEmail(String email) {
        if (StringUtil.isEmpty(email)) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    /**
     * Validate phone number.
     */
    public static boolean isValidPhone(String phone) {
        if (StringUtil.isEmpty(phone)) return true; // optional field
        return phone.matches("^[0-9]{10}$");
    }

    /**
     * Validate username.
     */
    public static boolean isValidUsername(String username) {
        if (StringUtil.isEmpty(username)) return false;
        return username.length() >= 3 && username.length() <= 50 &&
               username.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * Validate password strength.
     */
    public static boolean isValidPassword(String password) {
        if (StringUtil.isEmpty(password)) return false;
        return password.length() >= 6;
    }

    /**
     * Safely parse integer from string using Wrapper class.
     */
    public static int parseIntSafely(String value, int defaultValue) {
        if (StringUtil.isEmpty(value)) return defaultValue;
        try {
            // Using Integer wrapper class
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Safely parse boolean.
     */
    public static boolean parseBooleanSafely(String value) {
        if (StringUtil.isEmpty(value)) return false;
        return Boolean.parseBoolean(value.trim());
    }

    /**
     * Validate quantity > 0.
     */
    public static boolean isValidQuantity(int quantity) {
        return quantity > 0;
    }
}
