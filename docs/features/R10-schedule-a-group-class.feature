# R10 - implemented by ClassService.addClass
Feature: Schedule Group Class
  Rules: name required; capacity 5-30; duration 30-120 minutes;
  start time in the future; trainer must exist.

  Scenario: Schedule a valid class
    Given trainer 1 exists
    When the admin schedules "Morning Yoga" for 15 people, 60 minutes, on 2026-12-02 09:00
    Then the system shows "Class scheduled with ID 1"

  Scenario: Reject a class with 31 places
    When the admin schedules a class with capacity 31
    Then the system shows "Capacity must be between 5 and 30"
