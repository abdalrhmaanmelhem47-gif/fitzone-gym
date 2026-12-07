package com.fitzone;

import com.fitzone.model.Member;
import com.fitzone.model.PromoCode;
import com.fitzone.model.Role;
import com.fitzone.model.Subscription;
import com.fitzone.model.Trainer;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Fills an empty database with demo data so the application can be shown immediately. */
public final class DemoDataSeeder {

    private DemoDataSeeder() {
    }

    public static void seedIfEmpty(AppContext app) {
        if (!app.members().listMembers().isEmpty()) {
            return;
        }
        app.auth().createUser("admin", "Admin@123", Role.ADMIN);
        app.auth().createUser("reception", "Front@2026", Role.RECEPTIONIST);

        LocalDate today = LocalDate.now();
        app.promoCodeRepository().save(new PromoCode("FIT10", 10, 50, today.plusMonths(3)));
        app.promoCodeRepository().save(new PromoCode("STUDENT25", 25, 100, today.plusMonths(6)));
        app.promoCodeRepository().save(new PromoCode("SUMMER15", 15, 30, today.minusMonths(2)));

        Trainer omar = app.trainers().addTrainer("Omar Haddad", 8, 25, "Strength & Conditioning");
        Trainer lina = app.trainers().addTrainer("Lina Nasser", 5, 20, "Yoga & Pilates");
        app.trainers().addTrainer("Khaled Odeh", 12, 35, "CrossFit");

        Member ahmad = app.members().registerMember("Ahmad Saleh", 22, "0791234567", "ahmad@just.edu.jo");
        Member sara = app.members().registerMember("Sara Khalil", 28, "0781234567", "sara@gmail.com");
        app.members().registerMember("Yousef Ali", 35, "0771234567", "yousef@outlook.com");

        Subscription s1 = app.subscriptions().createSubscription(ahmad.id(), 6, true, today);
        app.payments().recordPayment(s1.id(), 100);
        Subscription s2 = app.subscriptions().createSubscription(sara.id(), 3, false, today);
        app.payments().recordPayment(s2.id(), 90);

        LocalDateTime tomorrowMorning = today.plusDays(1).atTime(9, 0);
        app.classes().addClass("Morning Yoga", lina.id(), 15, 60, tomorrowMorning);
        app.classes().addClass("HIIT Blast", omar.id(), 20, 45, tomorrowMorning.plusHours(9));
    }
}
