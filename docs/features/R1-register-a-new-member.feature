# R1 - implemented by MemberService.registerMember
Feature: Member Registration
  As a receptionist I want to register new members so they can subscribe to the gym.
  Rules: name 3-50 characters, age 16-65, phone 10 digits starting 077/078/079,
  valid and unique email.

  Scenario: Register a member with valid information
    Given the receptionist enters name "Omar Ali", age 25, phone "0791234567" and email "omar@mail.com"
    When the registration is submitted
    Then the system saves the new member
    And the system shows "Member registered with ID 2"

  Scenario: Reject a member younger than 16
    Given the receptionist enters name "Omar Ali" and age 15
    When the registration is submitted
    Then the system rejects the request
    And the system shows "Age must be between 16 and 65"

  Scenario: Reject an email that is already registered
    Given a member with email "taken@mail.com" already exists
    When the receptionist registers another member with email "taken@mail.com"
    Then the system shows "Email already registered"
