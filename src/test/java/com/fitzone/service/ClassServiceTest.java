package com.fitzone.service;

import com.fitzone.model.Booking;
import com.fitzone.model.ClassSession;
import com.fitzone.model.Member;
import com.fitzone.model.Trainer;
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

import static com.fitzone.support.Inputs.show;
import static com.fitzone.support.TestCaseLog.check;
import static com.fitzone.support.TestFixture.NOW;

@DisplayName("ClassService")
class ClassServiceTest {

    private static final int MISSING_ID = 99;
    private static final LocalDateTime TOMORROW_6PM = LocalDateTime.of(2026, 12, 2, 18, 0);

    private TestFixture fx;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        fx = new TestFixture();
        trainer = fx.trainer(); // ID 1
    }

    @AfterEach
    void tearDown() {
        fx.close();
    }

    // =====================================================================================
    @Nested
    @DisplayName("R10 - Schedule a group class")
    class R10AddClass {

        private void run(String id, String condition, String name, int trainerId, int capacity, int duration,
                         LocalDateTime start, String expected) {
            String input = "name=" + show(name) + ", trainerId=" + trainerId + ", capacity=" + capacity
                    + ", duration=" + duration + " min, start=" + (start == null ? "null" : start.toString().replace('T', ' '));
            check(id, condition, input, expected, () -> {
                ClassSession c = fx.app.classes().addClass(name, trainerId, capacity, duration, start);
                return "Class scheduled with ID " + c.id();
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R10-EP-01 | All inputs valid                    | Morning Yoga | 1  | 15 | 60  | 2026-12-02T09:00 | Class scheduled with ID 1
            R10-EP-02 | Blank class name (invalid)          | '   '        | 1  | 15 | 60  | 2026-12-02T09:00 | ValidationException: Class name is required
            R10-EP-03 | Capacity below 5 (invalid)          | Morning Yoga | 1  | 2  | 60  | 2026-12-02T09:00 | ValidationException: Capacity must be between 5 and 30
            R10-EP-04 | Capacity above 30 (invalid)         | Morning Yoga | 1  | 40 | 60  | 2026-12-02T09:00 | ValidationException: Capacity must be between 5 and 30
            R10-EP-05 | Duration below 30 min (invalid)     | Morning Yoga | 1  | 15 | 15  | 2026-12-02T09:00 | ValidationException: Duration must be between 30 and 120 minutes
            R10-EP-06 | Duration above 120 min (invalid)    | Morning Yoga | 1  | 15 | 150 | 2026-12-02T09:00 | ValidationException: Duration must be between 30 and 120 minutes
            R10-EP-07 | Start time in the past (invalid)    | Morning Yoga | 1  | 15 | 60  | 2026-11-30T09:00 | ValidationException: Class must start in the future
            R10-EP-08 | Trainer does not exist (invalid)    | Morning Yoga | 99 | 15 | 60  | 2026-12-02T09:00 | NotFoundException: Trainer not found
            """)
        void equivalencePartitioning(String id, String condition, String name, int trainerId, int capacity,
                                     int duration, LocalDateTime start, String expected) {
            run(id, condition, name, trainerId, capacity, duration, start, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R10-BVA-01 | capacity = 4 (min - 1)      | HIIT | 1 | 4  | 60  | 2026-12-02T09:00 | ValidationException: Capacity must be between 5 and 30
            R10-BVA-02 | capacity = 5 (min)          | HIIT | 1 | 5  | 60  | 2026-12-02T09:00 | Class scheduled with ID 1
            R10-BVA-03 | capacity = 30 (max)         | HIIT | 1 | 30 | 60  | 2026-12-02T09:00 | Class scheduled with ID 1
            R10-BVA-04 | capacity = 31 (max + 1)     | HIIT | 1 | 31 | 60  | 2026-12-02T09:00 | ValidationException: Capacity must be between 5 and 30
            R10-BVA-05 | duration = 29 (min - 1)     | HIIT | 1 | 10 | 29  | 2026-12-02T09:00 | ValidationException: Duration must be between 30 and 120 minutes
            R10-BVA-06 | duration = 30 (min)         | HIIT | 1 | 10 | 30  | 2026-12-02T09:00 | Class scheduled with ID 1
            R10-BVA-07 | duration = 120 (max)        | HIIT | 1 | 10 | 120 | 2026-12-02T09:00 | Class scheduled with ID 1
            R10-BVA-08 | duration = 121 (max + 1)    | HIIT | 1 | 10 | 121 | 2026-12-02T09:00 | ValidationException: Duration must be between 30 and 120 minutes
            R10-BVA-09 | start = now                 | HIIT | 1 | 10 | 60  | 2026-12-01T10:00 | ValidationException: Class must start in the future
            R10-BVA-10 | start = now + 1 minute      | HIIT | 1 | 10 | 60  | 2026-12-01T10:01 | Class scheduled with ID 1
            """)
        void boundaryValues(String id, String condition, String name, int trainerId, int capacity,
                            int duration, LocalDateTime start, String expected) {
            run(id, condition, name, trainerId, capacity, duration, start, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R10-SC-01 | Executes 'throw' of name check      | ''    | 1  | 15 | 60 | 2026-12-02T09:00 | ValidationException: Class name is required
            R10-SC-02 | Executes 'throw' of capacity check  | Spin  | 1  | 0  | 60 | 2026-12-02T09:00 | ValidationException: Capacity must be between 5 and 30
            R10-SC-03 | Executes 'throw' of duration check  | Spin  | 1  | 15 | 0  | 2026-12-02T09:00 | ValidationException: Duration must be between 30 and 120 minutes
            R10-SC-04 | Executes 'throw' of start check     | Spin  | 1  | 15 | 60 | 2026-12-01T08:00 | ValidationException: Class must start in the future
            R10-SC-05 | Executes 'throw' of trainer check   | Spin  | 42 | 15 | 60 | 2026-12-02T09:00 | NotFoundException: Trainer not found
            R10-SC-06 | Executes save and return            | Spin  | 1  | 15 | 60 | 2026-12-02T09:00 | Class scheduled with ID 1
            """)
        void statementCoverage(String id, String condition, String name, int trainerId, int capacity,
                               int duration, LocalDateTime start, String expected) {
            run(id, condition, name, trainerId, capacity, duration, start, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R10-BC-01 | name == null: TRUE                          |       | 1  | 15 | 60  | 2026-12-02T09:00 | ValidationException: Class name is required
            R10-BC-02 | name FALSE; capacity > 30: TRUE             | Spin  | 1  | 35 | 60  | 2026-12-02T09:00 | ValidationException: Capacity must be between 5 and 30
            R10-BC-03 | capacity FALSE; duration > 120: TRUE        | Spin  | 1  | 15 | 200 | 2026-12-02T09:00 | ValidationException: Duration must be between 30 and 120 minutes
            R10-BC-04 | duration FALSE; start == null: TRUE         | Spin  | 1  | 15 | 60  |                  | ValidationException: Class must start in the future
            R10-BC-05 | start FALSE; trainer missing: TRUE          | Spin  | 5  | 15 | 60  | 2026-12-03T09:00 | NotFoundException: Trainer not found
            R10-BC-06 | all decisions FALSE                         | Spin  | 1  | 20 | 45  | 2026-12-03T09:00 | Class scheduled with ID 1
            """)
        void branchCoverage(String id, String condition, String name, int trainerId, int capacity,
                            int duration, LocalDateTime start, String expected) {
            run(id, condition, name, trainerId, capacity, duration, start, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R11 - Book a group class")
    class R11BookClass {

        private Member omar;
        private ClassSession yoga;

        @BeforeEach
        void data() {
            omar = fx.member("Omar Ali", "omar@mail.com");            // ID 1, active subscription
            fx.activeSubscription(omar.id());
            fx.member("No Sub", "nosub@mail.com");                    // ID 2, no subscription
            yoga = fx.classAt(trainer.id(), 5, TOMORROW_6PM);          // ID 1, capacity 5
        }

        /** Books {@code count} places in the class for other members. */
        private void fillPlaces(int classId, int count) {
            for (int i = 0; i < count; i++) {
                Member other = fx.member("Other " + i, "other" + i + "@mail.com");
                fx.activeSubscription(other.id());
                fx.app.classRepository().saveBooking(other.id(), classId);
            }
        }

        /** Gives Omar {@code count} bookings in other classes on the same day. */
        private void otherBookingsSameDay(int count) {
            for (int i = 0; i < count; i++) {
                ClassSession other = fx.classAt(trainer.id(), 10, TOMORROW_6PM.withHour(7 + i));
                fx.app.classRepository().saveBooking(omar.id(), other.id());
            }
        }

        private void run(String id, String condition, String scenario, String input, String expected) {
            int memberId = omar.id();
            int classId = yoga.id();
            switch (scenario) {
                case "valid" -> { }
                case "class-missing" -> classId = MISSING_ID;
                case "member-missing" -> memberId = MISSING_ID;
                case "no-subscription" -> memberId = 2;
                case "already-booked" -> fx.app.classRepository().saveBooking(omar.id(), yoga.id());
                case "4-taken" -> fillPlaces(yoga.id(), 4);
                case "5-taken" -> fillPlaces(yoga.id(), 5);
                case "2-same-day" -> otherBookingsSameDay(2);
                case "3-same-day" -> otherBookingsSameDay(3);
                case "started" -> classId = fx.classAt(trainer.id(), 5, NOW.minusHours(1)).id();
                case "starts-now" -> classId = fx.classAt(trainer.id(), 5, NOW).id();
                case "sub-ends-class-day" -> {
                    Member m = fx.member("Short Sub", "short@mail.com");
                    fx.subscription(m.id(), LocalDate.of(2026, 11, 3), LocalDate.of(2026, 12, 2), 30);
                    memberId = m.id();
                }
                case "sub-ends-day-before" -> {
                    Member m = fx.member("Short Sub", "short@mail.com");
                    fx.subscription(m.id(), LocalDate.of(2026, 11, 2), LocalDate.of(2026, 12, 1), 30);
                    memberId = m.id();
                }
                default -> throw new IllegalArgumentException(scenario);
            }
            int member = memberId;
            int cls = classId;
            check(id, condition, input, expected, () -> {
                Booking b = fx.app.classes().bookClass(member, cls);
                return "Booking confirmed: member " + b.memberId() + ", class " + b.classId();
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R11-EP-01 | Valid member and class with free places   | valid           | member 1 (active sub), class 1 (0/5 booked, tomorrow 18:00) | Booking confirmed: member 1, class 1
            R11-EP-02 | Class does not exist (invalid)            | class-missing   | member 1, class 99                                          | NotFoundException: Class not found
            R11-EP-03 | Member does not exist (invalid)           | member-missing  | member 99, class 1                                          | NotFoundException: Member not found
            R11-EP-04 | Class already started (invalid)           | started         | member 1, class started at 09:00 today                      | BusinessRuleException: Class has already started
            R11-EP-05 | Member without subscription (invalid)     | no-subscription | member 2 (no subscription), class 1                         | BusinessRuleException: Member has no active subscription on the class date
            R11-EP-06 | Member already booked the class (invalid) | already-booked  | member 1 already booked class 1                             | BusinessRuleException: Member already booked this class
            R11-EP-07 | Class is full (invalid)                   | 5-taken         | member 1, class 1 with 5/5 booked                           | BusinessRuleException: Class is full
            R11-EP-08 | Daily limit reached (invalid)             | 3-same-day      | member 1 has 3 bookings on 2026-12-02                       | BusinessRuleException: Daily booking limit (3) reached
            """)
        void equivalencePartitioning(String id, String condition, String scenario, String input, String expected) {
            run(id, condition, scenario, input, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R11-BVA-01 | booked = 4 (capacity - 1)             | 4-taken             | class 1 with 4/5 booked                         | Booking confirmed: member 1, class 1
            R11-BVA-02 | booked = 5 (capacity)                 | 5-taken             | class 1 with 5/5 booked                         | BusinessRuleException: Class is full
            R11-BVA-03 | member's bookings that day = 2        | 2-same-day          | member 1 has 2 bookings on 2026-12-02           | Booking confirmed: member 1, class 1
            R11-BVA-04 | member's bookings that day = 3 (max)  | 3-same-day          | member 1 has 3 bookings on 2026-12-02           | BusinessRuleException: Daily booking limit (3) reached
            R11-BVA-05 | subscription ends on class day        | sub-ends-class-day  | subscription ends 2026-12-02, class 2026-12-02  | Booking confirmed: member 3, class 1
            R11-BVA-06 | subscription ends the day before      | sub-ends-day-before | subscription ends 2026-12-01, class 2026-12-02  | BusinessRuleException: Member has no active subscription on the class date
            R11-BVA-07 | class start = now                     | starts-now          | class starts 2026-12-01 10:00 (now)             | BusinessRuleException: Class has already started
            """)
        void boundaryValues(String id, String condition, String scenario, String input, String expected) {
            run(id, condition, scenario, input, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R11-SC-01 | Executes 'throw' of class lookup        | class-missing   | member 1, class 99                      | NotFoundException: Class not found
            R11-SC-02 | Executes 'throw' of member check        | member-missing  | member 99, class 1                      | NotFoundException: Member not found
            R11-SC-03 | Executes 'throw' of started check       | started         | class started 1 hour ago                | BusinessRuleException: Class has already started
            R11-SC-04 | Executes 'throw' of subscription check  | no-subscription | member 2, class 1                       | BusinessRuleException: Member has no active subscription on the class date
            R11-SC-05 | Executes 'throw' of duplicate check     | already-booked  | member 1 already booked class 1         | BusinessRuleException: Member already booked this class
            R11-SC-06 | Executes 'throw' of capacity check      | 5-taken         | class 1 full                            | BusinessRuleException: Class is full
            R11-SC-07 | Executes 'throw' of daily limit check   | 3-same-day      | 3 bookings on the same day              | BusinessRuleException: Daily booking limit (3) reached
            R11-SC-08 | Executes save and return                | valid           | member 1, class 1                       | Booking confirmed: member 1, class 1
            """)
        void statementCoverage(String id, String condition, String scenario, String input, String expected) {
            run(id, condition, scenario, input, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R11-BC-01 | class found: FALSE                          | class-missing   | member 1, class 99                | NotFoundException: Class not found
            R11-BC-02 | class TRUE; member missing: TRUE            | member-missing  | member 99, class 1                | NotFoundException: Member not found
            R11-BC-03 | member FALSE; not in future: TRUE           | starts-now      | class starts now                  | BusinessRuleException: Class has already started
            R11-BC-04 | future TRUE; no active subscription: TRUE   | no-subscription | member 2, class 1                 | BusinessRuleException: Member has no active subscription on the class date
            R11-BC-05 | subscription FALSE; already booked: TRUE    | already-booked  | member 1 already booked class 1   | BusinessRuleException: Member already booked this class
            R11-BC-06 | booked FALSE; class full: TRUE              | 5-taken         | class 1 with 5/5 booked           | BusinessRuleException: Class is full
            R11-BC-07 | full FALSE; daily limit: TRUE               | 3-same-day      | 3 bookings on the same day        | BusinessRuleException: Daily booking limit (3) reached
            R11-BC-08 | all decisions FALSE                         | 2-same-day      | 2 bookings on the same day        | Booking confirmed: member 1, class 1
            """)
        void branchCoverage(String id, String condition, String scenario, String input, String expected) {
            run(id, condition, scenario, input, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R12 - Cancel a class booking")
    class R12CancelBooking {

        /** scenario: active | cancelled | missing; minutesUntilClass = class start - now */
        private void run(String id, String condition, String scenario, int minutesUntilClass, String expected) {
            Member m = fx.member();
            ClassSession c = fx.classAt(trainer.id(), 10, NOW.plusMinutes(minutesUntilClass));
            int bookingId = fx.app.classRepository().saveBooking(m.id(), c.id()).id();
            if ("cancelled".equals(scenario)) {
                fx.app.classRepository().cancelBooking(bookingId);
            }
            int target = "missing".equals(scenario) ? MISSING_ID : bookingId;
            String input = ("missing".equals(scenario) ? "bookingId=99 (missing)" : scenario + " booking")
                    + ", class starts in " + minutesUntilClass + " min";
            check(id, condition, input, expected, () -> {
                fx.app.classes().cancelBooking(target);
                return "Booking cancelled";
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R12-EP-01 | Active booking, >= 2 hours before class    | active    | 1440 | Booking cancelled
            R12-EP-02 | Active booking, < 2 hours before (invalid) | active    | 30   | BusinessRuleException: Bookings can be cancelled at least 2 hours before the class
            R12-EP-03 | Booking does not exist (invalid)           | missing   | 1440 | NotFoundException: Booking not found
            R12-EP-04 | Booking already cancelled (invalid)        | cancelled | 1440 | BusinessRuleException: Booking is already cancelled
            """)
        void equivalencePartitioning(String id, String condition, String scenario, int minutes, String expected) {
            run(id, condition, scenario, minutes, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R12-BVA-01 | 119 minutes before class (limit - 1) | active | 119 | BusinessRuleException: Bookings can be cancelled at least 2 hours before the class
            R12-BVA-02 | 120 minutes before class (limit)     | active | 120 | Booking cancelled
            """)
        void boundaryValues(String id, String condition, String scenario, int minutes, String expected) {
            run(id, condition, scenario, minutes, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R12-SC-01 | Executes 'throw' of booking lookup     | missing   | 300 | NotFoundException: Booking not found
            R12-SC-02 | Executes 'throw' of already cancelled  | cancelled | 300 | BusinessRuleException: Booking is already cancelled
            R12-SC-03 | Executes 'throw' of 2-hour rule        | active    | 60  | BusinessRuleException: Bookings can be cancelled at least 2 hours before the class
            R12-SC-04 | Executes cancel statement              | active    | 300 | Booking cancelled
            """)
        void statementCoverage(String id, String condition, String scenario, int minutes, String expected) {
            run(id, condition, scenario, minutes, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R12-BC-01 | booking found: FALSE                            | missing   | 300 | NotFoundException: Booking not found
            R12-BC-02 | found TRUE; cancelled: TRUE                     | cancelled | 300 | BusinessRuleException: Booking is already cancelled
            R12-BC-03 | cancelled FALSE; minutesLeft < 120: TRUE        | active    | -30 | BusinessRuleException: Bookings can be cancelled at least 2 hours before the class
            R12-BC-04 | cancelled FALSE; minutesLeft < 120: FALSE       | active    | 600 | Booking cancelled
            """)
        void branchCoverage(String id, String condition, String scenario, int minutes, String expected) {
            run(id, condition, scenario, minutes, expected);
        }
    }
}
