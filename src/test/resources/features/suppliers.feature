Feature: Suppliers management

  Scenario: Create supplier via API and verify in database
    Given the API is available
    When I create a supplier with name "ООО BDD" and country "Беларусь"
    Then the supplier should exist in the database
    And the supplier should be retrievable via API

  Scenario: Create supplier with duplicate INN is rejected
    Given the API is available
    When I try to create a supplier with existing INN "7701000001"
    Then the API should respond with status 409