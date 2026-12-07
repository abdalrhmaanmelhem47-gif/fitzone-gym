package com.fitzone.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/** Typed access to the values typed into an {@link ActionForm}. */
public final class FormValues {

    private final Map<String, String> values;

    FormValues(Map<String, String> values) {
        this.values = values;
    }

    public String text(String field) {
        return values.get(field);
    }

    public int integer(String field) {
        return Integer.parseInt(values.get(field).trim());
    }

    public double decimal(String field) {
        return Double.parseDouble(values.get(field).trim());
    }

    public boolean flag(String field) {
        return Boolean.parseBoolean(values.get(field));
    }

    public LocalDate date(String field) {
        return LocalDate.parse(values.get(field).trim());
    }

    public LocalDateTime dateTime(String field) {
        return LocalDateTime.parse(values.get(field).trim().replace(' ', 'T'));
    }
}
