
Feature: Parameterization scenarios

  Background: bla bla
    Given
    When
    Then

  Scenario: Accept numbers from test case
    Given I have two number 8 and 2
    When I add them
    Then the result must be even

    Scenario: Accept list of fruits and print their name
      Given I have following fruits:
      |Apple|
      |Orange|
      |Pineapple|
      |Mango|
      Then print the list
      And print the fruit qty

      #Passing Data table as argument
  @Regression @Smoke
  Scenario: Accept Table of fruits and print their details
    Given I have following fruits data:
      |Apple|10|Green|
      |Orange|8|Orange|
      |Pineapple|3|Yellow|
      |Mango|18|Green|
    #Then print the list
Scenario Outline: My First data driven test case
    Given I have "<pincode>" and "<cityname>"
    Then print the pincode
  Examples:
 |1|
 |2|
 |3|
 |4|
 |5|
 |6|
 |7|
 |8|
 |9|









