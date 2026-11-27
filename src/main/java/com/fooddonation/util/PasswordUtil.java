package com.fooddonation.util;

/**
 * Password utility for simple hashing.
 */
public final class PasswordUtil {

    private PasswordUtil() {}

    /**
     * Simple hash for demo purposes (in production, use BCrypt).
     * For this academic project, we store plain text for simplicity.
     */
    public static String hashPassword(String password) {
        // In a real app, use BCrypt/Argon2. For this project, plain storage.
        return password;
    }

    /**
     * Verify password.
     */
    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        if (plainPassword == null || storedPassword == null) return false;
        return plainPassword.equals(storedPassword);
    }
}
