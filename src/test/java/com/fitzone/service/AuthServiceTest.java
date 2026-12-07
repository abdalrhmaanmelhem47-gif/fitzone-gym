package com.fitzone.service;

import com.fitzone.model.Role;
import com.fitzone.model.User;
import com.fitzone.support.TestFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.fitzone.support.Inputs.show;
import static com.fitzone.support.TestCaseLog.check;

@DisplayName("AuthService")
class AuthServiceTest {

    private TestFixture fx;
    private User admin;

    @BeforeEach
    void setUp() {
        fx = new TestFixture();
        admin = fx.app.auth().createUser("admin", "Admin@123", Role.ADMIN);
    }

    @AfterEach
    void tearDown() {
        fx.close();
    }

    // =====================================================================================
    @Nested
    @DisplayName("R2 - Staff login with account lock-out")
    class R2Login {

        private void run(String id, String condition, int priorFailures, String username, String password,
                         String expected) {
            fx.app.userRepository().updateLoginState(admin.id(), priorFailures,
                    priorFailures >= AuthService.MAX_FAILED_ATTEMPTS);
            String input = "previous failed attempts=" + priorFailures + ", username=" + show(username)
                    + ", password=" + show(password);
            check(id, condition, input, expected, () -> {
                User u = fx.app.auth().login(username, password);
                return "Login successful: " + u.username() + " (" + u.role() + ")";
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R2-EP-01 | Registered user, correct password | 0 | admin | Admin@123 | Login successful: admin (ADMIN)
            R2-EP-02 | Unknown username (invalid)        | 0 | ghost | Admin@123 | BusinessRuleException: Invalid username or password
            R2-EP-03 | Wrong password (invalid)          | 0 | admin | wrong123  | BusinessRuleException: Invalid username or password. Attempts left: 2
            R2-EP-04 | Locked account (invalid)          | 3 | admin | Admin@123 | BusinessRuleException: Account is locked. Contact the administrator
            """)
        void equivalencePartitioning(String id, String condition, int prior, String user, String pass, String expected) {
            run(id, condition, prior, user, pass, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R2-BVA-01 | 2nd wrong attempt (limit - 1)           | 1 | admin | wrong123  | BusinessRuleException: Invalid username or password. Attempts left: 1
            R2-BVA-02 | 3rd wrong attempt (limit) -> lock       | 2 | admin | wrong123  | BusinessRuleException: Account locked after 3 failed attempts
            R2-BVA-03 | Correct password after 2 failures       | 2 | admin | Admin@123 | Login successful: admin (ADMIN)
            R2-BVA-04 | Correct password after 3 failures       | 3 | admin | Admin@123 | BusinessRuleException: Account is locked. Contact the administrator
            """)
        void boundaryValues(String id, String condition, int prior, String user, String pass, String expected) {
            run(id, condition, prior, user, pass, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R2-SC-01 | Executes 'throw' of unknown user        | 0 | nobody | Admin@123 | BusinessRuleException: Invalid username or password
            R2-SC-02 | Executes 'throw' of locked account      | 3 | admin  | Admin@123 | BusinessRuleException: Account is locked. Contact the administrator
            R2-SC-03 | Executes 'throw' of lock after 3 fails  | 2 | admin  | bad       | BusinessRuleException: Account locked after 3 failed attempts
            R2-SC-04 | Executes 'throw' with attempts left     | 0 | admin  | bad       | BusinessRuleException: Invalid username or password. Attempts left: 2
            R2-SC-05 | Executes reset + return (success)       | 0 | admin  | Admin@123 | Login successful: admin (ADMIN)
            """)
        void statementCoverage(String id, String condition, int prior, String user, String pass, String expected) {
            run(id, condition, prior, user, pass, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R2-BC-01 | User found: FALSE                                     | 0 | ghost | x         | BusinessRuleException: Invalid username or password
            R2-BC-02 | Found TRUE; locked: TRUE                              | 3 | admin | x         | BusinessRuleException: Account is locked. Contact the administrator
            R2-BC-03 | locked FALSE; password wrong TRUE; lock TRUE          | 2 | admin | x         | BusinessRuleException: Account locked after 3 failed attempts
            R2-BC-04 | locked FALSE; password wrong TRUE; lock FALSE         | 1 | admin | x         | BusinessRuleException: Invalid username or password. Attempts left: 1
            R2-BC-05 | locked FALSE; password wrong FALSE                    | 1 | admin | Admin@123 | Login successful: admin (ADMIN)
            """)
        void branchCoverage(String id, String condition, int prior, String user, String pass, String expected) {
            run(id, condition, prior, user, pass, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R3 - Change staff password")
    class R3ChangePassword {

        private void run(String id, String condition, String username, String current, String newPassword,
                         String expected) {
            String input = "username=" + show(username) + ", current=" + show(current) + ", new=" + show(newPassword);
            check(id, condition, input, expected, () -> {
                fx.app.auth().changePassword(username, current, newPassword);
                return "Password changed";
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R3-EP-01 | Valid new password                      | admin | Admin@123 | NewPass1                    | Password changed
            R3-EP-02 | Unknown user (invalid)                  | ghost | Admin@123 | NewPass1                    | NotFoundException: User not found
            R3-EP-03 | Wrong current password (invalid)        | admin | Wrong@123 | NewPass1                    | BusinessRuleException: Current password is incorrect
            R3-EP-04 | New password shorter than 8 (invalid)   | admin | Admin@123 | Ab1                         | ValidationException: Password must be 8-20 characters
            R3-EP-05 | New password longer than 20 (invalid)   | admin | Admin@123 | Abcdefghijklmnopqrstuvwxy1  | ValidationException: Password must be 8-20 characters
            R3-EP-06 | No uppercase letter (invalid)           | admin | Admin@123 | newpass12                   | ValidationException: Password must contain an uppercase letter
            R3-EP-07 | No digit (invalid)                      | admin | Admin@123 | NewPassword                 | ValidationException: Password must contain a digit
            R3-EP-08 | Same as current password (invalid)      | admin | Admin@123 | Admin@123                   | BusinessRuleException: New password must differ from the current password
            """)
        void equivalencePartitioning(String id, String condition, String user, String cur, String np, String expected) {
            run(id, condition, user, cur, np, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R3-BVA-01 | Length = 7 (min - 1)  | admin | Admin@123 | Abcdef1               | ValidationException: Password must be 8-20 characters
            R3-BVA-02 | Length = 8 (min)      | admin | Admin@123 | Abcdefg1              | Password changed
            R3-BVA-03 | Length = 20 (max)     | admin | Admin@123 | Abcdefghijklmnopqrs1  | Password changed
            R3-BVA-04 | Length = 21 (max + 1) | admin | Admin@123 | Abcdefghijklmnopqrst1 | ValidationException: Password must be 8-20 characters
            """)
        void boundaryValues(String id, String condition, String user, String cur, String np, String expected) {
            run(id, condition, user, cur, np, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R3-SC-01 | Executes 'throw' of user lookup       | nobody | Admin@123 | NewPass1  | NotFoundException: User not found
            R3-SC-02 | Executes 'throw' of current password  | admin  | admin     | NewPass1  | BusinessRuleException: Current password is incorrect
            R3-SC-03 | Executes 'throw' of length check      | admin  | Admin@123 | Short1A   | ValidationException: Password must be 8-20 characters
            R3-SC-04 | Executes 'throw' of uppercase check   | admin  | Admin@123 | lowercase1| ValidationException: Password must contain an uppercase letter
            R3-SC-05 | Executes 'throw' of digit check       | admin  | Admin@123 | NoDigitsHere | ValidationException: Password must contain a digit
            R3-SC-06 | Executes 'throw' of same password     | admin  | Admin@123 | Admin@123 | BusinessRuleException: New password must differ from the current password
            R3-SC-07 | Executes update (success)             | admin  | Admin@123 | Gym2026Pass | Password changed
            """)
        void statementCoverage(String id, String condition, String user, String cur, String np, String expected) {
            run(id, condition, user, cur, np, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R3-BC-01 | User found: FALSE                               | ghost | Admin@123 | NewPass1     | NotFoundException: User not found
            R3-BC-02 | found TRUE; current wrong: TRUE                 | admin | nope      | NewPass1     | BusinessRuleException: Current password is incorrect
            R3-BC-03 | current wrong FALSE; new == null: TRUE          | admin | Admin@123 |              | ValidationException: Password must be 8-20 characters
            R3-BC-04 | length check TRUE (length > 20 part)            | admin | Admin@123 | Abcdefghijklmnopqrstuvwxyz12 | ValidationException: Password must be 8-20 characters
            R3-BC-05 | length FALSE; no uppercase: TRUE                | admin | Admin@123 | password99   | ValidationException: Password must contain an uppercase letter
            R3-BC-06 | uppercase FALSE; no digit: TRUE                 | admin | Admin@123 | PasswordXY   | ValidationException: Password must contain a digit
            R3-BC-07 | digit FALSE; same as current: TRUE              | admin | Admin@123 | Admin@123    | BusinessRuleException: New password must differ from the current password
            R3-BC-08 | All decisions FALSE (happy path)                | admin | Admin@123 | Strong2Pass  | Password changed
            """)
        void branchCoverage(String id, String condition, String user, String cur, String np, String expected) {
            run(id, condition, user, cur, np, expected);
        }
    }
}
