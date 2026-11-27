package com.fooddonation.util;

/**
 * String utility class.
 */
public final class StringUtil {

    // Private constructor - utility class cannot be instantiated
    private StringUtil() {}

    /**
     * Check if a string is null or empty.
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Capitalize the first letter of a string.
     */
    public static String capitalize(String str) {
        if (isEmpty(str)) return str;
        char[] chars = str.toCharArray(); // String to char array
        chars[0] = Character.toUpperCase(chars[0]);
        return new String(chars); // char array to String
    }

    /**
     * Truncate a string to a maximum length with ellipsis.
     */
    public static String truncate(String str, int maxLength) {
        if (isEmpty(str) || str.length() <= maxLength) return str;
        StringBuilder sb = new StringBuilder(maxLength + 3);
        sb.append(str, 0, maxLength);
        sb.append("...");
        return sb.toString();
    }

    /**
     * Convert a string to a URL-safe slug.
     */
    public static String toSlug(String str) {
        if (isEmpty(str)) return "";
        return str.toLowerCase()
                  .replaceAll("[^a-z0-9\\s-]", "")
                  .replaceAll("\\s+", "-")
                  .replaceAll("-+", "-")
                  .replaceAll("^-|-$", "");
    }

    /**
     * Mask email for privacy display.
     */
    public static String maskEmail(String email) {
        if (isEmpty(email) || !email.contains("@")) return email;
        int atIndex = email.indexOf('@');
        if (atIndex <= 2) return email;

        StringBuilder masked = new StringBuilder();
        masked.append(email.charAt(0));
        for (int i = 1; i < atIndex - 1; i++) {
            masked.append('*');
        }
        masked.append(email.substring(atIndex - 1));
        return masked.toString();
    }

    /**
     * Convert string to byte array and back (round-trip).
     */
    public static String toByteArrayAndBack(String str) {
        if (isEmpty(str)) return str;
        byte[] bytes = str.getBytes(); // String to byte array
        return new String(bytes);      // byte array to String
    }

    /**
     * Generate a summary string from a template using StringBuffer.
     */
    public static String formatSummary(String template, String... values) {
        StringBuffer buffer = new StringBuffer(template); // StringBuffer (thread-safe)
        for (int i = 0; i < values.length; i++) {
            String placeholder = "{" + i + "}";
            int idx = buffer.indexOf(placeholder);
            while (idx != -1) {
                buffer.replace(idx, idx + placeholder.length(), values[i]);
                idx = buffer.indexOf(placeholder, idx + values[i].length());
            }
        }
        return buffer.toString();
    }

    /**
     * Compare two strings with multiple comparison methods.
     */
    public static int compareStrings(String s1, String s2) {
        if (s1 == null && s2 == null) return 0;
        if (s1 == null) return -1;
        if (s2 == null) return 1;

        // Using compareTo (lexicographic comparison)
        return s1.compareToIgnoreCase(s2);
    }
}
