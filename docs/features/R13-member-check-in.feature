# R13 - implemented by AttendanceService.checkIn
Feature: Member Check-in
  Rules: the member needs a subscription that covers today, is not frozen today,
  and can check in only once per day.

  Scenario: First check-in of the day
    Given member 1 has an active subscription
    When member 1 checks in at 2026-12-01 10:00
    Then the visit is recorded
    And the system shows "Checked in at 2026-12-01T10:00"

  Scenario: Reject check-in while frozen
    Given the subscription is frozen until 2026-12-05
    When member 1 checks in
    Then the system shows "Subscription is frozen until 2026-12-05"
