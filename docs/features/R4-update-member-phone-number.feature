# R4 - implemented by MemberService.updatePhone
Feature: Update Member Phone
  Rule: the new phone must be a valid Jordanian mobile number and differ from the current one.

  Scenario: Update to a valid new phone
    Given member 1 has phone "0791234567"
    When the receptionist changes the phone to "0781111111"
    Then the system shows "Phone updated to 0781111111"

  Scenario: Reject the same phone number
    Given member 1 has phone "0791234567"
    When the receptionist changes the phone to "0791234567"
    Then the system shows "New phone is the same as the current phone"
