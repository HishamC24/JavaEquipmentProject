Feature: FR-6 Search Equipment
  Background:
    Given the catalog contains:
      | Id  | Name          | Type   | Status      |
      | 101 | Canon EOS R6  | Camera | AVAILABLE   |
      | 102 | MacBook Pro   | Laptop | CHECKED_OUT |
      | 103 | Dell Latitude | Laptop | AVAILABLE   |

  Scenario: Filter by type
    When the user searches for equipment of type "Laptop"
    Then the results are equipment "102" and "103"

  Scenario: Type filter ignores case
    When the user searches for equipment of type "laptop"
    Then 2 results are returned

  Scenario: Filter by type and name keyword
    When the user searches for type "Laptop" with keyword "mac"
    Then the only result is equipment "102"

  Scenario: Search with no filters
    When the user searches with no filters
    Then the results are equipment "101", "102", and "103"

  Scenario: Search with no matches
    When the user searches for equipment of type "Projector"
    Then no results are returned
