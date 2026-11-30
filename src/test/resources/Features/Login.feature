
Feature: This feauture tests Login page for all its scenarios
  Scenario: Verify error message when user enters invalid credentials
    Given Firefox is opened and login page is launched
    When User enters invalid credentials
    Then User should get error message