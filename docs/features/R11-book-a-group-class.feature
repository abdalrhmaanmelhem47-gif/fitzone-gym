# R11 - implemented by ClassService.bookClass
Feature: Book Group Class
  Rules: class must not have started; member needs an active subscription on the class date;
  no double booking; class must not be full; at most 3 bookings per member per day.

  Scenario: Book a class with a free place
    Given member 1 has an active subscription
    And class 1 has 4 of 5 places booked
    When member 1 books class 1
    Then the system shows "Booking confirmed: member 1, class 1"

  Scenario: Reject booking a full class
    Given class 1 has 5 of 5 places booked
    When member 1 books class 1
    Then the system shows "Class is full"
