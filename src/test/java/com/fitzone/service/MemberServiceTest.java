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

import java.util.List;
import java.util.stream.Collectors;

import static com.fitzone.support.Inputs.expand;
import static com.fitzone.support.Inputs.show;
import static com.fitzone.support.TestCaseLog.check;

@DisplayName("MemberService")
class MemberServiceTest {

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
    @DisplayName("R1 - Register a new member")
    class R1RegisterMember {

        @BeforeEach
        void existingMember() {
            fx.member("Taken User", "taken@mail.com"); // gets ID 1, so a new member gets ID 2
        }

        private void run(String id, String condition, String name, int age, String phone, String email,
                         String expected) {
            String realName = expand(name);
            String input = "name=" + show(realName) + ", age=" + age + ", phone=" + phone + ", email=" + email;
            check(id, condition, input, expected, () -> {
                Member m = fx.app.members().registerMember(realName, age, phone, email);
                return "Member registered with ID " + m.id();
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R1-EP-01 | All inputs valid                     | Omar Ali | 25 | 0791234567 | omar@mail.com  | Member registered with ID 2
            R1-EP-02 | Name shorter than 3 chars (invalid)  | Al       | 25 | 0791234567 | al@mail.com    | ValidationException: Name must be 3-50 characters
            R1-EP-03 | Name longer than 50 chars (invalid)  | A*60     | 25 | 0791234567 | a@mail.com     | ValidationException: Name must be 3-50 characters
            R1-EP-04 | Age below 16 (invalid)               | Omar Ali | 12 | 0791234567 | omar@mail.com  | ValidationException: Age must be between 16 and 65
            R1-EP-05 | Age above 65 (invalid)               | Omar Ali | 70 | 0791234567 | omar@mail.com  | ValidationException: Age must be between 16 and 65
            R1-EP-06 | Phone with wrong prefix (invalid)    | Omar Ali | 25 | 0761234567 | omar@mail.com  | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            R1-EP-07 | Email without @ (invalid)            | Omar Ali | 25 | 0791234567 | omar.mail.com  | ValidationException: Invalid email address
            R1-EP-08 | Email already registered (invalid)   | Omar Ali | 25 | 0791234567 | taken@mail.com | BusinessRuleException: Email already registered
            """)
        void equivalencePartitioning(String id, String condition, String name, int age, String phone,
                                     String email, String expected) {
            run(id, condition, name, age, phone, email, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R1-BVA-01 | Name length = 2 (min - 1) | Al       | 25 | 0791234567 | omar@mail.com | ValidationException: Name must be 3-50 characters
            R1-BVA-02 | Name length = 3 (min)     | Ali      | 25 | 0791234567 | omar@mail.com | Member registered with ID 2
            R1-BVA-03 | Name length = 50 (max)    | A*50     | 25 | 0791234567 | omar@mail.com | Member registered with ID 2
            R1-BVA-04 | Name length = 51 (max + 1)| A*51     | 25 | 0791234567 | omar@mail.com | ValidationException: Name must be 3-50 characters
            R1-BVA-05 | Age = 15 (min - 1)        | Omar Ali | 15 | 0791234567 | omar@mail.com | ValidationException: Age must be between 16 and 65
            R1-BVA-06 | Age = 16 (min)            | Omar Ali | 16 | 0791234567 | omar@mail.com | Member registered with ID 2
            R1-BVA-07 | Age = 65 (max)            | Omar Ali | 65 | 0791234567 | omar@mail.com | Member registered with ID 2
            R1-BVA-08 | Age = 66 (max + 1)        | Omar Ali | 66 | 0791234567 | omar@mail.com | ValidationException: Age must be between 16 and 65
            """)
        void boundaryValues(String id, String condition, String name, int age, String phone,
                            String email, String expected) {
            run(id, condition, name, age, phone, email, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R1-SC-01 | All checks pass -> save statement runs    | Omar Ali | 25 | 0791234567 | omar@mail.com  | Member registered with ID 2
            R1-SC-02 | Executes 'throw' of name check            | Al       | 25 | 0791234567 | omar@mail.com  | ValidationException: Name must be 3-50 characters
            R1-SC-03 | Executes 'throw' of age check             | Omar Ali | 10 | 0791234567 | omar@mail.com  | ValidationException: Age must be between 16 and 65
            R1-SC-04 | Executes 'throw' of phone check           | Omar Ali | 25 | 12345      | omar@mail.com  | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            R1-SC-05 | Executes 'throw' of email format check    | Omar Ali | 25 | 0791234567 | omar@          | ValidationException: Invalid email address
            R1-SC-06 | Executes 'throw' of duplicate email check | Omar Ali | 25 | 0791234567 | taken@mail.com | BusinessRuleException: Email already registered
            """)
        void statementCoverage(String id, String condition, String name, int age, String phone,
                               String email, String expected) {
            run(id, condition, name, age, phone, email, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R1-BC-01 | name == null: TRUE; name check: TRUE                 |          | 25 | 0791234567 | omar@mail.com  | ValidationException: Name must be 3-50 characters
            R1-BC-02 | name check FALSE; age check: TRUE                    | Omar Ali | 80 | 0791234567 | omar@mail.com  | ValidationException: Age must be between 16 and 65
            R1-BC-03 | age FALSE; phone check: TRUE                         | Omar Ali | 25 | 0791234   | omar@mail.com  | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            R1-BC-04 | phone FALSE; email == null: TRUE                     | Omar Ali | 25 | 0791234567 |                | ValidationException: Invalid email address
            R1-BC-05 | email format FALSE; duplicate: TRUE                  | Omar Ali | 25 | 0791234567 | taken@mail.com | BusinessRuleException: Email already registered
            R1-BC-06 | All decisions FALSE (happy path)                     | Omar Ali | 25 | 0781234567 | omar@mail.com  | Member registered with ID 2
            R1-BC-07 | name check TRUE via length > 50                      | N*55     | 25 | 0791234567 | omar@mail.com  | ValidationException: Name must be 3-50 characters
            """)
        void branchCoverage(String id, String condition, String name, int age, String phone,
                            String email, String expected) {
            run(id, condition, name, age, phone, email, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R4 - Update member phone number")
    class R4UpdatePhone {

        @BeforeEach
        void existingMember() {
            fx.member(); // ID 1, phone 0791234567
        }

        private void run(String id, String condition, int memberId, String phone, String expected) {
            check(id, condition, "memberId=" + memberId + ", newPhone=" + show(phone), expected,
                    () -> "Phone updated to " + fx.app.members().updatePhone(memberId, phone).phone());
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R4-EP-01 | Existing member, new valid phone     | 1  | 0781111111 | Phone updated to 0781111111
            R4-EP-02 | Member does not exist (invalid)      | 99 | 0781111111 | NotFoundException: Member not found
            R4-EP-03 | Phone with wrong prefix (invalid)    | 1  | 0751111111 | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            R4-EP-04 | Phone contains letters (invalid)     | 1  | 07911abcde | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            R4-EP-05 | Same as current phone (invalid)      | 1  | 0791234567 | BusinessRuleException: New phone is the same as the current phone
            """)
        void equivalencePartitioning(String id, String condition, int memberId, String phone, String expected) {
            run(id, condition, memberId, phone, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R4-BVA-01 | Phone length = 9 (10 - 1)  | 1 | 079123456   | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            R4-BVA-02 | Phone length = 10 (exact)  | 1 | 0791234568  | Phone updated to 0791234568
            R4-BVA-03 | Phone length = 11 (10 + 1) | 1 | 07912345678 | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            """)
        void boundaryValues(String id, String condition, int memberId, String phone, String expected) {
            run(id, condition, memberId, phone, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R4-SC-01 | Executes 'throw' of member lookup | 7 | 0781111111 | NotFoundException: Member not found
            R4-SC-02 | Executes 'throw' of phone format  | 1 | 0700000000 | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            R4-SC-03 | Executes 'throw' of same phone    | 1 | 0791234567 | BusinessRuleException: New phone is the same as the current phone
            R4-SC-04 | Executes update and return        | 1 | 0771234567 | Phone updated to 0771234567
            """)
        void statementCoverage(String id, String condition, int memberId, String phone, String expected) {
            run(id, condition, memberId, phone, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R4-BC-01 | Member found: FALSE                      | 5 | 0781111111 | NotFoundException: Member not found
            R4-BC-02 | Found TRUE; phone == null -> invalid TRUE| 1 |            | ValidationException: Phone must be 10 digits starting with 077, 078 or 079
            R4-BC-03 | invalid FALSE; same phone TRUE           | 1 | 0791234567 | BusinessRuleException: New phone is the same as the current phone
            R4-BC-04 | invalid FALSE; same phone FALSE          | 1 | 0789999999 | Phone updated to 0789999999
            """)
        void branchCoverage(String id, String condition, int memberId, String phone, String expected) {
            run(id, condition, memberId, phone, expected);
        }
    }

    // =====================================================================================
    @Nested
    @DisplayName("R19 - Search members by name or email")
    class R19SearchMembers {

        @BeforeEach
        void members() {
            fx.member("Ahmad Saleh", "ahmad@just.edu.jo");
            fx.member("Sara Khalil", "sara@gmail.com");
            fx.member("Yousef Ali", "yousef@outlook.com");
        }

        private void run(String id, String condition, String keyword, String expected) {
            String realKeyword = expand(keyword);
            check(id, condition, "keyword=" + show(realKeyword), expected, () -> {
                List<Member> found = fx.app.members().searchMembers(realKeyword);
                return found.isEmpty() ? "0 found" : found.size() + " found: "
                        + found.stream().map(Member::name).collect(Collectors.joining(", "));
            });
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("Equivalence partitioning")
        @CsvSource(delimiter = '|', textBlock = """
            R19-EP-01 | Valid keyword matching a name          | ahm   | 1 found: Ahmad Saleh
            R19-EP-02 | Valid keyword matching an email        | gmail | 1 found: Sara Khalil
            R19-EP-03 | Valid keyword in different letter case | SARA  | 1 found: Sara Khalil
            R19-EP-04 | Valid keyword with no match            | zzz   | 0 found
            R19-EP-05 | Keyword shorter than 2 (invalid)       | a     | ValidationException: Search keyword must be 2-30 characters
            R19-EP-06 | Keyword longer than 30 (invalid)       | k*35  | ValidationException: Search keyword must be 2-30 characters
            """)
        void equivalencePartitioning(String id, String condition, String keyword, String expected) {
            run(id, condition, keyword, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("black-box")
        @DisplayName("2-value boundary value analysis")
        @CsvSource(delimiter = '|', textBlock = """
            R19-BVA-01 | Keyword length = 1 (min - 1)  | y    | ValidationException: Search keyword must be 2-30 characters
            R19-BVA-02 | Keyword length = 2 (min)      | al   | 3 found: Ahmad Saleh, Sara Khalil, Yousef Ali
            R19-BVA-03 | Keyword length = 30 (max)     | x*30 | 0 found
            R19-BVA-04 | Keyword length = 31 (max + 1) | x*31 | ValidationException: Search keyword must be 2-30 characters
            """)
        void boundaryValues(String id, String condition, String keyword, String expected) {
            run(id, condition, keyword, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Statement coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R19-SC-01 | Executes 'throw' of keyword check | a   | ValidationException: Search keyword must be 2-30 characters
            R19-SC-02 | Executes repository search/return | ali | 2 found: Sara Khalil, Yousef Ali
            """)
        void statementCoverage(String id, String condition, String keyword, String expected) {
            run(id, condition, keyword, expected);
        }

        @ParameterizedTest(name = "{0} | {1}")
        @Tag("white-box")
        @DisplayName("Branch coverage")
        @CsvSource(delimiter = '|', textBlock = """
            R19-BC-01 | keyword == null: TRUE; length check: TRUE (too short) |      | ValidationException: Search keyword must be 2-30 characters
            R19-BC-02 | null FALSE; length > 30 part: TRUE                    | q*40 | ValidationException: Search keyword must be 2-30 characters
            R19-BC-03 | null FALSE; length check: FALSE                       | sal  | 1 found: Ahmad Saleh
            """)
        void branchCoverage(String id, String condition, String keyword, String expected) {
            run(id, condition, keyword, expected);
        }
    }
}
