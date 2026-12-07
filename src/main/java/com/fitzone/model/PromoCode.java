package com.fitzone.model;

import java.time.LocalDate;

public record PromoCode(String code, int discountPercent, double minAmount, LocalDate expiryDate) {
}
