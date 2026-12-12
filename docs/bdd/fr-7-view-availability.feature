Feature: View Equipment Availability
  As a student, faculty member, or staff member,
  I want to see whether a specific piece of equipment is available,
  so that I know if I can reserve it or check it out.

  Acceptance Criteria:
    - The system shows the equipment's current status (AVAILABLE, RESERVED, CHECKED_OUT, or MAINTENANCE).
    - The system states whether the equipment can be reserved and whether it can be checked out.
    - Only AVAILABLE equipment is shown as available for reservation or checkout.
    - Asking about equipment that does not exist gives a clear "not found" error.

  Scenario: View availability of available equipment
    Given equipment 101 has status AVAILABLE
    When a user views the availability of equipment 101
    Then the status shown is "AVAILABLE"
    And the equipment is shown as available for reservation
    And the equipment is shown as available for checkout
    And the message "Available for reservation or checkout" is displayed

  Scenario Outline: View availability of equipment that cannot be used
    Given equipment 101 has status <status>
    When a user views the availability of equipment 101
    Then the status shown is "<status>"
    And the equipment is shown as not available for reservation
    And the equipment is shown as not available for checkout
    And the message "<message>" is displayed

    Examples:
      | status      | message                                             |
      | RESERVED    | Reserved; only the reserving user can check it out  |
      | CHECKED_OUT | Currently checked out                               |
      | MAINTENANCE | Under maintenance                                   |

  Scenario: View availability of equipment that does not exist
    Given no equipment with ID 999 exists
    When a user views the availability of equipment 999
    Then the system reports the error "Equipment 999 not found"

  Scenario: Availability changes after a reservation
    Given equipment 101 has status AVAILABLE
    And the student is below the reservation limit
    When the student reserves equipment 101
    And a user views the availability of equipment 101
    Then the status shown is "RESERVED"
    And the equipment is shown as not available for reservation