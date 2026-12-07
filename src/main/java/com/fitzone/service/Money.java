package com.fitzone.service;

/** Helper for currency values (Jordanian Dinar, 2 decimals). */
final class Money {
    private Money() {
    }

    static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
