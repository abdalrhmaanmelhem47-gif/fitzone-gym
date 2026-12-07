# R8 - implemented by SubscriptionService.freezeSubscription
Feature: Freeze Subscription
  Rules: an active subscription can be frozen once, for 7-30 days;
  the end date moves forward by the frozen days.

  Scenario: Freeze for 14 days
    Given an active subscription ends on 2027-02-14
    When the member freezes it for 14 days
    Then it is frozen until 2026-12-15
    And the new end date is 2027-02-28

  Scenario: Reject a second freeze
    Given the subscription was already frozen once
    When the member freezes it again
    Then the system shows "A subscription can be frozen only once"
