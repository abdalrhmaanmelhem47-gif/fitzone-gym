# R6 - implemented by SubscriptionService.createSubscription
Feature: Create Subscription
  Rules: member must exist; start date between today and today + 30 days;
  member must not already have a current subscription.

  Scenario: Create a 3-month subscription starting today
    Given member 1 has no subscription and today is 2026-12-01
    When the receptionist creates a 3-month subscription starting 2026-12-01
    Then the subscription runs from 2026-12-01 to 2027-02-28
    And the fee is 90.0 JD

  Scenario: Reject a start date in the past
    Given today is 2026-12-01
    When the receptionist creates a subscription starting 2026-11-30
    Then the system shows "Start date cannot be in the past"
