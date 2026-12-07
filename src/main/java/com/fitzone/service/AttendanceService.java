package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.NotFoundException;
import com.fitzone.model.Attendance;
import com.fitzone.model.Subscription;
import com.fitzone.repository.AttendanceRepository;
import com.fitzone.repository.MemberRepository;
import com.fitzone.repository.SubscriptionRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Requirement R13 (member check-in at the gym entrance). */
public class AttendanceService {

    private final MemberRepository members;
    private final SubscriptionRepository subscriptions;
    private final AttendanceRepository attendance;
    private final Clock clock;

    public AttendanceService(MemberRepository members, SubscriptionRepository subscriptions,
                             AttendanceRepository attendance, Clock clock) {
        this.members = members;
        this.subscriptions = subscriptions;
        this.attendance = attendance;
        this.clock = clock;
    }

    /** R13: Record a member's visit; allowed once per day with a valid, non-frozen subscription. */
    public Attendance checkIn(int memberId) {
        if (members.findById(memberId).isEmpty()) {
            throw new NotFoundException("Member not found");
        }
        LocalDate today = LocalDate.now(clock);
        Subscription sub = subscriptions.findActiveOn(memberId, today)
                .orElseThrow(() -> new BusinessRuleException("Member has no active subscription"));
        if (sub.isFrozenOn(today)) {
            throw new BusinessRuleException("Subscription is frozen until " + sub.freezeEnd());
        }
        if (attendance.existsOn(memberId, today)) {
            throw new BusinessRuleException("Member already checked in today");
        }
        return attendance.save(memberId, LocalDateTime.now(clock));
    }
}
