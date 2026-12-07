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

@DisplayName("SubscriptionService")
class SubscriptionServiceTest {

    private static final int MISSING_ID = 99;
    private TestFixture fx;

    @BeforeEach
    void setUp() {
        fx = new TestFixture();
    }

    @AfterEach
    void tearDown() {
        fx.close();
    }

    // =====================================================================================
    @Nested
    @DisplayName("R6 - Create a subscription")
    class R6CreateSubscription {

        @BeforeEach
        void members() {
            fx.member("Omar Ali", "omar@mail.com");                         // ID 1: no subscription
            Member busy = fx.member("Busy Member", "busy@mail.com");        // ID 2: active subscription
            fx.activeSubscription(busy.id());
            Member old = fx.member("Old Member", "old@mail.com");           // ID 3: expired subscription
            fx.subscription(old.id(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 6, 30), 150);
            Member quit = fx.member("Quit Member", "quit@mail.com");        // ID 4: cancelled subscription
            fx.app.subscriptionRepository().updateStatus(fx.activeSubscription(quit.id()).id(),
                    SubscriptionStatus.CANCELLED);
        }

        private void run(String id, String condition, int memberId, int months, boolean student,
                         LocalDate start, String expected) {
            String input = "memberId=" + memberId + ", months=" + months + ", student=" + student + ", start=" + start;
            check(id, condition, input, expected, () -> {
                Subscription s = fx.app.subscriptions().createSubscription(memberId, months, student, start);
                return "Created: " + s.startDate() + " to " + s.endDate() + ", fee " + s.fee() + " JD";
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R6-EP-01 | Valid member, start today                    | 1  | 3 | false | 2026-12-01 | Created: 2026-12-01 to 2027-02-28, fee 90.0 JD
            R6-EP-02 | Valid member, future start, student          | 1  | 6 | true  | 2026-12-15 | Created: 2026-12-15 to 2027-06-14, fee 129.6 JD
            R6-EP-03 | Member does not exist (invalid)              | 99 | 3 | false | 2026-12-01 | NotFoundException: Member not found
            R6-EP-04 | Start date in the past (invalid)             | 1  | 3 | false | 2026-11-20 | ValidationException: Start date cannot be in the past
            R6-EP-05 | Start date > 30 days ahead (invalid)         | 1  | 3 | false | 2027-02-01 | ValidationException: Start date must be within 30 days from today
            R6-EP-06 | Member already has active subscription      | 2  | 3 | false | 2026-12-01 | BusinessRuleException: Member already has an active subscription
            R6-EP-07 | Months outside 1-12 (invalid)                | 1  | 0 | false | 2026-12-01 | ValidationException: Months must be between 1 and 12
            """)
        void equivalencePartitioning(String id, String condition, int memberId, int months, boolean student,
                                     LocalDate start, String expected) {
            run(id, condition, memberId, months, student, start, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R6-BVA-01 | start = today - 1 (yesterday)   | 1 | 1 | false | 2026-11-30 | ValidationException: Start date cannot be in the past
            R6-BVA-02 | start = today                   | 1 | 1 | false | 2026-12-01 | Created: 2026-12-01 to 2026-12-31, fee 30.0 JD
            R6-BVA-03 | start = today + 30 (max)        | 1 | 1 | false | 2026-12-31 | Created: 2026-12-31 to 2027-01-30, fee 30.0 JD
            R6-BVA-04 | start = today + 31 (max + 1)    | 1 | 1 | false | 2027-01-01 | ValidationException: Start date must be within 30 days from today
            """)
        void boundaryValues(String id, String condition, int memberId, int months, boolean student,
                            LocalDate start, String expected) {
            run(id, condition, memberId, months, student, start, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R6-SC-01 | Executes 'throw' of member check       | 50 | 3 | false | 2026-12-01 | NotFoundException: Member not found
            R6-SC-02 | Executes 'throw' of past date check    | 1  | 3 | false | 2026-10-01 | ValidationException: Start date cannot be in the past
            R6-SC-03 | Executes 'throw' of 30-day check       | 1  | 3 | false | 2027-03-01 | ValidationException: Start date must be within 30 days from today
            R6-SC-04 | Executes 'throw' of active check       | 2  | 3 | false | 2026-12-01 | BusinessRuleException: Member already has an active subscription
            R6-SC-05 | Executes fee, end date, save, return   | 1  | 2 | false | 2026-12-05 | Created: 2026-12-05 to 2027-02-04, fee 60.0 JD
            """)
        void statementCoverage(String id, String condition, int memberId, int months, boolean student,
                               LocalDate start, String expected) {
            run(id, condition, memberId, months, student, start, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R6-BC-01 | member missing: TRUE                                  | 77 | 3 | false |            | NotFoundException: Member not found
            R6-BC-02 | member FALSE; start == null: TRUE                     | 1  | 3 | false |            | ValidationException: Start date cannot be in the past
            R6-BC-03 | start == null FALSE; isBefore(today): TRUE           | 1  | 3 | false | 2026-11-01 | ValidationException: Start date cannot be in the past
            R6-BC-04 | isBefore FALSE; after today + 30: TRUE                | 1  | 3 | false | 2027-01-15 | ValidationException: Start date must be within 30 days from today
            R6-BC-05 | after FALSE; has current subscription: TRUE           | 2  | 3 | false | 2026-12-01 | BusinessRuleException: Member already has an active subscription
            R6-BC-06 | has current FALSE (member has none)                   | 1  | 1 | true  | 2026-12-01 | Created: 2026-12-01 to 2026-12-31, fee 24.0 JD
            R6-BC-07 | has current FALSE (only an expired subscription)      | 3  | 1 | false | 2026-12-01 | Created: 2026-12-01 to 2026-12-31, fee 30.0 JD
            R6-BC-08 | has current FALSE (only a cancelled subscription)     | 4  | 1 | false | 2026-12-01 | Created: 2026-12-01 to 2026-12-31, fee 30.0 JD
            """)
        void branchCoverage(String id, String condition, int memberId, int months, boolean student,
                            LocalDate start, String expected) {
            run(id, condition, memberId, months, student, start, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R7 - Renew a subscription")
    class R7RenewSubscription {

        /** @param endDate end date of the existing subscription, or "none" for a missing ID */
        private void run(String id, String condition, String endDate, SubscriptionStatus status, int months,
                         String expected) {
            int subId = MISSING_ID;
            if (!"none".equals(endDate)) {
                Member m = fx.member();
                subId = fx.subscription(m.id(), LocalDate.of(2026, 9, 1), LocalDate.parse(endDate), 90).id();
                fx.app.subscriptionRepository().updateStatus(subId, status);
            }
            int target = subId;
            String input = ("none".equals(endDate) ? "subscriptionId=99 (missing)"
                    : "current end=" + endDate + " (" + status + ")") + ", months=" + months;
            check(id, condition, input, expected, () -> {
                Subscription s = fx.app.subscriptions().renewSubscription(target, months);
                return "Renewed until " + s.endDate() + ", total fee " + s.fee() + " JD";
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R7-EP-01 | Expires within 7 days                  | 2026-12-06 | ACTIVE    | 1  | Renewed until 2027-01-06, total fee 120.0 JD
            R7-EP-02 | Expires in more than 7 days (invalid)  | 2026-12-21 | ACTIVE    | 1  | BusinessRuleException: Renewal is allowed only within 7 days before expiry
            R7-EP-03 | Already expired                        | 2026-11-20 | ACTIVE    | 1  | Renewed until 2026-12-31, total fee 120.0 JD
            R7-EP-04 | Cancelled subscription (invalid)       | 2026-12-06 | CANCELLED | 1  | BusinessRuleException: Cannot renew a cancelled subscription
            R7-EP-05 | Subscription does not exist (invalid)  | none       | ACTIVE    | 1  | NotFoundException: Subscription not found
            R7-EP-06 | Months outside 1-12 (invalid)          | 2026-12-06 | ACTIVE    | 13 | ValidationException: Months must be between 1 and 12
            """)
        void equivalencePartitioning(String id, String condition, String end, SubscriptionStatus status, int months,
                                     String expected) {
            run(id, condition, end, status, months, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R7-BVA-01 | days left = 8 (window + 1)          | 2026-12-09 | ACTIVE | 1 | BusinessRuleException: Renewal is allowed only within 7 days before expiry
            R7-BVA-02 | days left = 7 (window limit)        | 2026-12-08 | ACTIVE | 1 | Renewed until 2027-01-08, total fee 120.0 JD
            R7-BVA-03 | days left = 0 (expires today)       | 2026-12-01 | ACTIVE | 1 | Renewed until 2027-01-01, total fee 120.0 JD
            R7-BVA-04 | days left = -1 (expired yesterday)  | 2026-11-30 | ACTIVE | 1 | Renewed until 2026-12-31, total fee 120.0 JD
            """)
        void boundaryValues(String id, String condition, String end, SubscriptionStatus status, int months,
                            String expected) {
            run(id, condition, end, status, months, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R7-SC-01 | Executes 'throw' of subscription lookup | none       | ACTIVE    | 1 | NotFoundException: Subscription not found
            R7-SC-02 | Executes 'throw' of cancelled check     | 2026-12-03 | CANCELLED | 1 | BusinessRuleException: Cannot renew a cancelled subscription
            R7-SC-03 | Executes 'throw' of 7-day window check  | 2027-01-31 | ACTIVE    | 1 | BusinessRuleException: Renewal is allowed only within 7 days before expiry
            R7-SC-04 | Executes renewal statements and return  | 2026-12-03 | ACTIVE    | 2 | Renewed until 2027-02-03, total fee 150.0 JD
            """)
        void statementCoverage(String id, String condition, String end, SubscriptionStatus status, int months,
                               String expected) {
            run(id, condition, end, status, months, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R7-BC-01 | subscription found: FALSE                       | none       | ACTIVE    | 1 | NotFoundException: Subscription not found
            R7-BC-02 | found TRUE; cancelled: TRUE                     | 2026-12-03 | CANCELLED | 1 | BusinessRuleException: Cannot renew a cancelled subscription
            R7-BC-03 | cancelled FALSE; daysLeft > 7: TRUE             | 2026-12-20 | ACTIVE    | 1 | BusinessRuleException: Renewal is allowed only within 7 days before expiry
            R7-BC-04 | daysLeft > 7 FALSE; already expired: TRUE       | 2026-11-25 | ACTIVE    | 1 | Renewed until 2026-12-31, total fee 120.0 JD
            R7-BC-05 | daysLeft > 7 FALSE; already expired: FALSE      | 2026-12-05 | ACTIVE    | 3 | Renewed until 2027-03-05, total fee 180.0 JD
            """)
        void branchCoverage(String id, String condition, String end, SubscriptionStatus status, int months,
                            String expected) {
            run(id, condition, end, status, months, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R8 - Freeze a subscription")
    class R8FreezeSubscription {

        /** scenario: active | expired | cancelled | frozen-before | none */
        private void run(String id, String condition, String scenario, int days, String expected) {
            int subId = MISSING_ID;
            if (!"none".equals(scenario)) {
                Member m = fx.member();
                Subscription s = "expired".equals(scenario)
                        ? fx.subscription(m.id(), LocalDate.of(2026, 8, 1), LocalDate.of(2026, 11, 20), 90)
                        : fx.activeSubscription(m.id()); // 2026-11-15 .. 2027-02-14
                subId = s.id();
                if ("cancelled".equals(scenario)) {
                    fx.app.subscriptionRepository().updateStatus(subId, SubscriptionStatus.CANCELLED);
                }
                if ("frozen-before".equals(scenario)) {
                    fx.app.subscriptionRepository().updateFreeze(subId, LocalDate.of(2026, 11, 16),
                            LocalDate.of(2026, 11, 23), LocalDate.of(2027, 2, 21));
                }
            }
            int target = subId;
            String input = "subscription=" + scenario + ("active".equals(scenario) ? " (ends 2027-02-14)" : "")
                    + ", days=" + days;
            check(id, condition, input, expected, () -> {
                Subscription s = fx.app.subscriptions().freezeSubscription(target, days);
                return "Frozen until " + s.freezeEnd() + ", new end date " + s.endDate();
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R8-EP-01 | Active subscription, 7 <= days <= 30   | active        | 14 | Frozen until 2026-12-15, new end date 2027-02-28
            R8-EP-02 | days < 7 (invalid)                     | active        | 3  | ValidationException: Freeze period must be between 7 and 30 days
            R8-EP-03 | days > 30 (invalid)                    | active        | 45 | ValidationException: Freeze period must be between 7 and 30 days
            R8-EP-04 | Subscription expired (invalid)         | expired       | 14 | BusinessRuleException: Only an active subscription can be frozen
            R8-EP-05 | Already frozen once (invalid)          | frozen-before | 14 | BusinessRuleException: A subscription can be frozen only once
            R8-EP-06 | Subscription does not exist (invalid)  | none          | 14 | NotFoundException: Subscription not found
            """)
        void equivalencePartitioning(String id, String condition, String scenario, int days, String expected) {
            run(id, condition, scenario, days, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R8-BVA-01 | days = 6 (min - 1)  | active | 6  | ValidationException: Freeze period must be between 7 and 30 days
            R8-BVA-02 | days = 7 (min)      | active | 7  | Frozen until 2026-12-08, new end date 2027-02-21
            R8-BVA-03 | days = 30 (max)     | active | 30 | Frozen until 2026-12-31, new end date 2027-03-16
            R8-BVA-04 | days = 31 (max + 1) | active | 31 | ValidationException: Freeze period must be between 7 and 30 days
            """)
        void boundaryValues(String id, String condition, String scenario, int days, String expected) {
            run(id, condition, scenario, days, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R8-SC-01 | Executes 'throw' of subscription lookup | none          | 10 | NotFoundException: Subscription not found
            R8-SC-02 | Executes 'throw' of days check          | active        | 2  | ValidationException: Freeze period must be between 7 and 30 days
            R8-SC-03 | Executes 'throw' of active check        | expired       | 10 | BusinessRuleException: Only an active subscription can be frozen
            R8-SC-04 | Executes 'throw' of frozen-once check   | frozen-before | 10 | BusinessRuleException: A subscription can be frozen only once
            R8-SC-05 | Executes freeze update and return       | active        | 10 | Frozen until 2026-12-11, new end date 2027-02-24
            """)
        void statementCoverage(String id, String condition, String scenario, int days, String expected) {
            run(id, condition, scenario, days, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R8-BC-01 | subscription found: FALSE                    | none          | 10 | NotFoundException: Subscription not found
            R8-BC-02 | found TRUE; days < 7: TRUE                   | active        | 5  | ValidationException: Freeze period must be between 7 and 30 days
            R8-BC-03 | days < 7 FALSE; days > 30: TRUE              | active        | 40 | ValidationException: Freeze period must be between 7 and 30 days
            R8-BC-04 | days valid; not active (cancelled): TRUE     | cancelled     | 10 | BusinessRuleException: Only an active subscription can be frozen
            R8-BC-05 | active TRUE; frozen before: TRUE             | frozen-before | 10 | BusinessRuleException: A subscription can be frozen only once
            R8-BC-06 | active TRUE; frozen before: FALSE            | active        | 20 | Frozen until 2026-12-21, new end date 2027-03-06
            """)
        void branchCoverage(String id, String condition, String scenario, int days, String expected) {
            run(id, condition, scenario, days, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R9 - Cancel a subscription with refund")
    class R9CancelSubscription {

        /** scenario: start date of a fully-paid 90 JD subscription, "cancelled" or "none" */
        private void run(String id, String condition, String scenario, String expected) {
            int subId = MISSING_ID;
            String input = "subscriptionId=99 (missing)";
            if (!"none".equals(scenario)) {
                Member m = fx.member();
                LocalDate start = "cancelled".equals(scenario) ? LocalDate.of(2026, 11, 28) : LocalDate.parse(scenario);
                subId = fx.subscription(m.id(), start, start.plusDays(89), 90).id();
                fx.app.subscriptionRepository().updateAmountPaid(subId, 90);
                if ("cancelled".equals(scenario)) {
                    fx.app.subscriptionRepository().updateStatus(subId, SubscriptionStatus.CANCELLED);
                    input = "already cancelled subscription, paid 90 JD";
                } else {
                    long used = java.time.temporal.ChronoUnit.DAYS.between(start, TestFixture.TODAY);
                    input = "start=" + start + " (days used=" + used + "), paid 90 JD";
                }
            }
            int target = subId;
            check(id, condition, input, expected,
                    () -> "Cancelled, refund " + fx.app.subscriptions().cancelSubscription(target) + " JD");
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R9-EP-01 | Not started yet (days used < 0)        | 2026-12-10 | Cancelled, refund 90.0 JD
            R9-EP-02 | Used 0-7 days -> full refund            | 2026-11-28 | Cancelled, refund 90.0 JD
            R9-EP-03 | Used 8-30 days -> 50% refund            | 2026-11-11 | Cancelled, refund 45.0 JD
            R9-EP-04 | Used more than 30 days -> no refund     | 2026-10-02 | Cancelled, refund 0.0 JD
            R9-EP-05 | Already cancelled (invalid)            | cancelled  | BusinessRuleException: Subscription is already cancelled
            R9-EP-06 | Subscription does not exist (invalid)  | none       | NotFoundException: Subscription not found
            """)
        void equivalencePartitioning(String id, String condition, String scenario, String expected) {
            run(id, condition, scenario, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R9-BVA-01 | days used = 7 (full refund limit)       | 2026-11-24 | Cancelled, refund 90.0 JD
            R9-BVA-02 | days used = 8 (full refund limit + 1)   | 2026-11-23 | Cancelled, refund 45.0 JD
            R9-BVA-03 | days used = 30 (half refund limit)      | 2026-11-01 | Cancelled, refund 45.0 JD
            R9-BVA-04 | days used = 31 (half refund limit + 1)  | 2026-10-31 | Cancelled, refund 0.0 JD
            """)
        void boundaryValues(String id, String condition, String scenario, String expected) {
            run(id, condition, scenario, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R9-SC-01 | Executes 'throw' of subscription lookup | none       | NotFoundException: Subscription not found
            R9-SC-02 | Executes 'throw' of already cancelled   | cancelled  | BusinessRuleException: Subscription is already cancelled
            R9-SC-03 | Executes full refund statement          | 2026-11-30 | Cancelled, refund 90.0 JD
            R9-SC-04 | Executes half refund statement          | 2026-11-15 | Cancelled, refund 45.0 JD
            R9-SC-05 | Executes zero refund statement          | 2026-09-01 | Cancelled, refund 0.0 JD
            """)
        void statementCoverage(String id, String condition, String scenario, String expected) {
            run(id, condition, scenario, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R9-BC-01 | subscription found: FALSE                    | none       | NotFoundException: Subscription not found
            R9-BC-02 | found TRUE; cancelled: TRUE                  | cancelled  | BusinessRuleException: Subscription is already cancelled
            R9-BC-03 | cancelled FALSE; daysUsed <= 7: TRUE         | 2026-11-26 | Cancelled, refund 90.0 JD
            R9-BC-04 | <= 7 FALSE; daysUsed <= 30: TRUE             | 2026-11-06 | Cancelled, refund 45.0 JD
            R9-BC-05 | <= 7 FALSE; <= 30 FALSE (else branch)        | 2026-08-01 | Cancelled, refund 0.0 JD
            """)
        void branchCoverage(String id, String condition, String scenario, String expected) {
            run(id, condition, scenario, expected);
        }
    }
}
