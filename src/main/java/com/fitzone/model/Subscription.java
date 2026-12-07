package com.fitzone.model;

import java.time.LocalDate;

public record Subscription(int id, int memberId, LocalDate startDate, LocalDate endDate,
                           double fee, double amountPaid, SubscriptionStatus status,
                           LocalDate freezeStart, LocalDate freezeEnd) {

    public boolean isActiveOn(LocalDate day) {
        return status == SubscriptionStatus.ACTIVE
                && !day.isBefore(startDate)
                && !day.isAfter(endDate);
    }

    public boolean isFrozenOn(LocalDate day) {
        return freezeStart != null
                && !day.isBefore(freezeStart)
                && day.isBefore(freezeEnd);
    }

    public boolean hasBeenFrozen() {
        return freezeStart != null;
    }

    public double outstandingBalance() {
        return Math.round((fee - amountPaid) * 100.0) / 100.0;
    }
}
