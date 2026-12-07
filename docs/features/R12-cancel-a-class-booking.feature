# R12 - implemented by ClassService.cancelBooking
Feature: Cancel Class Booking
  Rule: a booking can be cancelled at least 2 hours (120 minutes) before the class.

  Scenario: Cancel exactly 2 hours before
    Given the class starts in 120 minutes
    When the member cancels the booking
    Then the system shows "Booking cancelled"

  Scenario: Reject a late cancellation
    Given the class starts in 119 minutes
    When the member cancels the booking
    Then the system shows "Bookings can be cancelled at least 2 hours before the class"
