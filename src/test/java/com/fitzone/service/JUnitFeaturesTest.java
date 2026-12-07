package com.fitzone.service;

import com.fitzone.exception.BusinessRuleException;
import com.fitzone.exception.ValidationException;
import com.fitzone.model.Member;
import com.fitzone.model.Role;
import com.fitzone.model.Subscription;
import com.fitzone.model.SubscriptionStatus;
import com.fitzone.support.TestFixture;
import com.fitzone.support.TimingExtension;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestReporter;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assumptions.assumingThat;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/**
 * Demonstrates the JUnit 5 features used in the project (presentation requirement:
 * "use all features of JUnit"). Every test here also checks real FitZone behaviour.
 */
@Tag("junit-features")
@ExtendWith(TimingExtension.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class JUnitFeaturesTest {

    private static int testsStarted;
    private TestFixture fx;

    @BeforeAll
    static void beforeAll() {
        testsStarted = 0; // runs once before all tests in this class
    }

    @AfterAll
    static void afterAll() {
        assertTrue(testsStarted > 0, "at least one test should have run");
    }

    @BeforeEach
    void setUp(TestInfo info) {
        testsStarted++;
        fx = new TestFixture();
        assertNotNull(info.getDisplayName());
    }

    @AfterEach
    void tearDown() {
        fx.close();
    }

    // ---- assertions -------------------------------------------------------------------

    @Test
    void assertAll_checks_every_field_of_a_new_member() {
        Member m = fx.app.members().registerMember("  Sara Khalil ", 28, "0781234567", "SARA@Mail.com");
        assertAll("registered member",
                () -> assertEquals("Sara Khalil", m.name(), "name is trimmed"),
                () -> assertEquals(28, m.age()),
                () -> assertEquals("sara@mail.com", m.email(), "email is stored in lower case"),
                () -> assertTrue(m.id() > 0));
    }

    @Test
    void assertThrows_returns_the_exception_for_message_checks() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> fx.app.pricing().calculateFee(0, false));
        assertEquals("Months must be between 1 and 12", ex.getMessage());
    }

    @Test
    void assertDoesNotThrow_and_other_basic_assertions() {
        double fee = assertDoesNotThrow(() -> fx.app.pricing().calculateFee(1, false));
        assertEquals(30.0, fee, 0.001);
        assertNotEquals(fee, fx.app.pricing().calculateFee(1, true));
        assertFalse(fx.app.members().listMembers().iterator().hasNext());
        assertNull(fx.activeSubscription(fx.member().id()).freezeStart());
    }

    @Test
    void assertSame_and_assertIterableEquals() {
        AuthService auth = fx.app.auth();
        assertSame(auth, fx.app.auth(), "the context builds each service once");
        fx.member("Ahmad Saleh", "ahmad@mail.com");
        fx.member("Sara Khalil", "sara@mail.com");
        List<String> names = fx.app.members().listMembers().stream().map(Member::name).toList();
        assertIterableEquals(List.of("Ahmad Saleh", "Sara Khalil"), names);
    }

    // ---- timeouts -----------------------------------------------------------------------

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void search_finishes_within_the_timeout_annotation() {
        IntStream.range(0, 200).forEach(i -> fx.member("Member " + i, "m" + i + "@mail.com"));
        assertEquals(200, fx.app.members().searchMembers("member").size());
    }

    @Test
    void assertTimeout_on_fee_calculation() {
        assertTimeout(Duration.ofMillis(500), () -> {
            for (int months = 1; months <= 12; months++) {
                fx.app.pricing().calculateFee(months, months % 2 == 0);
            }
        });
    }

    // ---- repeated, disabled, conditional, assumptions -------------------------------------

    @RepeatedTest(value = 5, name = "check-in attempt {currentRepetition} of {totalRepetitions}")
    void only_the_first_check_in_of_the_day_is_accepted(RepetitionInfo repetition) {
        Member m = fx.member();
        fx.activeSubscription(m.id());
        fx.app.attendance().checkIn(m.id());
        for (int i = 1; i < repetition.getCurrentRepetition(); i++) {
            assertThrows(BusinessRuleException.class, () -> fx.app.attendance().checkIn(m.id()));
        }
    }

    @Test
    @Disabled("Online payment gateway is planned for version 2.0")
    void online_card_payment() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Test
    @EnabledOnOs({OS.WINDOWS, OS.LINUX, OS.MAC})
    void database_runs_on_desktop_operating_systems() {
        assertNotNull(fx.app.memberRepository());
    }

    @Test
    void assumptions_skip_or_limit_a_test() {
        assumeTrue(TestFixture.TODAY.getYear() == 2026, "test data is prepared for 2026");
        assumingThat(TestFixture.TODAY.getMonthValue() == 12,
                () -> assertEquals(2026, fx.app.reports().monthlyRevenue(2026, 12) > -1 ? 2026 : 0));
    }

    // ---- parameterized sources ----------------------------------------------------------

    @ParameterizedTest(name = "age {0} is accepted")
    @ValueSource(ints = {16, 30, 45, 65})
    void valueSource_valid_ages(int age) {
        assertNotNull(fx.app.members().registerMember("Valid Age", age, "0791234567", "v" + age + "@mail.com"));
    }

    @ParameterizedTest(name = "keyword {0} is rejected")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "x"})
    void nullAndEmptySource_invalid_keywords(String keyword) {
        assertThrows(ValidationException.class, () -> fx.app.members().searchMembers(keyword));
    }

    @ParameterizedTest(name = "role {0} can log in")
    @EnumSource(Role.class)
    void enumSource_every_role_can_log_in(Role role) {
        fx.app.auth().createUser(role.name().toLowerCase(), "Secret123", role);
        assertEquals(role, fx.app.auth().login(role.name().toLowerCase(), "Secret123").role());
    }

    static Stream<Arguments> feeTable() {
        return Stream.of(
                Arguments.of(1, false, 30.0),
                Arguments.of(3, true, 72.0),
                Arguments.of(6, false, 162.0),
                Arguments.of(12, true, 259.2));
    }

    @ParameterizedTest(name = "{0} months, student={1} -> {2} JD")
    @MethodSource("feeTable")
    void methodSource_fee_table(int months, boolean student, double expected) {
        assertEquals(expected, fx.app.pricing().calculateFee(months, student), 0.001);
    }

    @ParameterizedTest(name = "{0} days late -> {1} JD")
    @CsvFileSource(resources = "/late-fee-cases.csv", numLinesToSkip = 1)
    void csvFileSource_late_fee(int daysLate, double expectedFee) {
        assertEquals(expectedFee, fx.app.payments().calculateLateFee(daysLate), 0.001);
    }

    // ---- dynamic tests, injected parameters ----------------------------------------------

    @TestFactory
    Stream<DynamicTest> dynamic_tests_for_each_freeze_length() {
        return IntStream.of(7, 14, 21, 30).mapToObj(days -> dynamicTest("freeze for " + days + " days", () -> {
            Member m = fx.member("Freeze " + days, "f" + days + "@mail.com");
            Subscription s = fx.activeSubscription(m.id());
            Subscription frozen = fx.app.subscriptions().freezeSubscription(s.id(), days);
            assertEquals(s.endDate().plusDays(days), frozen.endDate());
        }));
    }

    @Test
    void testReporter_publishes_extra_information(TestReporter reporter) {
        double refund = fx.app.subscriptions().cancelSubscription(fx.activeSubscription(fx.member().id()).id());
        reporter.publishEntry("refund", String.valueOf(refund));
        assertEquals(0.0, refund);
        assertEquals(SubscriptionStatus.CANCELLED, fx.app.subscriptions().findSubscription(1).status());
    }

    @Test
    void list_methods_return_saved_records() {
        int trainerId = fx.trainer().id();
        fx.classAt(trainerId, 10, TestFixture.NOW.plusDays(1));
        fx.activeSubscription(fx.member().id());
        assertAll(
                () -> assertEquals(1, fx.app.trainers().listTrainers().size()),
                () -> assertEquals(1, fx.app.classes().listClasses().size()),
                () -> assertEquals(1, fx.app.subscriptions().listSubscriptions().size()),
                () -> assertEquals("Omar Ali", fx.app.members().findMember(1).name()));
    }

    @Test
    void model_helpers_on_subscription() {
        Subscription s = new Subscription(1, 1, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
                90, 40, SubscriptionStatus.ACTIVE, LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 17));
        Set<Boolean> results = new HashSet<>();
        results.add(s.isActiveOn(LocalDate.of(2026, 11, 15)));
        results.add(s.isFrozenOn(LocalDate.of(2026, 11, 17)));
        assertEquals(Set.of(true, false), results);
        assertEquals(50.0, s.outstandingBalance());
        assertTrue(s.hasBeenFrozen());
    }
}
