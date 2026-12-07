# R7 - implemented by SubscriptionService.renewSubscription
Feature: Renew Subscription
  Rule: renewal is allowed only when 7 days or fewer remain (or after expiry);
  cancelled subscriptions cannot be renewed.

  Scenario: Renew a subscription that ends in 7 days
    Given a subscription ends on 2026-12-08 and today is 2026-12-01
    When the member renews it for 1 month
    Then the new end date is 2027-01-08

  Scenario: Reject an early renewal
    Given a subscription ends on 2026-12-09
    When the member renews it for 1 month
    Then the system shows "Renewal is allowed only within 7 days before expiry"
