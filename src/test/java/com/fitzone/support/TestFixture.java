package com.fitzone.support;

import com.fitzone.AppContext;
import com.fitzone.db.Database;
import com.fitzone.model.ClassSession;
import com.fitzone.model.Member;
import com.fitzone.model.Subscription;
import com.fitzone.model.Trainer;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Fresh application on an in-memory SQLite database with a frozen clock.
 * "Today" in every test is Tuesday 2026-12-01 at 10:00, so date rules are repeatable.
 */
public final class TestFixture implements AutoCloseable {

    public static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);
    public static final LocalDate TODAY = NOW.toLocalDate();

    public final AppContext app;

    public TestFixture() {
        this(NOW);
    }

    public TestFixture(LocalDateTime now) {
        Clock clock = Clock.fixed(now.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        this.app = new AppContext(Database.inMemory(), clock);
    }

    public Member member(String name, String email) {
        return app.memberRepository().save(name, 25, "0791234567", email);
    }

    public Member member() {
        return member("Omar Ali", "omar@mail.com");
    }

    /** Subscription written straight to the database (no business rules applied). */
    public Subscription subscription(int memberId, LocalDate start, LocalDate end, double fee) {
        return app.subscriptionRepository().save(memberId, start, end, fee);
    }

    /** Active subscription covering today: 2026-11-15 .. 2027-02-14, fee 90 JD. */
    public Subscription activeSubscription(int memberId) {
        return subscription(memberId, LocalDate.of(2026, 11, 15), LocalDate.of(2027, 2, 14), 90.0);
    }

    public Trainer trainer() {
        return app.trainerRepository().save("Lina Nasser", 5, 20.0, "Yoga");
    }

    public ClassSession classAt(int trainerId, int capacity, LocalDateTime start) {
        return app.classRepository().saveClass("Morning Yoga", trainerId, capacity, 60, start);
    }

    @Override
    public void close() {
        app.close();
    }
}
