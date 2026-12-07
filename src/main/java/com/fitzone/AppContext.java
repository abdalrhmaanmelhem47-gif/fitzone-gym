package com.fitzone;

import com.fitzone.db.Database;
import com.fitzone.repository.AttendanceRepository;
import com.fitzone.repository.ClassRepository;
import com.fitzone.repository.MemberRepository;
import com.fitzone.repository.PaymentRepository;
import com.fitzone.repository.PromoCodeRepository;
import com.fitzone.repository.SubscriptionRepository;
import com.fitzone.repository.TrainerRepository;
import com.fitzone.repository.UserRepository;
import com.fitzone.service.AttendanceService;
import com.fitzone.service.AuthService;
import com.fitzone.service.ClassService;
import com.fitzone.service.MemberService;
import com.fitzone.service.PaymentService;
import com.fitzone.service.PricingService;
import com.fitzone.service.ReportService;
import com.fitzone.service.SubscriptionService;
import com.fitzone.service.TrainerService;

import java.time.Clock;

/**
 * Composition root: builds every repository and service once and wires them together.
 * The same wiring is used by the UI (file database, system clock) and by the tests
 * (in-memory database, fixed clock).
 */
public final class AppContext implements AutoCloseable {

    private final Database database;
    private final AuthService authService;
    private final MemberService memberService;
    private final PricingService pricingService;
    private final SubscriptionService subscriptionService;
    private final ClassService classService;
    private final AttendanceService attendanceService;
    private final TrainerService trainerService;
    private final PaymentService paymentService;
    private final ReportService reportService;
    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TrainerRepository trainerRepository;
    private final ClassRepository classRepository;
    private final AttendanceRepository attendanceRepository;
    private final PaymentRepository paymentRepository;
    private final PromoCodeRepository promoCodeRepository;

    public AppContext(Database database, Clock clock) {
        this.database = database;
        UserRepository users = new UserRepository(database);
        MemberRepository members = new MemberRepository(database);
        SubscriptionRepository subs = new SubscriptionRepository(database);
        TrainerRepository trainers = new TrainerRepository(database);
        ClassRepository classes = new ClassRepository(database);
        AttendanceRepository attendance = new AttendanceRepository(database);
        PaymentRepository payments = new PaymentRepository(database);
        this.userRepository = users;
        this.memberRepository = members;
        this.subscriptionRepository = subs;
        this.trainerRepository = trainers;
        this.classRepository = classes;
        this.attendanceRepository = attendance;
        this.paymentRepository = payments;
        this.promoCodeRepository = new PromoCodeRepository(database);

        authService = new AuthService(users);
        memberService = new MemberService(members);
        pricingService = new PricingService(promoCodeRepository, clock);
        subscriptionService = new SubscriptionService(members, subs, pricingService, clock);
        classService = new ClassService(classes, trainers, members, subs, clock);
        attendanceService = new AttendanceService(members, subs, attendance, clock);
        trainerService = new TrainerService(trainers, members, subs, clock);
        paymentService = new PaymentService(subs, payments, clock);
        reportService = new ReportService(payments, clock);
    }

    public AuthService auth() { return authService; }
    public MemberService members() { return memberService; }
    public PricingService pricing() { return pricingService; }
    public SubscriptionService subscriptions() { return subscriptionService; }
    public ClassService classes() { return classService; }
    public AttendanceService attendance() { return attendanceService; }
    public TrainerService trainers() { return trainerService; }
    public PaymentService payments() { return paymentService; }
    public ReportService reports() { return reportService; }
    public UserRepository userRepository() { return userRepository; }
    public MemberRepository memberRepository() { return memberRepository; }
    public SubscriptionRepository subscriptionRepository() { return subscriptionRepository; }
    public TrainerRepository trainerRepository() { return trainerRepository; }
    public ClassRepository classRepository() { return classRepository; }
    public AttendanceRepository attendanceRepository() { return attendanceRepository; }
    public PaymentRepository paymentRepository() { return paymentRepository; }
    public PromoCodeRepository promoCodeRepository() { return promoCodeRepository; }

    @Override
    public void close() {
        database.close();
    }
}
