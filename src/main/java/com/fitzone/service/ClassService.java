package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.NotFoundException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.Booking;
import com.fitzone.model.ClassSession;
import com.fitzone.repository.ClassRepository;
import com.fitzone.repository.MemberRepository;
import com.fitzone.repository.SubscriptionRepository;
import com.fitzone.repository.TrainerRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Requirements R10 (add class), R11 (book class) and R12 (cancel booking). */
public class ClassService {

    public static final int MIN_CAPACITY = 5;
    public static final int MAX_CAPACITY = 30;
    public static final int MIN_DURATION = 30;
    public static final int MAX_DURATION = 120;
    public static final int MAX_DAILY_BOOKINGS = 3;
    public static final int MIN_CANCEL_NOTICE_MINUTES = 120;

    private final ClassRepository classes;
    private final TrainerRepository trainers;
    private final MemberRepository members;
    private final SubscriptionRepository subscriptions;
    private final Clock clock;

    public ClassService(ClassRepository classes, TrainerRepository trainers, MemberRepository members,
                        SubscriptionRepository subscriptions, Clock clock) {
        this.classes = classes;
        this.trainers = trainers;
        this.members = members;
        this.subscriptions = subscriptions;
        this.clock = clock;
    }

    /** R10: Schedule a new group class. */
    public ClassSession addClass(String name, int trainerId, int capacity, int durationMinutes,
                                 LocalDateTime startTime) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Class name is required");
        }
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY) {
            throw new ValidationException("Capacity must be between 5 and 30");
        }
        if (durationMinutes < MIN_DURATION || durationMinutes > MAX_DURATION) {
            throw new ValidationException("Duration must be between 30 and 120 minutes");
        }
        if (startTime == null || !startTime.isAfter(LocalDateTime.now(clock))) {
            throw new ValidationException("Class must start in the future");
        }
        if (trainers.findById(trainerId).isEmpty()) {
            throw new NotFoundException("Trainer not found");
        }
        return classes.saveClass(name.trim(), trainerId, capacity, durationMinutes, startTime);
    }

    /** R11: Book a place in a group class for a member. */
    public Booking bookClass(int memberId, int classId) {
        ClassSession session = classes.findClassById(classId)
                .orElseThrow(() -> new NotFoundException("Class not found"));
        if (members.findById(memberId).isEmpty()) {
            throw new NotFoundException("Member not found");
        }
        if (!session.startTime().isAfter(LocalDateTime.now(clock))) {
            throw new BusinessRuleException("Class has already started");
        }
        LocalDate classDay = session.startTime().toLocalDate();
        if (subscriptions.findActiveOn(memberId, classDay).isEmpty()) {
            throw new BusinessRuleException("Member has no active subscription on the class date");
        }
        if (classes.hasActiveBooking(memberId, classId)) {
            throw new BusinessRuleException("Member already booked this class");
        }
        if (classes.countActiveBookings(classId) >= session.capacity()) {
            throw new BusinessRuleException("Class is full");
        }
        if (classes.countMemberBookingsOn(memberId, classDay) >= MAX_DAILY_BOOKINGS) {
            throw new BusinessRuleException("Daily booking limit (3) reached");
        }
        return classes.saveBooking(memberId, classId);
    }

    /** R12: Cancel a booking at least 2 hours before the class starts. */
    public void cancelBooking(int bookingId) {
        Booking booking = classes.findBookingById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));
        if (booking.cancelled()) {
            throw new BusinessRuleException("Booking is already cancelled");
        }
        ClassSession session = classes.findClassById(booking.classId())
                .orElseThrow(() -> new NotFoundException("Class not found"));
        long minutesLeft = ChronoUnit.MINUTES.between(LocalDateTime.now(clock), session.startTime());
        if (minutesLeft < MIN_CANCEL_NOTICE_MINUTES) {
            throw new BusinessRuleException("Bookings can be cancelled at least 2 hours before the class");
        }
        classes.cancelBooking(bookingId);
    }

    public List<ClassSession> listClasses() {
        return classes.findAllClasses();
    }
}
