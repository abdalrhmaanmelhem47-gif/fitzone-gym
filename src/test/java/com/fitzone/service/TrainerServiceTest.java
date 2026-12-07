package com.fitzone.service;

import com.fitzone.model.Member;
import com.fitzone.model.PersonalSession;
import com.fitzone.model.Trainer;
import com.fitzone.support.TestFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.fitzone.support.Inputs.expand;
import static com.fitzone.support.Inputs.show;
import static com.fitzone.support.TestCaseLog.check;

@DisplayName("TrainerService")
class TrainerServiceTest {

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
    @DisplayName("R14 - Add a trainer")
    class R14AddTrainer {

        private void run(String id, String condition, String name, int experience, double rate, String specialty,
                         String expected) {
            String realName = expand(name);
            String input = "name=" + show(realName) + ", experience=" + experience + ", rate=" + rate
                    + " JD/h, specialty=" + show(specialty);
            check(id, condition, input, expected, () -> {
                Trainer t = fx.app.trainers().addTrainer(realName, experience, rate, specialty);
                return "Trainer added with ID " + t.id();
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R14-EP-01 | All inputs valid                    | Omar Haddad | 8  | 25  | Strength | Trainer added with ID 1
            R14-EP-02 | Name shorter than 3 (invalid)       | Om          | 8  | 25  | Strength | ValidationException: Trainer name must be 3-50 characters
            R14-EP-03 | Negative experience (invalid)       | Omar Haddad | -2 | 25  | Strength | ValidationException: Experience must be between 0 and 40 years
            R14-EP-04 | Experience above 40 (invalid)       | Omar Haddad | 45 | 25  | Strength | ValidationException: Experience must be between 0 and 40 years
            R14-EP-05 | Hourly rate below 10 (invalid)      | Omar Haddad | 8  | 5   | Strength | ValidationException: Hourly rate must be between 10 and 100 JD
            R14-EP-06 | Hourly rate above 100 (invalid)     | Omar Haddad | 8  | 150 | Strength | ValidationException: Hourly rate must be between 10 and 100 JD
            R14-EP-07 | Blank specialty (invalid)           | Omar Haddad | 8  | 25  | '  '     | ValidationException: Specialty is required
            """)
        void equivalencePartitioning(String id, String condition, String name, int exp, double rate, String spec,
                                     String expected) {
            run(id, condition, name, exp, rate, spec, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R14-BVA-01 | experience = -1 (min - 1)    | Omar Haddad | -1 | 25     | Yoga | ValidationException: Experience must be between 0 and 40 years
            R14-BVA-02 | experience = 0 (min)         | Omar Haddad | 0  | 25     | Yoga | Trainer added with ID 1
            R14-BVA-03 | experience = 40 (max)        | Omar Haddad | 40 | 25     | Yoga | Trainer added with ID 1
            R14-BVA-04 | experience = 41 (max + 1)    | Omar Haddad | 41 | 25     | Yoga | ValidationException: Experience must be between 0 and 40 years
            R14-BVA-05 | rate = 9.99 (min - 0.01)     | Omar Haddad | 5  | 9.99   | Yoga | ValidationException: Hourly rate must be between 10 and 100 JD
            R14-BVA-06 | rate = 10 (min)              | Omar Haddad | 5  | 10     | Yoga | Trainer added with ID 1
            R14-BVA-07 | rate = 100 (max)             | Omar Haddad | 5  | 100    | Yoga | Trainer added with ID 1
            R14-BVA-08 | rate = 100.01 (max + 0.01)   | Omar Haddad | 5  | 100.01 | Yoga | ValidationException: Hourly rate must be between 10 and 100 JD
            """)
        void boundaryValues(String id, String condition, String name, int exp, double rate, String spec,
                            String expected) {
            run(id, condition, name, exp, rate, spec, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R14-SC-01 | Executes 'throw' of name check        | Li          | 5  | 20 | Yoga | ValidationException: Trainer name must be 3-50 characters
            R14-SC-02 | Executes 'throw' of experience check  | Lina Nasser | 50 | 20 | Yoga | ValidationException: Experience must be between 0 and 40 years
            R14-SC-03 | Executes 'throw' of rate check        | Lina Nasser | 5  | 0  | Yoga | ValidationException: Hourly rate must be between 10 and 100 JD
            R14-SC-04 | Executes 'throw' of specialty check   | Lina Nasser | 5  | 20 | ''   | ValidationException: Specialty is required
            R14-SC-05 | Executes save and return              | Lina Nasser | 5  | 20 | Yoga | Trainer added with ID 1
            """)
        void statementCoverage(String id, String condition, String name, int exp, double rate, String spec,
                               String expected) {
            run(id, condition, name, exp, rate, spec, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R14-BC-01 | name == null: TRUE; name check: TRUE          |             | 5  | 20  | Yoga | ValidationException: Trainer name must be 3-50 characters
            R14-BC-02 | name length > 50: TRUE                        | T*55        | 5  | 20  | Yoga | ValidationException: Trainer name must be 3-50 characters
            R14-BC-03 | name FALSE; experience < 0: TRUE              | Lina Nasser | -5 | 20  | Yoga | ValidationException: Experience must be between 0 and 40 years
            R14-BC-04 | experience FALSE; rate > 100: TRUE           | Lina Nasser | 5  | 120 | Yoga | ValidationException: Hourly rate must be between 10 and 100 JD
            R14-BC-05 | rate FALSE; specialty == null: TRUE          | Lina Nasser | 5  | 20  |      | ValidationException: Specialty is required
            R14-BC-06 | all decisions FALSE                           | Lina Nasser | 5  | 20  | Yoga | Trainer added with ID 1
            """)
        void branchCoverage(String id, String condition, String name, int exp, double rate, String spec,
                            String expected) {
            run(id, condition, name, exp, rate, spec, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R15 - Book a personal training session")
    class R15BookPersonalSession {

        @BeforeEach
        void data() {
            fx.trainer();                                          // trainer ID 1, 20 JD/hour
            Member active = fx.member("Omar Ali", "omar@mail.com");  // member ID 1, active subscription
            fx.activeSubscription(active.id());
            fx.member("No Sub", "nosub@mail.com");                   // member ID 2, no subscription
        }

        private void run(String id, String condition, int memberId, int trainerId, int hours, String expected) {
            String input = "memberId=" + memberId + ", trainerId=" + trainerId + " (20 JD/h), hours=" + hours;
            check(id, condition, input, expected, () -> {
                PersonalSession s = fx.app.trainers().bookPersonalSession(memberId, trainerId, hours);
                return "Session booked, cost " + s.cost() + " JD";
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R15-EP-01 | Valid, 1-2 hours (no discount)       | 1  | 1  | 2 | Session booked, cost 40.0 JD
            R15-EP-02 | Valid, 3 hours (10% discount)        | 1  | 1  | 3 | Session booked, cost 54.0 JD
            R15-EP-03 | Hours below 1 (invalid)              | 1  | 1  | 0 | ValidationException: Session length must be between 1 and 3 hours
            R15-EP-04 | Hours above 3 (invalid)              | 1  | 1  | 5 | ValidationException: Session length must be between 1 and 3 hours
            R15-EP-05 | Trainer does not exist (invalid)     | 1  | 99 | 2 | NotFoundException: Trainer not found
            R15-EP-06 | Member does not exist (invalid)      | 99 | 1  | 2 | NotFoundException: Member not found
            R15-EP-07 | Member without subscription (invalid)| 2  | 1  | 2 | BusinessRuleException: Member has no active subscription
            """)
        void equivalencePartitioning(String id, String condition, int memberId, int trainerId, int hours,
                                     String expected) {
            run(id, condition, memberId, trainerId, hours, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R15-BVA-01 | hours = 0 (min - 1)              | 1 | 1 | 0 | ValidationException: Session length must be between 1 and 3 hours
            R15-BVA-02 | hours = 1 (min)                  | 1 | 1 | 1 | Session booked, cost 20.0 JD
            R15-BVA-03 | hours = 2 (discount boundary - 1)| 1 | 1 | 2 | Session booked, cost 40.0 JD
            R15-BVA-04 | hours = 3 (max, discount)        | 1 | 1 | 3 | Session booked, cost 54.0 JD
            R15-BVA-05 | hours = 4 (max + 1)              | 1 | 1 | 4 | ValidationException: Session length must be between 1 and 3 hours
            """)
        void boundaryValues(String id, String condition, int memberId, int trainerId, int hours, String expected) {
            run(id, condition, memberId, trainerId, hours, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R15-SC-01 | Executes 'throw' of hours check         | 1  | 1  | 9 | ValidationException: Session length must be between 1 and 3 hours
            R15-SC-02 | Executes 'throw' of trainer lookup      | 1  | 50 | 1 | NotFoundException: Trainer not found
            R15-SC-03 | Executes 'throw' of member check        | 50 | 1  | 1 | NotFoundException: Member not found
            R15-SC-04 | Executes 'throw' of subscription check  | 2  | 1  | 1 | BusinessRuleException: Member has no active subscription
            R15-SC-05 | Executes cost, discount, save, return   | 1  | 1  | 3 | Session booked, cost 54.0 JD
            """)
        void statementCoverage(String id, String condition, int memberId, int trainerId, int hours, String expected) {
            run(id, condition, memberId, trainerId, hours, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R15-BC-01 | hours < 1: TRUE                          | 1  | 1  | -1 | ValidationException: Session length must be between 1 and 3 hours
            R15-BC-02 | hours > 3: TRUE                          | 1  | 1  | 6  | ValidationException: Session length must be between 1 and 3 hours
            R15-BC-03 | hours FALSE; trainer found: FALSE        | 1  | 7  | 2  | NotFoundException: Trainer not found
            R15-BC-04 | trainer TRUE; member missing: TRUE       | 7  | 1  | 2  | NotFoundException: Member not found
            R15-BC-05 | member FALSE; no subscription: TRUE      | 2  | 1  | 2  | BusinessRuleException: Member has no active subscription
            R15-BC-06 | subscription FALSE; hours == 3: TRUE     | 1  | 1  | 3  | Session booked, cost 54.0 JD
            R15-BC-07 | subscription FALSE; hours == 3: FALSE    | 1  | 1  | 1  | Session booked, cost 20.0 JD
            """)
        void branchCoverage(String id, String condition, int memberId, int trainerId, int hours, String expected) {
            run(id, condition, memberId, trainerId, hours, expected);
        }
    }
}
