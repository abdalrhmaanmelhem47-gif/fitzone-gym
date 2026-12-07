package com.fitzone.support;

/** Small helpers that keep the CSV test tables readable. */
public final class Inputs {

    private Inputs() {
    }

    /** Expands the short form {@code "A*50"} into a string of 50 'A' characters; other values are unchanged. */
    public static String expand(String value) {
        if (value != null && value.matches(".\\*\\d+")) {
            return value.substring(0, 1).repeat(Integer.parseInt(value.substring(2)));
        }
        return value;
    }

    /** Shows a value for the report: null, quoted text, or a long text summarised by its length. */
    public static String show(String value) {
        if (value == null) {
            return "null";
        }
        if (value.length() > 20) {
            return "\"" + value.substring(0, 6) + "…\" (" + value.length() + " chars)";
        }
        return "\"" + value + "\"";
    }
}
