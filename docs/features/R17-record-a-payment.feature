# R17 - implemented by PaymentService.recordPayment
Feature: Record Payment
  Rules: amount > 0 and not more than the outstanding balance; no payments for cancelled subscriptions.

  Scenario: Partial payment
    Given a subscription with fee 90 JD and nothing paid
    When the member pays 40 JD
    Then the system shows "Paid, remaining balance 50.0 JD"

  Scenario: Reject over-payment
    When the member pays 90.01 JD
    Then the system shows "Payment exceeds outstanding balance of 90.0 JD"
