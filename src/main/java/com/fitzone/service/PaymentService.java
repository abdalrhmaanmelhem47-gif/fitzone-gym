package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.NotFoundException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.Subscription;
import com.fitzone.model.SubscriptionStatus;
import com.fitzone.repository.PaymentRepository;
import com.fitzone.repository.SubscriptionRepository;

import java.time.Clock;
import java.time.LocalDate;

/** Requirements R17 (record payment) and R18 (late payment fee). */
public class PaymentService {

    public static final double DAILY_LATE_FEE = 1.0;
    public static final double MAX_LATE_FEE = 15.0;

    private final SubscriptionRepository subscriptions;
    private final PaymentRepository payments;
    private final Clock clock;

    public PaymentService(SubscriptionRepository subscriptions, PaymentRepository payments, Clock clock) {
        this.subscriptions = subscriptions;
        this.payments = payments;
        this.clock = clock;
    }

    /** R17: Record a (partial) payment and return the remaining balance in JD. */
    public double recordPayment(int subscriptionId, double amount) {
        Subscription sub = subscriptions.findById(subscriptionId)
                .orElseThrow(() -> new NotFoundException("Subscription not found"));
        if (sub.status() == SubscriptionStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot pay for a cancelled subscription");
        }
        if (amount <= 0) {
            throw new ValidationException("Payment amount must be greater than 0");
        }
        if (amount > sub.outstandingBalance()) {
            throw new BusinessRuleException("Payment exceeds outstanding balance of "
                    + sub.outstandingBalance() + " JD");
        }
        payments.save(subscriptionId, amount, LocalDate.now(clock));
        double newPaid = Money.round(sub.amountPaid() + amount);
        subscriptions.updateAmountPaid(subscriptionId, newPaid);
        return Money.round(sub.fee() - newPaid);
    }

    /** R18: Late fee is 1 JD per day late, capped at 15 JD. */
    public double calculateLateFee(int daysLate) {
        if (daysLate < 0) {
            throw new ValidationException("Days late cannot be negative");
        }
        if (daysLate == 0) {
            return 0.0;
        }
        double fee = daysLate * DAILY_LATE_FEE;
        if (fee > MAX_LATE_FEE) {
            fee = MAX_LATE_FEE;
        }
        return fee;
    }
}
