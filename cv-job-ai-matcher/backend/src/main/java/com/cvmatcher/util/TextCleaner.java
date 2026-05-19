package com.cvmatcher.util;

public final class TextCleaner {

    private TextCleaner() {
    }

    public static String clean(String text) {
        if (text == null) {
            return "";
        }

        return text
                .replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    public static boolean isBlank(String text) {
        return clean(text).isEmpty();
    }

    public static String preview(String text, int maxLength) {
        if (maxLength <= 0) {
            return "";
        }

        String cleaned = clean(text);

        if (cleaned.length() <= maxLength) {
            return cleaned;
        }

        return cleaned.substring(0, maxLength) + "...";
    }

    public static String limit(String text, int maxLength) {
        if (maxLength <= 0) {
            return "";
        }

        String cleaned = clean(text);

        if (cleaned.length() <= maxLength) {
            return cleaned;
        }

        return cleaned.substring(0, maxLength);
    }
}