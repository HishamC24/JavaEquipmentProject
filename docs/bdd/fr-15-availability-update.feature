Feature: FR-15 Update Availability on Reservation
  As a student
  I want equipment to be marked unavailable once it is reserved
  So that no one else can reserve it at the same time

  Scenario: Equipment becomes RESERVED after a reservation
    Given equipment 113 is AVAILABLE
    And the student is below the reservation limit
    When the student reserves equipment 113
    Then a reservation is created
    And the equipment status becomes RESERVED

  Scenario: Second reservation of the same equipment is rejected
    Given equipment 113 is RESERVED by another user
    When a student attempts to reserve equipment 113
    Then the system rejects the reservation
    And displays an error message
    And equipment 113 remains RESERVED

Feature: Update Availability on Cancellation
  As a student
  I want equipment to become available again when I cancel my reservation
  So that others can reserve it

  Scenario: Cancellation makes equipment AVAILABLE
    Given a student has an active reservation for equipment 114
    When the student cancels the reservation
    Then the system marks the reservation as canceled
    And updates the equipment status to AVAILABLE
    And displays a confirmation message

  Scenario: Cancelling an already-cancelled reservation
    Given a student has a reservation for equipment 115 that is already canceled
    When the student attempts to cancel the reservation again
    Then the system rejects the cancellation
    And displays an error message stating that the reservation cannot be canceled
    And the equipment status remains unchanged

Feature: Update Availability on Checkout
  As a staff member
  I want equipment to be marked CHECKED_OUT when I process a checkout
  So that the inventory reflects its real location

  Scenario: Available equipment becomes CHECKED_OUT
    Given equipment 116 is AVAILABLE
    When the staff member checks out equipment 116 to a student
    Then the system creates a checkout record
    And the equipment status becomes CHECKED_OUT

  Scenario: Reserved equipment is checked out by the user who reserved it
    Given equipment 117 is RESERVED by a student
    When the staff member checks out equipment 117 to the same student
    Then the equipment status becomes CHECKED_OUT
    And the student's reservation is marked as fulfilled

  Scenario: Rejected checkout leaves the status unchanged
    Given equipment 118 is RESERVED by another user
    When the staff member attempts to check out equipment 118 to a student
    Then the system rejects the checkout
    And displays an error message
    And equipment 118 remains RESERVED

Feature: Update Availability on Return
  As a staff member
  I want equipment to become AVAILABLE after a return
  So that it can be reserved again

  Scenario: Returned equipment becomes AVAILABLE
    Given equipment 119 is CHECKED_OUT
    When the staff member processes the return of equipment 119
    Then the equipment status becomes AVAILABLE

  Scenario: Returned equipment flagged for maintenance
    Given equipment 120 is CHECKED_OUT
    When the staff member processes the return and flags equipment 120 for maintenance
    Then the equipment status becomes MAINTENANCE
    And equipment 120 cannot be reserved

Feature: Maintenance Status
  As a staff member
  I want to put equipment into MAINTENANCE
  So that no one can reserve or check it out while it is being repaired

  Scenario: Equipment in maintenance cannot be reserved or checked out
    Given equipment 121 is in MAINTENANCE
    When a student attempts to reserve equipment 121
    Or the staff member attempts to check out equipment 121
    Then the system rejects the request
    And displays an error message
    And equipment 121 remains in MAINTENANCE

  Scenario: Staff returns equipment from maintenance to service
    Given equipment 121 is in MAINTENANCE
    When the staff member sets the status of equipment 121 to AVAILABLE
    Then equipment 121 becomes AVAILABLE

  Scenario: Staff cannot set checked-out equipment to maintenance
    Given equipment 122 is CHECKED_OUT
    When the staff member attempts to set the status of equipment 122 to MAINTENANCE
    Then the system rejects the status change
    And displays an error message
    And equipment 122 remains CHECKED_OUT

Feature: Consistent State on Failure
  As a system owner
  I want failed operations to leave equipment, reservation, and checkout data unchanged
  So that the system never ends up in an inconsistent state

  Scenario: Failed reservation changes nothing
    Given equipment 123 is CHECKED_OUT
    When a student attempts to reserve equipment 123
    Then the system rejects the reservation
    And no reservation is saved
    And equipment 123 remains CHECKED_OUT

  Scenario: Failed checkout changes nothing
    Given a student has reached the reservation and checkout limit
    And equipment 124 is AVAILABLE
    When the staff member attempts to check out equipment 124 to the student
    Then the system rejects the checkout
    And no checkout record is saved
    And equipment 124 remains AVAILABLE

  Scenario: Failed return changes nothing
    Given a checkout for equipment 125 was already returned
    When the staff member attempts to process the return again
    Then the system rejects the return
    And the checkout and equipment data remain unchanged
