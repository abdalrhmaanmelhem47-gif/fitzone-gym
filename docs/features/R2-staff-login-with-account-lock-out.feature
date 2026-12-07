# R2 - implemented by AuthService.login
Feature: Staff Login
  As a staff member I want to log in securely.
  Rule: the account is locked after 3 consecutive wrong passwords.

  Scenario: Successful login
    Given the user "admin" exists with password "Admin@123"
    When the user logs in with username "admin" and password "Admin@123"
    Then the main window opens for role "ADMIN"
    And the failed-attempts counter is reset to 0

  Scenario: Wrong password shows remaining attempts
    Given the user "admin" has 1 previous failed attempt
    When the user logs in with password "wrong123"
    Then the system shows "Invalid username or password. Attempts left: 1"

  Scenario: Account is locked on the third wrong password
    Given the user "admin" has 2 previous failed attempts
    When the user logs in with password "wrong123"
    Then the account is locked
    And the system shows "Account locked after 3 failed attempts"
