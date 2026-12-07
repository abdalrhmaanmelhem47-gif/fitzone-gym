# R20 - implemented by ReportService.monthlyRevenue
Feature: Monthly Revenue Report
  Rules: month 1-12; year from 2020 to the current year; no future months.

  Scenario: Revenue of a past month
    Given payments of 100 JD and 50.5 JD were made in May 2026
    When the admin generates the report for 2026-05
    Then the revenue is 150.5 JD

  Scenario: Reject a future month
    Given today is 2026-06-15
    When the admin generates the report for 2026-07
    Then the system shows "Cannot generate a report for a future month"
