package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.NotFoundException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.PromoCode;
import com.fitzone.repository.PromoCodeRepository;

import java.time.Clock;
import java.time.LocalDate;

/** Requirements R5 (subscription fee) and R16 (promo codes). */
public class PricingService {

    public static final double MONTHLY_PRICE = 30.0;
    public static final int MIN_MONTHS = 1;
    public static final int MAX_MONTHS = 12;
    public static final int LONG_TERM_MONTHS = 6;
    public static final double LONG_TERM_DISCOUNT = 0.10;
    public static final double STUDENT_DISCOUNT = 0.20;

    private final PromoCodeRepository promoCodes;
    private final Clock clock;

    public PricingService(PromoCodeRepository promoCodes, Clock clock) {
        this.promoCodes = promoCodes;
        this.clock = clock;
    }

    /** R5: Calculate the fee of a subscription in JD. */
    public double calculateFee(int months, boolean isStudent) {
        if (months < MIN_MONTHS || months > MAX_MONTHS) {
            throw new ValidationException("Months must be between 1 and 12");
        }
        double fee = months * MONTHLY_PRICE;
        if (months >= LONG_TERM_MONTHS) {
            fee = fee * (1 - LONG_TERM_DISCOUNT);
        }
        if (isStudent) {
            fee = fee * (1 - STUDENT_DISCOUNT);
        }
        return Money.round(fee);
    }

    /** R16: Apply a promo code to an amount and return the discounted amount. */
    public double applyPromoCode(String code, double amount) {
        if (amount <= 0) {
            throw new ValidationException("Amount must be greater than 0");
        }
        PromoCode promo = promoCodes.findByCode(code == null ? "" : code.trim())
                .orElseThrow(() -> new NotFoundException("Promo code not found"));
        if (LocalDate.now(clock).isAfter(promo.expiryDate())) {
            throw new BusinessRuleException("Promo code has expired");
        }
        if (amount < promo.minAmount()) {
            throw new BusinessRuleException("Minimum amount for this code is " + promo.minAmount() + " JD");
        }
        return Money.round(amount * (100 - promo.discountPercent()) / 100.0);
    }
}
