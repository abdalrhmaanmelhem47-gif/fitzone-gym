# R9 - implemented by SubscriptionService.cancelSubscription
Feature: Cancel Subscription
  Rules: used 7 days or less -> full refund; 8-30 days -> 50%; more than 30 days -> no refund.

  Scenario: Cancel within the first week
    Given a member paid 90 JD and started 7 days ago
    When the subscription is cancelled
    Then the refund is 90.0 JD

  Scenario: Cancel after 8 days
    Given a member paid 90 JD and started 8 days ago
    When the subscription is cancelled
    Then the refund is 45.0 JD
