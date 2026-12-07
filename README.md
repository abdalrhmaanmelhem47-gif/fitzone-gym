# FitZone Gym Management System

SE430 Software Testing project (Fall 2026) - JUST, Software Engineering Department.

A Windows-based (Java Swing) gym management system with an SQLite database, 20 requirements
written in BDD (Gherkin), and a JUnit 5 test suite that covers every requirement with
**Equivalence Partitioning, 2-value BVA, Statement coverage and Branch coverage**.

| | |
|---|---|
| Language | Java 17 |
| Build | Maven |
| UI | Swing |
| Database | SQLite (JDBC) |
| Tests | JUnit 5 (Jupiter, Params, Suite) |
| Coverage | JaCoCo |

## Run the application
```bash
mvn package
java -jar target/fitzone-gym-1.0.0-jar-with-dependencies.jar
```
Or in IntelliJ: run `com.fitzone.Main`.

Demo logins: `admin / Admin@123` (ADMIN), `reception / Front@2026` (RECEPTIONIST).
On first start the database `fitzone.db` is created and filled with demo members, trainers,
classes and promo codes (`FIT10`, `STUDENT25`, expired `SUMMER15`).

## Run the tests
```bash
mvn test                          # all tests + coverage report
open target/site/jacoco/index.html
```
IntelliJ: right-click `src/test/java` → **Run 'All Tests' with Coverage**.

Suites (run from IntelliJ): `BlackBoxSuite` (EP + BVA), `WhiteBoxSuite` (statement + branch), `AllTestsSuite`.

Every documented test case writes its real result to `target/test-cases.csv`
(ID, condition, input, expected, actual, Pass/Fail) - the report tables are generated from it.

## Project structure
```
src/main/java/com/fitzone
├── model/        records: Member, Subscription, Trainer, ClassSession, ...
├── repository/   JDBC repositories (JdbcRepository template)
├── service/      the 20 requirements (business rules)
├── exception/    ValidationException, BusinessRuleException, NotFoundException
├── db/           Database (SQLite connection + schema)
├── ui/           Swing screens
├── AppContext    wires repositories and services
└── Main          entry point
src/test/java/com/fitzone
├── service/      one test class per service, one @Nested class per requirement
├── repository/   ordered CRUD tests
├── suite/        JUnit Platform suites
└── support/      TestFixture (in-memory DB + fixed clock), TestCaseLog, TimingExtension
docs/features/    the 20 requirements as Gherkin .feature files
docs/             project report (Word + PDF)
```

## Requirements → code
| # | Requirement | Method |
|---|---|---|
| R1 | Register a new member | `MemberService.registerMember` |
| R2 | Staff login with lock-out | `AuthService.login` |
| R3 | Change password | `AuthService.changePassword` |
| R4 | Update member phone | `MemberService.updatePhone` |
| R5 | Subscription fee | `PricingService.calculateFee` |
| R6 | Create subscription | `SubscriptionService.createSubscription` |
| R7 | Renew subscription | `SubscriptionService.renewSubscription` |
| R8 | Freeze subscription | `SubscriptionService.freezeSubscription` |
| R9 | Cancel with refund | `SubscriptionService.cancelSubscription` |
| R10 | Schedule class | `ClassService.addClass` |
| R11 | Book class | `ClassService.bookClass` |
| R12 | Cancel booking | `ClassService.cancelBooking` |
| R13 | Member check-in | `AttendanceService.checkIn` |
| R14 | Add trainer | `TrainerService.addTrainer` |
| R15 | Personal training | `TrainerService.bookPersonalSession` |
| R16 | Promo code | `PricingService.applyPromoCode` |
| R17 | Record payment | `PaymentService.recordPayment` |
| R18 | Late fee | `PaymentService.calculateLateFee` |
| R19 | Search members | `MemberService.searchMembers` |
| R20 | Monthly revenue | `ReportService.monthlyRevenue` |
