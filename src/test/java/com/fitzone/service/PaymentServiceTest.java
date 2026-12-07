package com.fitzone.service;

import com.fitzone.model.Member;
import com.fitzone.model.SubscriptionStatus;
import com.fitzone.support.TestFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.fitzone.support.TestCaseLog.check;

@DisplayName("PaymentService")
class PaymentServiceTest {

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
    @DisplayName("R17 - Record a payment")
    class R17RecordPayment {

        /** scenario: open (fee 90, paid 0) | paid60 (fee 90, paid 60) | cancelled | none */
        private void run(String id, String condition, String scenario, double amount, String expected) {
            int subId = 99;
            if (!"none".equals(scenario)) {
                Member m = fx.member();
                subId = fx.activeSubscription(m.id()).id();
                if ("paid60".equals(scenario)) {
                    fx.app.subscriptionRepository().updateAmountPaid(subId, 60);
                }
                if ("cancelled".equals(scenario)) {
                    fx.app.subscriptionRepository().updateStatus(subId, SubscriptionStatus.CANCELLED);
                }
            }
            String state = switch (scenario) {
                case "open" -> "fee 90, paid 0 (balance 90)";
                case "paid60" -> "fee 90, paid 60 (balance 30)";
                case "cancelled" -> "cancelled subscription";
                default -> "subscriptionId=99 (missing)";
            };
            int target = subId;
            check(id, condition, state + ", amount=" + amount + " JD", expected,
                    () -> "Paid, remaining balance " + fx.app.payments().recordPayment(target, amount) + " JD");
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R17-EP-01 | 0 < amount < balance (partial)          | open      | 40  | Paid, remaining balance 50.0 JD
            R17-EP-02 | amount = whole remaining balance        | paid60    | 30  | Paid, remaining balance 0.0 JD
            R17-EP-03 | amount <= 0 (invalid)                   | open      | -10 | ValidationException: Payment amount must be greater than 0
            R17-EP-04 | amount > balance (invalid)              | open      | 120 | BusinessRuleException: Payment exceeds outstanding balance of 90.0 JD
            R17-EP-05 | Cancelled subscription (invalid)        | cancelled | 40  | BusinessRuleException: Cannot pay for a cancelled subscription
            R17-EP-06 | Subscription does not exist (invalid)   | none      | 40  | NotFoundException: Subscription not found
            """)
        void equivalencePartitioning(String id, String condition, String scenario, double amount, String expected) {
            run(id, condition, scenario, amount, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R17-BVA-01 | amount = 0 (boundary of > 0)        | open | 0     | ValidationException: Payment amount must be greater than 0
            R17-BVA-02 | amount = 0.01 (smallest valid)      | open | 0.01  | Paid, remaining balance 89.99 JD
            R17-BVA-03 | amount = 90 (balance, max)          | open | 90    | Paid, remaining balance 0.0 JD
            R17-BVA-04 | amount = 90.01 (balance + 0.01)     | open | 90.01 | BusinessRuleException: Payment exceeds outstanding balance of 90.0 JD
            """)
        void boundaryValues(String id, String condition, String scenario, double amount, String expected) {
            run(id, condition, scenario, amount, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R17-SC-01 | Executes 'throw' of subscription lookup | none      | 10  | NotFoundException: Subscription not found
            R17-SC-02 | Executes 'throw' of cancelled check     | cancelled | 10  | BusinessRuleException: Cannot pay for a cancelled subscription
            R17-SC-03 | Executes 'throw' of amount check        | open      | -1  | ValidationException: Payment amount must be greater than 0
            R17-SC-04 | Executes 'throw' of balance check       | paid60    | 50  | BusinessRuleException: Payment exceeds outstanding balance of 30.0 JD
            R17-SC-05 | Executes save, update and return        | paid60    | 10  | Paid, remaining balance 20.0 JD
            """)
        void statementCoverage(String id, String condition, String scenario, double amount, String expected) {
            run(id, condition, scenario, amount, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R17-BC-01 | subscription found: FALSE              | none      | 10  | NotFoundException: Subscription not found
            R17-BC-02 | found TRUE; cancelled: TRUE            | cancelled | 10  | BusinessRuleException: Cannot pay for a cancelled subscription
            R17-BC-03 | cancelled FALSE; amount <= 0: TRUE     | open      | 0   | ValidationException: Payment amount must be greater than 0
            R17-BC-04 | amount FALSE; amount > balance: TRUE   | open      | 100 | BusinessRuleException: Payment exceeds outstanding balance of 90.0 JD
            R17-BC-05 | amount > balance: FALSE                | open      | 90  | Paid, remaining balance 0.0 JD
            """)
        void branchCoverage(String id, String condition, String scenario, double amount, String expected) {
            run(id, condition, scenario, amount, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R18 - Calculate late payment fee")
    class R18LateFee {

        private void run(String id, String condition, int days, String expected) {
            check(id, condition, "daysLate=" + days, expected, () -> fx.app.payments().calculateLateFee(days));
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R18-EP-01 | daysLate < 0 (invalid)         | -5 | ValidationException: Days late cannot be negative
            R18-EP-02 | daysLate = 0 (paid on time)    | 0  | 0.0
            R18-EP-03 | 1 <= daysLate <= 15            | 8  | 8.0
            R18-EP-04 | daysLate > 15 (fee capped)     | 25 | 15.0
            """)
        void equivalencePartitioning(String id, String condition, int days, String expected) {
            run(id, condition, days, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R18-BVA-01 | daysLate = -1 (min - 1)       | -1 | ValidationException: Days late cannot be negative
            R18-BVA-02 | daysLate = 0 (min)            | 0  | 0.0
            R18-BVA-03 | daysLate = 1 (first late day) | 1  | 1.0
            R18-BVA-04 | daysLate = 15 (cap boundary)  | 15 | 15.0
            R18-BVA-05 | daysLate = 16 (cap + 1)       | 16 | 15.0
            """)
        void boundaryValues(String id, String condition, int days, String expected) {
            run(id, condition, days, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R18-SC-01 | Executes 'throw' of negative check     | -3 | ValidationException: Days late cannot be negative
            R18-SC-02 | Executes 'return 0' for on-time        | 0  | 0.0
            R18-SC-03 | Executes fee, cap assignment, return   | 30 | 15.0
            """)
        void statementCoverage(String id, String condition, int days, String expected) {
            run(id, condition, days, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R18-BC-01 | daysLate < 0: TRUE                     | -3 | ValidationException: Days late cannot be negative
            R18-BC-02 | < 0 FALSE; daysLate == 0: TRUE          | 0  | 0.0
            R18-BC-03 | == 0 FALSE; fee > 15: TRUE              | 30 | 15.0
            R18-BC-04 | == 0 FALSE; fee > 15: FALSE             | 5  | 5.0
            """)
        void branchCoverage(String id, String condition, int days, String expected) {
            run(id, condition, days, expected);
        }
    }
}
