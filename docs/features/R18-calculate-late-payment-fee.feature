# R18 - implemented by PaymentService.calculateLateFee
Feature: Late Payment Fee
  Rules: 1 JD per day late, capped at 15 JD; negative days are invalid.

  Scenario: Fee below the cap
    Given a payment is 8 days late
    When the late fee is calculated
    Then the fee is 8.0 JD

  Scenario: Fee is capped
    Given a payment is 25 days late
    When the late fee is calculated
    Then the fee is 15.0 JD
