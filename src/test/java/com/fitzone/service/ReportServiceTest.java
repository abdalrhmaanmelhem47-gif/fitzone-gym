package com.fitzone.service;

import com.fitzone.model.Member;
import com.fitzone.support.TestFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.fitzone.support.TestCaseLog.check;

@DisplayName("ReportService")
class ReportServiceTest {

    /** The report rules need "today" in the middle of a year, so this class uses 2026-06-15. */
    private static final LocalDateTime MID_YEAR = LocalDateTime.of(2026, 6, 15, 10, 0);

    private TestFixture fx;

    @BeforeEach
    void setUp() {
        fx = new TestFixture(MID_YEAR);
        Member m = fx.member();
        int subId = fx.subscription(m.id(), LocalDate.of(2026, 5, 1), LocalDate.of(2026, 10, 31), 200).id();
        fx.app.paymentRepository().save(subId, 100, LocalDate.of(2026, 5, 10));
        fx.app.paymentRepository().save(subId, 50.5, LocalDate.of(2026, 5, 25));
        fx.app.paymentRepository().save(subId, 30, LocalDate.of(2026, 6, 1));
    }

    @AfterEach
    void tearDown() {
        fx.close();
    }

    @Nested
    @DisplayName("R20 - Monthly revenue report")
    class R20MonthlyRevenue {

        private void run(String id, String condition, int year, int month, String expected) {
            check(id, condition, "year=" + year + ", month=" + month + " (today = 2026-06-15)", expected,
                    () -> "Revenue " + fx.app.reports().monthlyRevenue(year, month) + " JD");
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R20-EP-01 | Past month with payments            | 2026 | 5  | Revenue 150.5 JD
            R20-EP-02 | Past month without payments         | 2026 | 4  | Revenue 0.0 JD
            R20-EP-03 | Month < 1 (invalid)                 | 2026 | 0  | ValidationException: Month must be between 1 and 12
            R20-EP-04 | Month > 12 (invalid)                | 2026 | 13 | ValidationException: Month must be between 1 and 12
            R20-EP-05 | Year before 2020 (invalid)          | 2019 | 5  | ValidationException: Year must be between 2020 and the current year
            R20-EP-06 | Year after current year (invalid)   | 2027 | 1  | ValidationException: Year must be between 2020 and the current year
            R20-EP-07 | Future month of this year (invalid) | 2026 | 9  | BusinessRuleException: Cannot generate a report for a future month
            """)
        void equivalencePartitioning(String id, String condition, int year, int month, String expected) {
            run(id, condition, year, month, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R20-BVA-01 | month = 0 (min - 1)              | 2025 | 0  | ValidationException: Month must be between 1 and 12
            R20-BVA-02 | month = 1 (min)                  | 2025 | 1  | Revenue 0.0 JD
            R20-BVA-03 | month = 12 (max)                 | 2025 | 12 | Revenue 0.0 JD
            R20-BVA-04 | month = 13 (max + 1)             | 2025 | 13 | ValidationException: Month must be between 1 and 12
            R20-BVA-05 | year = 2019 (min - 1)            | 2019 | 6  | ValidationException: Year must be between 2020 and the current year
            R20-BVA-06 | year = 2020 (min)                | 2020 | 6  | Revenue 0.0 JD
            R20-BVA-07 | year = 2027 (current year + 1)   | 2027 | 6  | ValidationException: Year must be between 2020 and the current year
            R20-BVA-08 | current month (latest allowed)   | 2026 | 6  | Revenue 30.0 JD
            R20-BVA-09 | next month (current + 1)         | 2026 | 7  | BusinessRuleException: Cannot generate a report for a future month
            """)
        void boundaryValues(String id, String condition, int year, int month, String expected) {
            run(id, condition, year, month, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R20-SC-01 | Executes 'throw' of month check       | 2026 | 14 | ValidationException: Month must be between 1 and 12
            R20-SC-02 | Executes 'throw' of year check        | 2018 | 5  | ValidationException: Year must be between 2020 and the current year
            R20-SC-03 | Executes 'throw' of future check      | 2026 | 12 | BusinessRuleException: Cannot generate a report for a future month
            R20-SC-04 | Executes loop body (sum) and return   | 2026 | 5  | Revenue 150.5 JD
            """)
        void statementCoverage(String id, String condition, int year, int month, String expected) {
            run(id, condition, year, month, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R20-BC-01 | month < 1: TRUE                                  | 2026 | -1 | ValidationException: Month must be between 1 and 12
            R20-BC-02 | month > 12: TRUE                                 | 2026 | 20 | ValidationException: Month must be between 1 and 12
            R20-BC-03 | month FALSE; year < 2020: TRUE                   | 2010 | 5  | ValidationException: Year must be between 2020 and the current year
            R20-BC-04 | month FALSE; year > current: TRUE                | 2030 | 5  | ValidationException: Year must be between 2020 and the current year
            R20-BC-05 | year FALSE; future month: TRUE                   | 2026 | 8  | BusinessRuleException: Cannot generate a report for a future month
            R20-BC-06 | future FALSE; loop executed (payments exist)     | 2026 | 6  | Revenue 30.0 JD
            R20-BC-07 | future FALSE; loop skipped (no payments)         | 2024 | 3  | Revenue 0.0 JD
            """)
        void branchCoverage(String id, String condition, int year, int month, String expected) {
            run(id, condition, year, month, expected);
        }
    }
}
