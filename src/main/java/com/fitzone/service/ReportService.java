package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.Payment;
import com.fitzone.repository.PaymentRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

/** Requirement R20 (monthly revenue report). */
public class ReportService {

    public static final int FIRST_YEAR = 2020;

    private final PaymentRepository payments;
    private final Clock clock;

    public ReportService(PaymentRepository payments, Clock clock) {
        this.payments = payments;
        this.clock = clock;
    }

    /** R20: Total revenue (JD) collected in a given month. */
    public double monthlyRevenue(int year, int month) {
        if (month < 1 || month > 12) {
            throw new ValidationException("Month must be between 1 and 12");
        }
        LocalDate today = LocalDate.now(clock);
        if (year < FIRST_YEAR || year > today.getYear()) {
            throw new ValidationException("Year must be between 2020 and the current year");
        }
        if (YearMonth.of(year, month).isAfter(YearMonth.from(today))) {
            throw new BusinessRuleException("Cannot generate a report for a future month");
        }
        double total = 0;
        for (Payment p : payments.findByMonth(year, month)) {
            total += p.amount();
        }
        return Money.round(total);
    }
}
