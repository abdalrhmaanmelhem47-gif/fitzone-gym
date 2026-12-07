# R14 - implemented by TrainerService.addTrainer
Feature: Add Trainer
  Rules: name 3-50 characters; experience 0-40 years; hourly rate 10-100 JD; specialty required.

  Scenario: Add a valid trainer
    When the admin adds "Omar Haddad" with 8 years, 25 JD/hour, specialty "Strength"
    Then the system shows "Trainer added with ID 1"

  Scenario: Reject an hourly rate above 100 JD
    When the admin adds a trainer with hourly rate 100.01 JD
    Then the system shows "Hourly rate must be between 10 and 100 JD"
