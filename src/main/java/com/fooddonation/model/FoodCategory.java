package com.fooddonation.model;

/**
 * Enum representing food categories.
 */
public enum FoodCategory {
    COOKED_FOOD("Cooked Food"),
    RAW_VEGETABLES("Raw Vegetables"),
    FRUITS("Fruits"),
    GRAINS("Grains & Cereals"),
    DAIRY("Dairy Products"),
    BAKERY("Bakery Items"),
    BEVERAGES("Beverages"),
    PACKAGED("Packaged Food"),
    OTHER("Other");

    private final String displayName;

    FoodCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    /**
     * Get all category display names as a String array.
     */
    public static String[] getAllDisplayNames() {
        FoodCategory[] categories = values();
        String[] names = new String[categories.length];
        for (int i = 0; i < categories.length; i++) {
            names[i] = categories[i].getDisplayName();
        }
        return names;
    }

    public static FoodCategory fromString(String category) {
        if (category == null) return OTHER;
        for (FoodCategory fc : values()) {
            if (fc.name().equalsIgnoreCase(category)) return fc;
        }
        return OTHER;
    }
}
