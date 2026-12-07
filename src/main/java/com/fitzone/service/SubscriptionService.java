package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.NotFoundException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.Subscription;
import com.fitzone.model.SubscriptionStatus;
import com.fitzone.repository.MemberRepository;
import com.fitzone.repository.SubscriptionRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Requirements R6 (create), R7 (renew), R8 (freeze) and R9 (cancel with refund). */
public class SubscriptionService {

    public static final int MAX_START_AHEAD_DAYS = 30;
    public static final int RENEWAL_WINDOW_DAYS = 7;
    public static final int MIN_FREEZE_DAYS = 7;
    public static final int MAX_FREEZE_DAYS = 30;
    public static final int FULL_REFUND_DAYS = 7;
    public static final int HALF_REFUND_DAYS = 30;

    private final MemberRepository members;
    private final SubscriptionRepository subscriptions;
    private final PricingService pricing;
    private final Clock clock;

    public SubscriptionService(MemberRepository members, SubscriptionRepository subscriptions,
                               PricingService pricing, Clock clock) {
        this.members = members;
        this.subscriptions = subscriptions;
        this.pricing = pricing;
        this.clock = clock;
    }

    /** R6: Create a subscription for a member. */
    public Subscription createSubscription(int memberId, int months, boolean isStudent, LocalDate startDate) {
        if (members.findById(memberId).isEmpty()) {
            throw new NotFoundException("Member not found");
        }
        LocalDate today = LocalDate.now(clock);
        if (startDate == null || startDate.isBefore(today)) {
            throw new ValidationException("Start date cannot be in the past");
        }
        if (startDate.isAfter(today.plusDays(MAX_START_AHEAD_DAYS))) {
            throw new ValidationException("Start date must be within 30 days from today");
        }
        if (hasCurrentSubscription(memberId, today)) {
            throw new BusinessRuleException("Member already has an active subscription");
        }
        double fee = pricing.calculateFee(months, isStudent);
        LocalDate endDate = startDate.plusMonths(months).minusDays(1);
        return subscriptions.save(memberId, startDate, endDate, fee);
    }

    /** R7: Renew a subscription that expires within 7 days (or has already expired). */
    public Subscription renewSubscription(int subscriptionId, int months) {
        Subscription sub = findSubscription(subscriptionId);
        if (sub.status() == SubscriptionStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot renew a cancelled subscription");
        }
        LocalDate today = LocalDate.now(clock);
        long daysLeft = ChronoUnit.DAYS.between(today, sub.endDate());
        if (daysLeft > RENEWAL_WINDOW_DAYS) {
            throw new BusinessRuleException("Renewal is allowed only within 7 days before expiry");
        }
        double extraFee = pricing.calculateFee(months, false);
        LocalDate newStart = sub.endDate().isBefore(today) ? today : sub.endDate().plusDays(1);
        LocalDate newEnd = newStart.plusMonths(months).minusDays(1);
        double newFee = Money.round(sub.fee() + extraFee);
        subscriptions.updateEndDate(subscriptionId, newEnd, newFee);
        return findSubscription(subscriptionId);
    }

    /** R8: Freeze an active subscription once for 7-30 days; the end date moves forward. */
    public Subscription freezeSubscription(int subscriptionId, int days) {
        Subscription sub = findSubscription(subscriptionId);
        if (days < MIN_FREEZE_DAYS || days > MAX_FREEZE_DAYS) {
            throw new ValidationException("Freeze period must be between 7 and 30 days");
        }
        LocalDate today = LocalDate.now(clock);
        if (!sub.isActiveOn(today)) {
            throw new BusinessRuleException("Only an active subscription can be frozen");
        }
        if (sub.hasBeenFrozen()) {
            throw new BusinessRuleException("A subscription can be frozen only once");
        }
        subscriptions.updateFreeze(subscriptionId, today, today.plusDays(days), sub.endDate().plusDays(days));
        return findSubscription(subscriptionId);
    }

    /** R9: Cancel a subscription and return the refund amount in JD. */
    public double cancelSubscription(int subscriptionId) {
        Subscription sub = findSubscription(subscriptionId);
        if (sub.status() == SubscriptionStatus.CANCELLED) {
            throw new BusinessRuleException("Subscription is already cancelled");
        }
        long daysUsed = ChronoUnit.DAYS.between(sub.startDate(), LocalDate.now(clock));
        double refund;
        if (daysUsed <= FULL_REFUND_DAYS) {
            refund = sub.amountPaid();
        } else if (daysUsed <= HALF_REFUND_DAYS) {
            refund = sub.amountPaid() * 0.5;
        } else {
            refund = 0;
        }
        subscriptions.updateStatus(subscriptionId, SubscriptionStatus.CANCELLED);
        return Money.round(refund);
    }

    public Subscription findSubscription(int subscriptionId) {
        return subscriptions.findById(subscriptionId)
                .orElseThrow(() -> new NotFoundException("Subscription not found"));
    }

    public List<Subscription> listSubscriptions() {
        return subscriptions.findAll();
    }

    private boolean hasCurrentSubscription(int memberId, LocalDate today) {
        return subscriptions.findByMember(memberId).stream()
                .anyMatch(s -> s.status() == SubscriptionStatus.ACTIVE && !s.endDate().isBefore(today));
    }
}
