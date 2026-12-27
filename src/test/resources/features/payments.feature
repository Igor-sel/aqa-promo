Feature: Payments management

  Scenario: Filter payments by status
    Given the API is available
    When I request payments with status "SUCCESS"
    Then all returned payments should have status "SUCCESS"
    And the response should contain at least one payment