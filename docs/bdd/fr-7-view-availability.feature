Feature: View equipment availability

  Scenario: Available equipment
    Given equipment "101" has status AVAILABLE
    When the user views the availability of equipment "101"
    Then the status shown is AVAILABLE
    And it is shown as available for reservation
    And it is shown as available for checkout

  Scenario: Reserved equipment
    Given equipment "101" has status RESERVED
    When the user views the availability of equipment "101"
    Then it is shown as not available for reservation
    And it is shown as available for checkout

  Scenario Outline: Equipment that cannot be reserved or checked out
    Given equipment "101" has status <status>
    When the user views the availability of equipment "101"
    Then it is shown as not available for reservation
    And it is shown as not available for checkout

    Examples:
      | status      |
      | CHECKED_OUT |
      | MAINTENANCE |

  Scenario: Equipment that does not exist
    Given no equipment with id "999" exists
    When the user views the availability of equipment "999"
    Then a "not found" error is returned