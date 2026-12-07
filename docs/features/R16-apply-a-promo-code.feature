# R16 - implemented by PricingService.applyPromoCode
Feature: Promo Code
  Rules: amount > 0; code must exist and not be expired; amount must reach the code's minimum.

  Scenario: Apply a valid code
    Given promo code "FIT10" gives 10% for amounts of 50 JD or more until 2026-12-31
    When the code "FIT10" is applied to 100 JD
    Then the amount to pay is 90.0 JD

  Scenario: Reject an amount below the minimum
    When the code "FIT10" is applied to 49.99 JD
    Then the system shows "Minimum amount for this code is 50.0 JD"
