# R15 - implemented by TrainerService.bookPersonalSession
Feature: Personal Training Session
  Rules: 1-3 hours; cost = hourly rate x hours; 3-hour sessions get 10% off;
  member needs an active subscription.

  Scenario: Book a 3-hour session with discount
    Given trainer 1 charges 20 JD/hour and member 1 has an active subscription
    When member 1 books 3 hours with trainer 1
    Then the system shows "Session booked, cost 54.0 JD"

  Scenario: Reject a 4-hour session
    When member 1 books 4 hours
    Then the system shows "Session length must be between 1 and 3 hours"
