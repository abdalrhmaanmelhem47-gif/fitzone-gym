# R3 - implemented by AuthService.changePassword
Feature: Change Password
  Rules: current password must be correct; new password is 8-20 characters,
  contains an uppercase letter and a digit, and differs from the current one.

  Scenario: Change to a strong password
    Given the user "admin" is logged in with password "Admin@123"
    When the user changes the password to "NewPass1"
    Then the system stores the new password hash
    And the system shows "Password changed"

  Scenario: Reject a password without a digit
    Given the user "admin" is logged in
    When the user changes the password to "NewPassword"
    Then the system shows "Password must contain a digit"
