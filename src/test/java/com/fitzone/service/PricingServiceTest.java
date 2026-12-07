package com.fitzone.service;

import com.fitzone.model.PromoCode;
import com.fitzone.support.TestFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static com.fitzone.support.Inputs.show;
import static com.fitzone.support.TestCaseLog.check;

@DisplayName("PricingService")
class PricingServiceTest {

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
    @DisplayName("R5 - Calculate subscription fee")
    class R5CalculateFee {

        private void run(String id, String condition, int months, boolean student, String expected) {
            check(id, condition, "months=" + months + ", student=" + student, expected,
                    () -> fx.app.pricing().calculateFee(months, student));
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R5-EP-01 | months < 1 (invalid)          | -3 | false | ValidationException: Months must be between 1 and 12
            R5-EP-02 | 1 <= months <= 5, not student | 4  | false | 120.0
            R5-EP-03 | 1 <= months <= 5, student     | 4  | true  | 96.0
            R5-EP-04 | 6 <= months <= 12, not student| 8  | false | 216.0
            R5-EP-05 | 6 <= months <= 12, student    | 8  | true  | 172.8
            R5-EP-06 | months > 12 (invalid)         | 20 | false | ValidationException: Months must be between 1 and 12
            """)
        void equivalencePartitioning(String id, String condition, int months, boolean student, String expected) {
            run(id, condition, months, student, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R5-BVA-01 | months = 0 (min - 1)                | 0  | false | ValidationException: Months must be between 1 and 12
            R5-BVA-02 | months = 1 (min)                    | 1  | false | 30.0
            R5-BVA-03 | months = 5 (discount boundary - 1)  | 5  | false | 150.0
            R5-BVA-04 | months = 6 (discount boundary)      | 6  | false | 162.0
            R5-BVA-05 | months = 12 (max)                   | 12 | false | 324.0
            R5-BVA-06 | months = 13 (max + 1)               | 13 | false | ValidationException: Months must be between 1 and 12
            """)
        void boundaryValues(String id, String condition, int months, boolean student, String expected) {
            run(id, condition, months, student, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R5-SC-01 | Executes 'throw' of months check              | 0 | false | ValidationException: Months must be between 1 and 12
            R5-SC-02 | Executes both discount statements and return  | 6 | true  | 129.6
            """)
        void statementCoverage(String id, String condition, int months, boolean student, String expected) {
            run(id, condition, months, student, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R5-BC-01 | months < 1: TRUE                                  | 0  | false | ValidationException: Months must be between 1 and 12
            R5-BC-02 | months < 1 FALSE, months > 12: TRUE               | 13 | true  | ValidationException: Months must be between 1 and 12
            R5-BC-03 | range FALSE; months >= 6 TRUE; student TRUE      | 6  | true  | 129.6
            R5-BC-04 | range FALSE; months >= 6 FALSE; student FALSE    | 3  | false | 90.0
            """)
        void branchCoverage(String id, String condition, int months, boolean student, String expected) {
            run(id, condition, months, student, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R16 - Apply a promo code")
    class R16ApplyPromoCode {

        @BeforeEach
        void promoCodes() {
            fx.app.promoCodeRepository().save(new PromoCode("FIT10", 10, 50, LocalDate.of(2026, 12, 31)));
            fx.app.promoCodeRepository().save(new PromoCode("OLD5", 5, 0, LocalDate.of(2026, 11, 30)));
            fx.app.promoCodeRepository().save(new PromoCode("TODAY20", 20, 100, LocalDate.of(2026, 12, 1)));
        }

        private void run(String id, String condition, String code, double amount, String expected) {
            check(id, condition, "code=" + show(code) + ", amount=" + amount + " JD", expected,
                    () -> fx.app.pricing().applyPromoCode(code, amount));
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R16-EP-01 | Valid code, amount >= minimum        | FIT10 | 100 | 90.0
            R16-EP-02 | Valid code written in lower case     | fit10 | 80  | 72.0
            R16-EP-03 | Code does not exist (invalid)        | NOPE  | 100 | NotFoundException: Promo code not found
            R16-EP-04 | Expired code (invalid)               | OLD5  | 100 | BusinessRuleException: Promo code has expired
            R16-EP-05 | Amount below code minimum (invalid)  | FIT10 | 30  | BusinessRuleException: Minimum amount for this code is 50.0 JD
            R16-EP-06 | Amount <= 0 (invalid)                | FIT10 | -20 | ValidationException: Amount must be greater than 0
            """)
        void equivalencePartitioning(String id, String condition, String code, double amount, String expected) {
            run(id, condition, code, amount, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R16-BVA-01 | amount = 0 (boundary of amount > 0)    | FIT10   | 0     | ValidationException: Amount must be greater than 0
            R16-BVA-02 | amount = 0.01 (smallest valid amount)  | OLD5    | 0.01  | BusinessRuleException: Promo code has expired
            R16-BVA-03 | amount = 49.99 (minimum - 0.01)        | FIT10   | 49.99 | BusinessRuleException: Minimum amount for this code is 50.0 JD
            R16-BVA-04 | amount = 50 (minimum)                  | FIT10   | 50    | 45.0
            R16-BVA-05 | expiry date = today (last valid day)   | TODAY20 | 100   | 80.0
            R16-BVA-06 | expiry date = yesterday (expired)      | OLD5    | 100   | BusinessRuleException: Promo code has expired
            """)
        void boundaryValues(String id, String condition, String code, double amount, String expected) {
            run(id, condition, code, amount, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R16-SC-01 | Executes 'throw' of amount check      | FIT10 | -1  | ValidationException: Amount must be greater than 0
            R16-SC-02 | Executes 'throw' of code lookup       | XYZ   | 100 | NotFoundException: Promo code not found
            R16-SC-03 | Executes 'throw' of expiry check      | OLD5  | 100 | BusinessRuleException: Promo code has expired
            R16-SC-04 | Executes 'throw' of minimum check     | FIT10 | 10  | BusinessRuleException: Minimum amount for this code is 50.0 JD
            R16-SC-05 | Executes discount calculation/return  | FIT10 | 200 | 180.0
            """)
        void statementCoverage(String id, String condition, String code, double amount, String expected) {
            run(id, condition, code, amount, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R16-BC-01 | amount <= 0: TRUE                               | FIT10   | 0   | ValidationException: Amount must be greater than 0
            R16-BC-02 | amount FALSE; code == null: TRUE; found FALSE   |         | 100 | NotFoundException: Promo code not found
            R16-BC-03 | code == null FALSE; found TRUE; expired TRUE    | OLD5    | 100 | BusinessRuleException: Promo code has expired
            R16-BC-04 | expired FALSE; below minimum TRUE               | TODAY20 | 99  | BusinessRuleException: Minimum amount for this code is 100.0 JD
            R16-BC-05 | expired FALSE; below minimum FALSE              | TODAY20 | 150 | 120.0
            """)
        void branchCoverage(String id, String condition, String code, double amount, String expected) {
            run(id, condition, code, amount, expected);
        }
    }
}
