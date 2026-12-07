# R19 - implemented by MemberService.searchMembers
Feature: Search Members
  Rules: keyword 2-30 characters; case-insensitive match on name or email.

  Scenario: Search by part of a name
    Given members "Ahmad Saleh", "Sara Khalil" and "Yousef Ali" exist
    When the receptionist searches for "ahm"
    Then the result is "1 found: Ahmad Saleh"

  Scenario: Reject a one-letter keyword
    When the receptionist searches for "a"
    Then the system shows "Search keyword must be 2-30 characters"
