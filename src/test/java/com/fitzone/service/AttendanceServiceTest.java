package com.fitzone.service;

import com.fitzone.model.Member;
import com.fitzone.model.Subscription;
import com.fitzone.model.SubscriptionStatus;
import com.fitzone.support.TestFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static com.fitzone.support.TestCaseLog.check;
import static com.fitzone.support.TestFixture.NOW;

@DisplayName("AttendanceService")
class AttendanceServiceTest {

    private TestFixture fx;

    @BeforeEach
    void setUp() {
        fx = new TestFixture();
    }

    @AfterEach
    void tearDown() {
        fx.close();
    }

    @Nested
    @DisplayName("R13 - Member check-in")
    class R13CheckIn {

        /**
         * scenario keys: active, member-missing, no-subscription, expired, cancelled, frozen,
         * already-checked-in, checked-in-yesterday, ends-today, ended-yesterday, starts-today,
         * starts-tomorrow, freeze-ends-today, freeze-ends-tomorrow
         */
        private void run(String id, String condition, String scenario, String input, String expected) {
            Member m = fx.member();
            int memberId = m.id();
            switch (scenario) {
                case "active" -> fx.activeSubscription(memberId);
                case "member-missing" -> memberId = 99;
                case "no-subscription" -> { }
                case "expired" -> fx.subscription(memberId, LocalDate.of(2026, 8, 1), LocalDate.of(2026, 11, 20), 90);
                case "cancelled" -> fx.app.subscriptionRepository()
                        .updateStatus(fx.activeSubscription(memberId).id(), SubscriptionStatus.CANCELLED);
                case "frozen" -> freeze(fx.activeSubscription(memberId), LocalDate.of(2026, 11, 28), LocalDate.of(2026, 12, 5));
                case "already-checked-in" -> {
                    fx.activeSubscription(memberId);
                    fx.app.attendanceRepository().save(memberId, NOW.withHour(7));
                }
                case "checked-in-yesterday" -> {
                    fx.activeSubscription(memberId);
                    fx.app.attendanceRepository().save(memberId, NOW.minusDays(1));
                }
                case "ends-today" -> fx.subscription(memberId, LocalDate.of(2026, 11, 2), LocalDate.of(2026, 12, 1), 30);
                case "ended-yesterday" -> fx.subscription(memberId, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), 30);
                case "starts-today" -> fx.subscription(memberId, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), 30);
                case "starts-tomorrow" -> fx.subscription(memberId, LocalDate.of(2026, 12, 2), LocalDate.of(2027, 1, 1), 30);
                case "freeze-ends-today" -> freeze(fx.activeSubscription(memberId), LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 1));
                case "freeze-ends-tomorrow" -> freeze(fx.activeSubscription(memberId), LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 2));
                default -> throw new IllegalArgumentException(scenario);
            }
            int target = memberId;
            check(id, condition, input, expected,
                    () -> "Checked in at " + fx.app.attendance().checkIn(target).checkInTime());
        }

        private void freeze(Subscription s, LocalDate from, LocalDate to) {
            fx.app.subscriptionRepository().updateFreeze(s.id(), from, to, s.endDate());
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R13-EP-01 | Active, not frozen, first visit today | active             | member 1, subscription 2026-11-15..2027-02-14  | Checked in at 2026-12-01T10:00
            R13-EP-02 | Member does not exist (invalid)       | member-missing     | memberId=99                                    | NotFoundException: Member not found
            R13-EP-03 | No subscription at all (invalid)      | no-subscription    | member 1 without subscription                 | BusinessRuleException: Member has no active subscription
            R13-EP-04 | Subscription expired (invalid)        | expired            | subscription ended 2026-11-20                  | BusinessRuleException: Member has no active subscription
            R13-EP-05 | Subscription cancelled (invalid)      | cancelled          | cancelled subscription                         | BusinessRuleException: Member has no active subscription
            R13-EP-06 | Subscription frozen today (invalid)   | frozen             | frozen 2026-11-28 until 2026-12-05             | BusinessRuleException: Subscription is frozen until 2026-12-05
            R13-EP-07 | Already checked in today (invalid)    | already-checked-in | checked in today at 07:00                      | BusinessRuleException: Member already checked in today
            """)
        void equivalencePartitioning(String id, String condition, String scenario, String input, String expected) {
            run(id, condition, scenario, input, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R13-BVA-01 | subscription end = today            | ends-today           | subscription 2026-11-02..2026-12-01 | Checked in at 2026-12-01T10:00
            R13-BVA-02 | subscription end = yesterday        | ended-yesterday      | subscription 2026-11-01..2026-11-30 | BusinessRuleException: Member has no active subscription
            R13-BVA-03 | subscription start = today          | starts-today         | subscription 2026-12-01..2026-12-31 | Checked in at 2026-12-01T10:00
            R13-BVA-04 | subscription start = tomorrow       | starts-tomorrow      | subscription 2026-12-02..2027-01-01 | BusinessRuleException: Member has no active subscription
            R13-BVA-05 | freeze ends today (last frozen day was yesterday) | freeze-ends-today  | frozen 2026-11-20 until 2026-12-01 | Checked in at 2026-12-01T10:00
            R13-BVA-06 | freeze ends tomorrow                | freeze-ends-tomorrow | frozen 2026-11-20 until 2026-12-02  | BusinessRuleException: Subscription is frozen until 2026-12-02
            """)
        void boundaryValues(String id, String condition, String scenario, String input, String expected) {
            run(id, condition, scenario, input, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R13-SC-01 | Executes 'throw' of member check        | member-missing     | memberId=99                      | NotFoundException: Member not found
            R13-SC-02 | Executes 'throw' of subscription lookup | no-subscription    | member without subscription      | BusinessRuleException: Member has no active subscription
            R13-SC-03 | Executes 'throw' of frozen check        | frozen             | frozen until 2026-12-05          | BusinessRuleException: Subscription is frozen until 2026-12-05
            R13-SC-04 | Executes 'throw' of daily visit check   | already-checked-in | checked in today at 07:00        | BusinessRuleException: Member already checked in today
            R13-SC-05 | Executes save and return                | active             | active subscription, no visit    | Checked in at 2026-12-01T10:00
            """)
        void statementCoverage(String id, String condition, String scenario, String input, String expected) {
            run(id, condition, scenario, input, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R13-BC-01 | member missing: TRUE                          | member-missing       | memberId=99                       | NotFoundException: Member not found
            R13-BC-02 | member FALSE; active subscription: FALSE      | cancelled            | cancelled subscription            | BusinessRuleException: Member has no active subscription
            R13-BC-03 | subscription TRUE; frozen today: TRUE         | frozen               | frozen until 2026-12-05           | BusinessRuleException: Subscription is frozen until 2026-12-05
            R13-BC-04 | frozen FALSE; already checked in: TRUE        | already-checked-in   | checked in today at 07:00         | BusinessRuleException: Member already checked in today
            R13-BC-05 | frozen FALSE; already checked in: FALSE       | checked-in-yesterday | last visit was yesterday          | Checked in at 2026-12-01T10:00
            """)
        void branchCoverage(String id, String condition, String scenario, String input, String expected) {
            run(id, condition, scenario, input, expected);
        }
    }
}
