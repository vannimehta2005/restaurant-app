package com.restaurant.restaurantmanagement.Util;

public final class TextUtil {

    private TextUtil() {
    }

    /** Trims the text; returns null when it is null or blank. */
    public static String clean(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** Cuts the text so it fits a VARCHAR(255) column. */
    public static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
