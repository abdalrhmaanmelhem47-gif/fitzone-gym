# R5 - implemented by PricingService.calculateFee
Feature: Subscription Fee
  Rules: 30 JD per month for 1-12 months; 10% discount for 6 months or more;
  extra 20% discount for students.

  Scenario: Fee for a short subscription
    Given a non-student chooses 4 months
    When the fee is calculated
    Then the fee is 120.0 JD

  Scenario: Long-term student fee
    Given a student chooses 6 months
    When the fee is calculated
    Then the fee is 129.6 JD

  Scenario: Reject more than 12 months
    Given a member chooses 13 months
    When the fee is calculated
    Then the system shows "Months must be between 1 and 12"
