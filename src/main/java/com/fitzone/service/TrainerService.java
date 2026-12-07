package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.NotFoundException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.PersonalSession;
import com.fitzone.model.Trainer;
import com.fitzone.repository.MemberRepository;
import com.fitzone.repository.SubscriptionRepository;
import com.fitzone.repository.TrainerRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Requirements R14 (add trainer) and R15 (book personal training). */
public class TrainerService {

    public static final int MIN_NAME_LENGTH = 3;
    public static final int MAX_NAME_LENGTH = 50;
    public static final int MIN_EXPERIENCE = 0;
    public static final int MAX_EXPERIENCE = 40;
    public static final double MIN_RATE = 10.0;
    public static final double MAX_RATE = 100.0;
    public static final int MIN_SESSION_HOURS = 1;
    public static final int MAX_SESSION_HOURS = 3;
    public static final double LONG_SESSION_DISCOUNT = 0.10;

    private final TrainerRepository trainers;
    private final MemberRepository members;
    private final SubscriptionRepository subscriptions;
    private final Clock clock;

    public TrainerService(TrainerRepository trainers, MemberRepository members,
                          SubscriptionRepository subscriptions, Clock clock) {
        this.trainers = trainers;
        this.members = members;
        this.subscriptions = subscriptions;
        this.clock = clock;
    }

    /** R14: Add a trainer to the gym staff. */
    public Trainer addTrainer(String name, int experienceYears, double hourlyRate, String specialty) {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.length() < MIN_NAME_LENGTH || cleanName.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Trainer name must be 3-50 characters");
        }
        if (experienceYears < MIN_EXPERIENCE || experienceYears > MAX_EXPERIENCE) {
            throw new ValidationException("Experience must be between 0 and 40 years");
        }
        if (hourlyRate < MIN_RATE || hourlyRate > MAX_RATE) {
            throw new ValidationException("Hourly rate must be between 10 and 100 JD");
        }
        if (specialty == null || specialty.isBlank()) {
            throw new ValidationException("Specialty is required");
        }
        return trainers.save(cleanName, experienceYears, hourlyRate, specialty.trim());
    }

    /** R15: Book a 1-3 hour personal training session; 3-hour sessions get 10% off. */
    public PersonalSession bookPersonalSession(int memberId, int trainerId, int hours) {
        if (hours < MIN_SESSION_HOURS || hours > MAX_SESSION_HOURS) {
            throw new ValidationException("Session length must be between 1 and 3 hours");
        }
        Trainer trainer = trainers.findById(trainerId)
                .orElseThrow(() -> new NotFoundException("Trainer not found"));
        if (members.findById(memberId).isEmpty()) {
            throw new NotFoundException("Member not found");
        }
        if (subscriptions.findActiveOn(memberId, LocalDate.now(clock)).isEmpty()) {
            throw new BusinessRuleException("Member has no active subscription");
        }
        double cost = trainer.hourlyRate() * hours;
        if (hours == MAX_SESSION_HOURS) {
            cost = cost * (1 - LONG_SESSION_DISCOUNT);
        }
        return trainers.savePersonalSession(memberId, trainerId, hours, Money.round(cost));
    }

    public List<Trainer> listTrainers() {
        return trainers.findAll();
    }
}
