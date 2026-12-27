Feature: Suppliers management

  Scenario: Create supplier via API and verify in database
    Given the API is available
    When I create a supplier with name "ООО BDD" and country "Беларусь"
    Then the supplier should exist in the database
    And the supplier should be retrievable via API